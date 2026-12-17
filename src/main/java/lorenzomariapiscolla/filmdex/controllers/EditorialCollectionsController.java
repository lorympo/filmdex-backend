package lorenzomariapiscolla.filmdex.controllers;

import lorenzomariapiscolla.filmdex.dto.lists.EditorialCollectionDetailResponseDTO;
import lorenzomariapiscolla.filmdex.dto.lists.EditorialCollectionSummaryResponseDTO;
import lorenzomariapiscolla.filmdex.dto.lists.NewEditorialCollectionDTO;
import lorenzomariapiscolla.filmdex.dto.lists.UpdateEditorialCollectionDTO;
import lorenzomariapiscolla.filmdex.dto.stats.CollectionStatsResponseDTO;
import lorenzomariapiscolla.filmdex.entities.User;
import lorenzomariapiscolla.filmdex.exceptions.ValidationException;
import lorenzomariapiscolla.filmdex.services.EditorialCollectionService;
import lorenzomariapiscolla.filmdex.services.StatsService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/collections")
public class EditorialCollectionsController {

    private final EditorialCollectionService editorialCollectionService;
    private final StatsService statsService;

    public EditorialCollectionsController(
            EditorialCollectionService editorialCollectionService,
            StatsService statsService
    ) {
        this.editorialCollectionService = editorialCollectionService;
        this.statsService = statsService;
    }

    @GetMapping
    public Page<EditorialCollectionSummaryResponseDTO> findAll(
            @RequestParam(required = false) String themeCategory,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        return editorialCollectionService.findAll(themeCategory, featured, page, size, sortBy, direction);
    }

    @GetMapping("/{collectionId}")
    public EditorialCollectionDetailResponseDTO getById(@PathVariable UUID collectionId) {
        return editorialCollectionService.getById(collectionId);
    }

    @GetMapping("/{collectionId}/stats")
    public CollectionStatsResponseDTO getStats(@PathVariable UUID collectionId) {
        return statsService.getCollectionStats(collectionId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('CURATOR', 'ADMIN')")
    public EditorialCollectionDetailResponseDTO create(
            @AuthenticationPrincipal User currentUser,
            @RequestBody @Validated NewEditorialCollectionDTO body,
            BindingResult validationResult
    ) {
        if (validationResult.hasErrors()) {
            List<String> errors = validationResult.getFieldErrors().stream()
                    .map(err -> err.getDefaultMessage())
                    .toList();
            throw new ValidationException(errors);
        }
        return editorialCollectionService.create(currentUser, body);
    }

    @PutMapping("/{collectionId}")
    @PreAuthorize("hasAnyAuthority('CURATOR', 'ADMIN')")
    public EditorialCollectionDetailResponseDTO update(
            @PathVariable UUID collectionId,
            @AuthenticationPrincipal User currentUser,
            @RequestBody @Validated UpdateEditorialCollectionDTO body,
            BindingResult validationResult
    ) {
        if (validationResult.hasErrors()) {
            List<String> errors = validationResult.getFieldErrors().stream()
                    .map(err -> err.getDefaultMessage())
                    .toList();
            throw new ValidationException(errors);
        }
        return editorialCollectionService.findByIdAndUpdate(collectionId, currentUser, body);
    }

    @PatchMapping("/{collectionId}/cover")
    @PreAuthorize("hasAnyAuthority('CURATOR', 'ADMIN')")
    public EditorialCollectionDetailResponseDTO uploadCover(
            @PathVariable UUID collectionId,
            @RequestParam("cover") MultipartFile file,
            @AuthenticationPrincipal User currentUser
    ) {
        return editorialCollectionService.uploadCover(collectionId, file, currentUser);
    }

    @PostMapping("/{collectionId}/movies/{movieId}")
    @PreAuthorize("hasAnyAuthority('CURATOR', 'ADMIN')")
    public EditorialCollectionDetailResponseDTO addMovie(
            @PathVariable UUID collectionId,
            @PathVariable UUID movieId,
            @AuthenticationPrincipal User currentUser
    ) {
        return editorialCollectionService.addMovie(collectionId, movieId, currentUser);
    }

    @PostMapping("/{collectionId}/movies/tmdb/{tmdbId}")
    @PreAuthorize("hasAnyAuthority('CURATOR', 'ADMIN')")
    public EditorialCollectionDetailResponseDTO addMovieByTmdbId(
            @PathVariable UUID collectionId,
            @PathVariable Long tmdbId,
            @AuthenticationPrincipal User currentUser
    ) {
        return editorialCollectionService.addMovieByTmdbId(collectionId, tmdbId, currentUser);
    }

    @DeleteMapping("/{collectionId}/movies/{movieId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyAuthority('CURATOR', 'ADMIN')")
    public void removeMovie(
            @PathVariable UUID collectionId,
            @PathVariable UUID movieId,
            @AuthenticationPrincipal User currentUser
    ) {
        editorialCollectionService.removeMovie(collectionId, movieId, currentUser);
    }

    @DeleteMapping("/{collectionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyAuthority('CURATOR', 'ADMIN')")
    public void delete(
            @PathVariable UUID collectionId,
            @AuthenticationPrincipal User currentUser
    ) {
        editorialCollectionService.findByIdAndDelete(collectionId, currentUser);
    }
}
