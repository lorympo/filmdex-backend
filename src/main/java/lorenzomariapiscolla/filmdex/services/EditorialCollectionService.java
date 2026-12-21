package lorenzomariapiscolla.filmdex.services;

import lorenzomariapiscolla.filmdex.dto.lists.EditorialCollectionDetailResponseDTO;
import lorenzomariapiscolla.filmdex.dto.lists.EditorialCollectionSummaryResponseDTO;
import lorenzomariapiscolla.filmdex.dto.lists.NewEditorialCollectionDTO;
import lorenzomariapiscolla.filmdex.dto.lists.UpdateEditorialCollectionDTO;
import lorenzomariapiscolla.filmdex.dto.movies.MovieSummaryResponseDTO;
import lorenzomariapiscolla.filmdex.entities.EditorialCollection;
import lorenzomariapiscolla.filmdex.entities.Movie;
import lorenzomariapiscolla.filmdex.entities.Role;
import lorenzomariapiscolla.filmdex.entities.User;
import lorenzomariapiscolla.filmdex.exceptions.BadRequestException;
import lorenzomariapiscolla.filmdex.exceptions.ForbiddenException;
import lorenzomariapiscolla.filmdex.exceptions.NotFoundException;
import lorenzomariapiscolla.filmdex.repositories.EditorialCollectionsRepository;
import lorenzomariapiscolla.filmdex.tools.CloudinaryUploader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class EditorialCollectionService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "title");

    private final EditorialCollectionsRepository editorialCollectionsRepository;
    private final MovieService movieService;
    private final CloudinaryUploader cloudinaryUploader;

    public EditorialCollectionService(
            EditorialCollectionsRepository editorialCollectionsRepository,
            MovieService movieService,
            CloudinaryUploader cloudinaryUploader
    ) {
        this.editorialCollectionsRepository = editorialCollectionsRepository;
        this.movieService = movieService;
        this.cloudinaryUploader = cloudinaryUploader;
    }

    @Transactional
    public Page<EditorialCollectionSummaryResponseDTO> findAll(
            String themeCategory,
            Boolean featured,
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

        Sort sort = "asc".equalsIgnoreCase(direction) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);

        boolean filterTheme = themeCategory != null && !themeCategory.isBlank();
        String safeTheme = filterTheme ? themeCategory.trim().toLowerCase() : "";
        boolean filterFeatured = featured != null;
        boolean safeFeatured = Boolean.TRUE.equals(featured);

        return editorialCollectionsRepository
                .findFilteredCollections(filterTheme, safeTheme, filterFeatured, safeFeatured, pageable)
                .map(this::toSummaryResponseDTO);
    }

    @Transactional
    public EditorialCollectionDetailResponseDTO getById(UUID collectionId) {
        EditorialCollection collection = editorialCollectionsRepository.findByIdWithMovies(collectionId)
                .orElseThrow(() -> new NotFoundException(collectionId));
        return toDetailResponseDTO(collection);
    }

    @Transactional
    public EditorialCollectionDetailResponseDTO create(User currentUser, NewEditorialCollectionDTO body) {
        EditorialCollection collection = new EditorialCollection(
                body.title().trim(),
                currentUser,
                LocalDateTime.now(),
                body.description().trim(),
                null,
                body.themeCategory().trim(),
                body.featured()
        );
        return toDetailResponseDTO(editorialCollectionsRepository.save(collection));
    }

    @Transactional
    public EditorialCollectionDetailResponseDTO findByIdAndUpdate(
            UUID collectionId,
            User currentUser,
            UpdateEditorialCollectionDTO body
    ) {
        EditorialCollection collection = editorialCollectionsRepository.findByIdWithMovies(collectionId)
                .orElseThrow(() -> new NotFoundException(collectionId));
        verifyCuratorOrAdmin(collection, currentUser);

        collection.setTitle(body.title().trim());
        collection.setDescription(body.description().trim());
        collection.setThemeCategory(body.themeCategory().trim());
        collection.setFeatured(body.featured());

        return toDetailResponseDTO(editorialCollectionsRepository.save(collection));
    }

    @Transactional
    public EditorialCollectionDetailResponseDTO uploadCover(
            UUID collectionId,
            MultipartFile file,
            User currentUser
    ) {
        EditorialCollection collection = editorialCollectionsRepository.findByIdWithMovies(collectionId)
                .orElseThrow(() -> new NotFoundException(collectionId));
        verifyCuratorOrAdmin(collection, currentUser);

        String coverUrl = cloudinaryUploader.uploadCollectionCover(file);
        collection.setCoverImageUrl(coverUrl);

        return toDetailResponseDTO(editorialCollectionsRepository.save(collection));
    }

    @Transactional
    public EditorialCollectionDetailResponseDTO addMovie(UUID collectionId, UUID movieId, User currentUser) {
        EditorialCollection collection = editorialCollectionsRepository.findByIdWithMovies(collectionId)
                .orElseThrow(() -> new NotFoundException(collectionId));
        verifyCuratorOrAdmin(collection, currentUser);

        boolean alreadyPresent = collection.getMovies().stream().anyMatch(m -> m.getId().equals(movieId));
        if (alreadyPresent) {
            throw new BadRequestException("Il film è già presente nella collezione");
        }

        Movie movie = movieService.findById(movieId);
        collection.getMovies().add(movie);
        return toDetailResponseDTO(editorialCollectionsRepository.save(collection));
    }

    @Transactional
    public EditorialCollectionDetailResponseDTO addMovieByTmdbId(UUID collectionId, Long tmdbId, User currentUser) {
        EditorialCollection collection = editorialCollectionsRepository.findByIdWithMovies(collectionId)
                .orElseThrow(() -> new NotFoundException(collectionId));
        verifyCuratorOrAdmin(collection, currentUser);

        Movie movie = movieService.importOrGetEntityByTmdbId(tmdbId);
        boolean alreadyPresent = collection.getMovies().stream().anyMatch(m -> m.getId().equals(movie.getId()));
        if (alreadyPresent) {
            throw new BadRequestException("Il film è già presente nella collezione");
        }

        collection.getMovies().add(movie);
        return toDetailResponseDTO(editorialCollectionsRepository.save(collection));
    }

    @Transactional
    public void removeMovie(UUID collectionId, UUID movieId, User currentUser) {
        EditorialCollection collection = editorialCollectionsRepository.findByIdWithMovies(collectionId)
                .orElseThrow(() -> new NotFoundException(collectionId));
        verifyCuratorOrAdmin(collection, currentUser);

        boolean removed = collection.getMovies().removeIf(m -> m.getId().equals(movieId));
        if (!removed) {
            throw new NotFoundException("Film non presente nella collezione");
        }
        editorialCollectionsRepository.save(collection);
    }

    @Transactional
    public void findByIdAndDelete(UUID collectionId, User currentUser) {
        EditorialCollection collection = editorialCollectionsRepository.findByIdWithMovies(collectionId)
                .orElseThrow(() -> new NotFoundException(collectionId));
        verifyCuratorOrAdmin(collection, currentUser);

        collection.getMovies().clear();
        editorialCollectionsRepository.delete(collection);
    }

    @Transactional
    public List<EditorialCollection> findAllEntities(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("createdAt").descending());
        return editorialCollectionsRepository
                .findFilteredCollections(false, "", false, false, pageable)
                .getContent();
    }

    public List<Movie> getMoviesByCollectionId(UUID collectionId) {
        EditorialCollection collection = editorialCollectionsRepository.findByIdWithMovies(collectionId)
                .orElseThrow(() -> new NotFoundException(collectionId));
        return new ArrayList<>(collection.getMovies());
    }

    private void verifyCuratorOrAdmin(EditorialCollection collection, User currentUser) {
        if (currentUser.getRole() != Role.ADMIN && !collection.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Non hai i permessi per modificare questa collezione");
        }
    }

    private EditorialCollectionSummaryResponseDTO toSummaryResponseDTO(EditorialCollection collection) {
        String curatorName = collection.getCreatedBy().getFirstName() + " " + collection.getCreatedBy().getLastName();
        return new EditorialCollectionSummaryResponseDTO(
                collection.getId(),
                collection.getTitle(),
                collection.getDescription(),
                collection.getCoverImageUrl(),
                collection.getThemeCategory(),
                collection.isFeatured(),
                curatorName,
                collection.getCreatedAt(),
                collection.getMovies().size()
        );
    }

    private EditorialCollectionDetailResponseDTO toDetailResponseDTO(EditorialCollection collection) {
        String curatorName = collection.getCreatedBy().getFirstName() + " " + collection.getCreatedBy().getLastName();
        List<MovieSummaryResponseDTO> movies = collection.getMovies().stream()
                .map(movieService::toSummaryResponseDTO)
                .toList();
        return new EditorialCollectionDetailResponseDTO(
                collection.getId(),
                collection.getTitle(),
                collection.getDescription(),
                collection.getCoverImageUrl(),
                collection.getThemeCategory(),
                collection.isFeatured(),
                collection.getCreatedBy().getId(),
                curatorName,
                collection.getCreatedAt(),
                movies
        );
    }
}