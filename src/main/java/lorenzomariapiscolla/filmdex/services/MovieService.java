package lorenzomariapiscolla.filmdex.services;

import lorenzomariapiscolla.filmdex.dto.external.OmdbRatingsData;
import lorenzomariapiscolla.filmdex.dto.external.TmdbGenreData;
import lorenzomariapiscolla.filmdex.dto.external.TmdbMovieData;
import lorenzomariapiscolla.filmdex.dto.external.TmdbProviderItemData;
import lorenzomariapiscolla.filmdex.dto.movies.GenreResponseDTO;
import lorenzomariapiscolla.filmdex.dto.movies.ImportMovieResultDTO;
import lorenzomariapiscolla.filmdex.dto.movies.MovieAvailabilityResponseDTO;
import lorenzomariapiscolla.filmdex.dto.movies.MovieDetailResponseDTO;
import lorenzomariapiscolla.filmdex.dto.movies.MovieSummaryResponseDTO;
import lorenzomariapiscolla.filmdex.dto.movies.TmdbSearchItemResponseDTO;
import lorenzomariapiscolla.filmdex.dto.movies.TmdbSearchPageResponseDTO;
import lorenzomariapiscolla.filmdex.entities.Genre;
import lorenzomariapiscolla.filmdex.entities.Movie;
import lorenzomariapiscolla.filmdex.entities.MovieAvailability;
import lorenzomariapiscolla.filmdex.entities.StreamingProvider;
import lorenzomariapiscolla.filmdex.exceptions.BadRequestException;
import lorenzomariapiscolla.filmdex.exceptions.NotFoundException;
import lorenzomariapiscolla.filmdex.repositories.MovieAvailabilitiesRepository;
import lorenzomariapiscolla.filmdex.repositories.MoviesRepository;
import lorenzomariapiscolla.filmdex.tools.OmdbClient;
import lorenzomariapiscolla.filmdex.tools.TmdbClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class MovieService {

    private final MoviesRepository moviesRepository;
    private final MovieAvailabilitiesRepository movieAvailabilitiesRepository;
    private final GenreService genreService;
    private final StreamingProviderService streamingProviderService;
    private final TmdbClient tmdbClient;
    private final OmdbClient omdbClient;

    public MovieService(MoviesRepository moviesRepository, MovieAvailabilitiesRepository movieAvailabilitiesRepository, GenreService genreService, StreamingProviderService streamingProviderService, TmdbClient tmdbClient, OmdbClient omdbClient) {
        this.moviesRepository = moviesRepository;
        this.movieAvailabilitiesRepository = movieAvailabilitiesRepository;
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
