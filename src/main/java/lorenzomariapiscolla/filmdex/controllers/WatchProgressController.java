package lorenzomariapiscolla.filmdex.controllers;

import lorenzomariapiscolla.filmdex.dto.progress.UpdateWatchProgressDTO;
import lorenzomariapiscolla.filmdex.dto.progress.WatchProgressResponseDTO;
import lorenzomariapiscolla.filmdex.entities.User;
import lorenzomariapiscolla.filmdex.entities.WatchStatus;
import lorenzomariapiscolla.filmdex.exceptions.ValidationException;
import lorenzomariapiscolla.filmdex.services.WatchProgressService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/progress")
public class WatchProgressController {

    private final WatchProgressService watchProgressService;

    public WatchProgressController(WatchProgressService watchProgressService) {
        this.watchProgressService = watchProgressService;
    }

    @GetMapping
    public Page<WatchProgressResponseDTO> getMyProgress(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(required = false) WatchStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "updatedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        return watchProgressService.getMyProgress(currentUser.getId(), status, page, size, sortBy, direction);
    }

    @PutMapping("/{movieId}")
    public WatchProgressResponseDTO upsertProgress(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID movieId,
            @RequestBody @Validated UpdateWatchProgressDTO body,
            BindingResult validationResult
    ) {
        if (validationResult.hasErrors()) {
            List<String> errors = validationResult.getFieldErrors().stream()
                    .map(err -> err.getDefaultMessage())
                    .toList();
            throw new ValidationException(errors);
        }
        return watchProgressService.upsertProgress(currentUser, movieId, body);
    }

    @PutMapping("/tmdb/{tmdbId}")
    public WatchProgressResponseDTO upsertProgressByTmdbId(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long tmdbId,
            @RequestBody @Validated UpdateWatchProgressDTO body,
            BindingResult validationResult
    ) {
        if (validationResult.hasErrors()) {
            List<String> errors = validationResult.getFieldErrors().stream()
                    .map(err -> err.getDefaultMessage())
                    .toList();
            throw new ValidationException(errors);
        }
        return watchProgressService.upsertProgressByTmdbId(currentUser, tmdbId, body);
    }

    @DeleteMapping("/{movieId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProgress(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID movieId
    ) {
        watchProgressService.deleteProgress(currentUser.getId(), movieId);
    }
}
