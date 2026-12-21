package lorenzomariapiscolla.filmdex.services;

import lorenzomariapiscolla.filmdex.dto.external.OmdbRatingsData;
import lorenzomariapiscolla.filmdex.dto.external.TmdbGenreData;
import lorenzomariapiscolla.filmdex.dto.external.TmdbMovieData;
import lorenzomariapiscolla.filmdex.dto.external.TmdbProviderItemData;
import lorenzomariapiscolla.filmdex.dto.movies.*;
import lorenzomariapiscolla.filmdex.entities.*;
import lorenzomariapiscolla.filmdex.exceptions.BadRequestException;
import lorenzomariapiscolla.filmdex.exceptions.NotFoundException;
import lorenzomariapiscolla.filmdex.repositories.*;
import lorenzomariapiscolla.filmdex.tools.OmdbClient;
import lorenzomariapiscolla.filmdex.tools.TmdbClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class MovieService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("criticScore", "imdbRating", "metascore", "releaseDate", "title");

    private final MoviesRepository moviesRepository;
    private final MovieAvailabilitiesRepository movieAvailabilitiesRepository;
    private final UsersRepository usersRepository;
    private final WatchProgressRepository watchProgressRepository;
    private final FilmListsRepository filmListsRepository;
    private final GenreService genreService;
    private final StreamingProviderService streamingProviderService;
    private final TmdbClient tmdbClient;
    private final OmdbClient omdbClient;

    public MovieService(MoviesRepository moviesRepository, MovieAvailabilitiesRepository movieAvailabilitiesRepository, UsersRepository usersRepository, WatchProgressRepository watchProgressRepository, FilmListsRepository filmListsRepository, GenreService genreService, StreamingProviderService streamingProviderService, TmdbClient tmdbClient, OmdbClient omdbClient) {
        this.moviesRepository = moviesRepository;
        this.movieAvailabilitiesRepository = movieAvailabilitiesRepository;
        this.usersRepository = usersRepository;
        this.watchProgressRepository = watchProgressRepository;
        this.filmListsRepository = filmListsRepository;
        this.genreService = genreService;
        this.streamingProviderService = streamingProviderService;
        this.tmdbClient = tmdbClient;
        this.omdbClient = omdbClient;
    }

    public Movie findById(UUID id) {
        return moviesRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(id));
    }

    @Transactional
    public MovieDetailResponseDTO getById(UUID id) {
        Movie movie = moviesRepository.findByIdWithGenres(id)
                .orElseThrow(() -> new NotFoundException(id));
        return toDetailResponseDTO(movie);
    }

    @Transactional
    public Page<MovieSummaryResponseDTO> discoverMovies(
            User currentUser,
            String keyword,
            UUID genreId,
            UUID providerId,
            Boolean onlyMyProviders,
            AvailabilityType availabilityType,
            String country,
            Integer minMetascore,
            Double minImdb,
            Integer yearFrom,
            Integer yearTo,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);

        if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
            throw new BadRequestException("Parametro direction non valido: usa 'asc' oppure 'desc'");
        }
        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new BadRequestException("Parametro sortBy non valido");
        }
        if ((yearFrom != null && (yearFrom < 1880 || yearFrom > 2100))
                || (yearTo != null && (yearTo < 1880 || yearTo > 2100))
                || (yearFrom != null && yearTo != null && yearFrom > yearTo)) {
            throw new BadRequestException("Intervallo anni non valido (usa valori tra 1880 e 2100 con yearFrom <= yearTo)");
        }

        Sort sort = "asc".equalsIgnoreCase(direction) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);

        boolean useOnlyMyProviders = Boolean.TRUE.equals(onlyMyProviders);
        Set<UUID> targetProviderIds = Set.of();

        if (useOnlyMyProviders) {
            User user = usersRepository.findByIdWithProviders(currentUser.getId())
                    .orElseThrow(() -> new NotFoundException(currentUser.getId()));
            Set<UUID> myProviderIds = new HashSet<>();
            for (StreamingProvider provider : user.getSubscribedProviders()) {
                myProviderIds.add(provider.getId());
            }

            if (providerId != null) {
                if (!myProviderIds.contains(providerId)) {
                    return Page.empty(pageable);
                }
                targetProviderIds = Set.of(providerId);
            } else {
                if (myProviderIds.isEmpty()) {
                    return Page.empty(pageable);
                }
                targetProviderIds = myProviderIds;
            }
        } else if (providerId != null) {
            targetProviderIds = Set.of(providerId);
        }

        String keywordPattern = (keyword != null && !keyword.isBlank())
                ? "%" + keyword.trim().toLowerCase() + "%"
                : "";
        boolean filterGenre = genreId != null;
        UUID safeGenreId = filterGenre ? genreId : new UUID(0L, 0L);

        boolean filterMinMetascore = minMetascore != null;
        int safeMinMetascore = filterMinMetascore ? minMetascore : 0;

        boolean filterMinImdb = minImdb != null;
        double safeMinImdb = filterMinImdb ? minImdb : 0.0;

        boolean filterDateFrom = yearFrom != null;
        LocalDate safeDateFrom = filterDateFrom ? LocalDate.of(yearFrom, 1, 1) : LocalDate.of(1800, 1, 1);

        boolean filterDateTo = yearTo != null;
        LocalDate safeDateTo = filterDateTo ? LocalDate.of(yearTo, 12, 31) : LocalDate.of(2999, 12, 31);

        boolean filterProvider = providerId != null || useOnlyMyProviders;
        boolean filterType = availabilityType != null;
        boolean filterAvailability = filterProvider || filterType || (country != null && !country.isBlank());
        String safeCountry = (country != null && !country.isBlank())
                ? country.trim().toUpperCase()
                : currentUser.getPreferredCountry();
        Set<UUID> safeProviderIds = filterProvider ? targetProviderIds : Set.of(new UUID(0L, 0L));
        AvailabilityType safeAvailabilityType = filterType ? availabilityType : AvailabilityType.FLATRATE;

        return moviesRepository.discoverMovies(
                keywordPattern,
                filterGenre,
                safeGenreId,
                filterMinMetascore,
                safeMinMetascore,
                filterMinImdb,
                safeMinImdb,
                filterDateFrom,
                safeDateFrom,
                filterDateTo,
                safeDateTo,
                filterAvailability,
                safeCountry,
                filterProvider,
                safeProviderIds,
                filterType,
                safeAvailabilityType,
                pageable
        ).map(this::toSummaryResponseDTO);
    }

    public TmdbSearchPageResponseDTO searchOnTmdb(String query, int page) {
        if (query == null || query.isBlank()) {
            throw new BadRequestException("Il parametro query è obbligatorio");
        }
        int safePage = Math.min(Math.max(page, 1), 500);
        TmdbSearchPageResponseDTO raw = tmdbClient.searchMovies(query.trim(), safePage);

        List<TmdbSearchItemResponseDTO> enriched = raw.results().stream()
                .map(item -> new TmdbSearchItemResponseDTO(
                        item.tmdbId(),
                        item.title(),
                        item.originalTitle(),
                        item.overview(),
                        item.releaseDate(),
                        item.posterUrl(),
                        moviesRepository.existsByTmdbId(item.tmdbId())
                ))
                .toList();

        return new TmdbSearchPageResponseDTO(raw.page(), raw.totalPages(), raw.totalResults(), enriched);
    }

    @Transactional
    public Movie importOrGetEntityByTmdbId(Long tmdbId) {
        if (tmdbId == null || tmdbId <= 0) {
            throw new BadRequestException("tmdbId non valido");
        }
        Optional<Movie> existing = moviesRepository.findByTmdbId(tmdbId);
        if (existing.isPresent()) {
            return existing.get();
        }
        return importNewMovie(tmdbId);
    }

    @Transactional
    public ImportMovieResultDTO importMovieEndpoint(Long tmdbId) {
        if (tmdbId == null || tmdbId <= 0) {
            throw new BadRequestException("tmdbId non valido");
        }
        Optional<Movie> existing = moviesRepository.findByTmdbId(tmdbId);
        if (existing.isPresent()) {
            Movie found = moviesRepository.findByIdWithGenres(existing.get().getId())
                    .orElseThrow(() -> new NotFoundException(existing.get().getId()));
            return new ImportMovieResultDTO(toDetailResponseDTO(found), false);
        }
        Movie created = importNewMovie(tmdbId);
        return new ImportMovieResultDTO(toDetailResponseDTO(created), true);
    }

    @Transactional
    public MovieDetailResponseDTO syncMovie(UUID movieId) {
        Movie movie = moviesRepository.findByIdWithGenres(movieId)
                .orElseThrow(() -> new NotFoundException(movieId));

        TmdbMovieData tmdbData = tmdbClient.getMovieDetails(movie.getTmdbId());
        OmdbRatingsData omdbData = omdbClient.getRatingsByImdbId(tmdbData.imdbId());

        applyTmdbFields(movie, tmdbData);

        if (omdbData.imdbRating() != null || omdbData.metascore() != null) {
            movie.setImdbRating(omdbData.imdbRating());
            movie.setMetascore(omdbData.metascore());
            movie.setCriticScore(calculateCriticScore(omdbData.imdbRating(), omdbData.metascore()));
        }

        movie.getGenres().clear();
        for (TmdbGenreData g : tmdbData.genres()) {
            Genre genre = genreService.findOrCreate(g.tmdbGenreId(), g.name());
            if (movie.getGenres().stream().noneMatch(existing -> existing.getId().equals(genre.getId()))) {
                movie.getGenres().add(genre);
            }
        }

        movie.setLastSyncedAt(LocalDateTime.now());
        Movie saved = moviesRepository.save(movie);

        List<MovieAvailability> oldAvailabilities = movieAvailabilitiesRepository.findAllByMovieId(saved.getId());
        movieAvailabilitiesRepository.deleteAll(oldAvailabilities);
        saveAvailabilities(saved, tmdbData.availabilities());

        return toDetailResponseDTO(saved);
    }

    @Transactional
    public void findByIdAndDelete(UUID movieId) {
        Movie movie = moviesRepository.findByIdWithGenres(movieId)
                .orElseThrow(() -> new NotFoundException(movieId));

        movieAvailabilitiesRepository.deleteAll(movieAvailabilitiesRepository.findAllByMovieId(movieId));
        watchProgressRepository.deleteAll(watchProgressRepository.findAllByMovieId(movieId));

        List<FilmList> listsContainingMovie = filmListsRepository.findAllContainingMovie(movieId);
        for (FilmList list : listsContainingMovie) {
            list.getMovies().removeIf(m -> m.getId().equals(movieId));
        }

        movie.getGenres().clear();
        moviesRepository.delete(movie);
    }

    public Page<Movie> findAllEntities(int page, int size, String sortBy) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new BadRequestException("Parametro sortBy non valido");
        }
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(sortBy).descending());
        return moviesRepository.findAll(pageable);
    }

    public List<Genre> getGenresByMovieId(UUID movieId) {
        Movie movie = moviesRepository.findByIdWithGenres(movieId)
                .orElseThrow(() -> new NotFoundException(movieId));
        return new ArrayList<>(movie.getGenres());
    }

    @Transactional
    public List<MovieAvailabilityResponseDTO> getAvailabilitiesByMovieId(UUID movieId) {
        return movieAvailabilitiesRepository.findByMovieIdWithProvider(movieId).stream()
                .map(this::toAvailabilityResponseDTO)
                .toList();
    }

    private Movie importNewMovie(Long tmdbId) {
        TmdbMovieData tmdbData = tmdbClient.getMovieDetails(tmdbId);
        OmdbRatingsData omdbData = omdbClient.getRatingsByImdbId(tmdbData.imdbId());

        Movie movie = new Movie(tmdbData.tmdbId(), tmdbData.title());
        applyTmdbFields(movie, tmdbData);

        movie.setImdbRating(omdbData.imdbRating());
        movie.setMetascore(omdbData.metascore());
        movie.setCriticScore(calculateCriticScore(omdbData.imdbRating(), omdbData.metascore()));
        movie.setLastSyncedAt(LocalDateTime.now());

        for (TmdbGenreData g : tmdbData.genres()) {
            Genre genre = genreService.findOrCreate(g.tmdbGenreId(), g.name());
            if (movie.getGenres().stream().noneMatch(existing -> existing.getId().equals(genre.getId()))) {
                movie.getGenres().add(genre);
            }
        }

        Movie saved = moviesRepository.save(movie);
        saveAvailabilities(saved, tmdbData.availabilities());
        return saved;
    }

    private void applyTmdbFields(Movie movie, TmdbMovieData data) {
        movie.setImdbId(data.imdbId());
        movie.setTitle(data.title());
        movie.setOriginalTitle(data.originalTitle());
        movie.setOverview(data.overview());
        movie.setReleaseDate(data.releaseDate());
        movie.setRuntimeMinutes(data.runtimeMinutes());
        movie.setDirector(data.director());
        movie.setPosterUrl(data.posterUrl());
        movie.setBackdropUrl(data.backdropUrl());
        movie.setTrailerUrl(data.trailerUrl());
    }

    private void saveAvailabilities(Movie movie, List<TmdbProviderItemData> items) {
        if (items.isEmpty()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        List<MovieAvailability> toSave = new ArrayList<>();
        for (TmdbProviderItemData item : items) {
            StreamingProvider provider = streamingProviderService.findOrCreate(
                    item.tmdbProviderId(),
                    item.name(),
                    item.logoUrl()
            );
            toSave.add(new MovieAvailability(
                    movie,
                    provider,
                    item.countryCode(),
                    item.availabilityType(),
                    item.providerLink(),
                    now
            ));
        }
        movieAvailabilitiesRepository.saveAll(toSave);
    }

    private Double calculateCriticScore(Double imdbRating, Integer metascore) {
        if (imdbRating != null && metascore != null) {
            double avg = ((imdbRating * 10.0) + metascore) / 2.0;
            return Math.round(avg * 10.0) / 10.0;
        }
        if (imdbRating != null) {
            return Math.round((imdbRating * 10.0) * 10.0) / 10.0;
        }
        if (metascore != null) {
            return metascore.doubleValue();
        }
        return null;
    }

    public MovieSummaryResponseDTO toSummaryResponseDTO(Movie movie) {
        List<String> genreNames = movie.getGenres().stream()
                .map(Genre::getName)
                .sorted()
                .toList();

        return new MovieSummaryResponseDTO(
                movie.getId(),
                movie.getTmdbId(),
                movie.getTitle(),
                movie.getReleaseDate(),
                movie.getRuntimeMinutes(),
                movie.getPosterUrl(),
                movie.getImdbRating(),
                movie.getMetascore(),
                movie.getCriticScore(),
                genreNames
        );
    }

    public MovieDetailResponseDTO toDetailResponseDTO(Movie movie) {
        List<GenreResponseDTO> genres = movie.getGenres().stream()
                .map(genreService::toResponseDTO)
                .toList();

        List<MovieAvailabilityResponseDTO> availabilities = movieAvailabilitiesRepository
                .findByMovieIdWithProvider(movie.getId()).stream()
                .map(this::toAvailabilityResponseDTO)
                .toList();

        return new MovieDetailResponseDTO(
                movie.getId(),
                movie.getTmdbId(),
                movie.getImdbId(),
                movie.getTitle(),
                movie.getOriginalTitle(),
                movie.getOverview(),
                movie.getReleaseDate(),
                movie.getRuntimeMinutes(),
                movie.getDirector(),
                movie.getPosterUrl(),
                movie.getBackdropUrl(),
                movie.getTrailerUrl(),
                movie.getImdbRating(),
                movie.getMetascore(),
                movie.getCriticScore(),
                movie.getLastSyncedAt(),
                genres,
                availabilities
        );
    }

    public MovieAvailabilityResponseDTO toAvailabilityResponseDTO(MovieAvailability availability) {
        return new MovieAvailabilityResponseDTO(
                availability.getId(),
                availability.getProvider().getId(),
                availability.getProvider().getName(),
                availability.getProvider().getLogoUrl(),
                availability.getCountryCode(),
                availability.getAvailabilityType(),
                availability.getProviderLink()
        );
    }
}
