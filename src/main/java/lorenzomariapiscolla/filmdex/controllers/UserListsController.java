package lorenzomariapiscolla.filmdex.controllers;

import lorenzomariapiscolla.filmdex.dto.lists.NewUserListDTO;
import lorenzomariapiscolla.filmdex.dto.lists.UpdateUserListDTO;
import lorenzomariapiscolla.filmdex.dto.lists.UserListDetailResponseDTO;
import lorenzomariapiscolla.filmdex.dto.lists.UserListSummaryResponseDTO;
import lorenzomariapiscolla.filmdex.entities.User;
import lorenzomariapiscolla.filmdex.exceptions.ValidationException;
import lorenzomariapiscolla.filmdex.services.UserListService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/lists")
public class UserListsController {

    private final UserListService userListService;

    public UserListsController(UserListService userListService) {
        this.userListService = userListService;
    }

    @GetMapping
    public List<UserListSummaryResponseDTO> getMyLists(@AuthenticationPrincipal User currentUser) {
        return userListService.getMyLists(currentUser.getId());
    }

    @GetMapping("/{listId}")
    public UserListDetailResponseDTO getById(
            @PathVariable UUID listId,
            @AuthenticationPrincipal User currentUser
    ) {
        return userListService.getById(listId, currentUser);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserListDetailResponseDTO createList(
            @AuthenticationPrincipal User currentUser,
            @RequestBody @Validated NewUserListDTO body,
            BindingResult validationResult
    ) {
        if (validationResult.hasErrors()) {
            List<String> errors = validationResult.getFieldErrors().stream()
                    .map(err -> err.getDefaultMessage())
                    .toList();
            throw new ValidationException(errors);
        }
        return userListService.createList(currentUser, body);
    }

    @PutMapping("/{listId}")
    public UserListDetailResponseDTO updateList(
            @PathVariable UUID listId,
            @AuthenticationPrincipal User currentUser,
            @RequestBody @Validated UpdateUserListDTO body,
            BindingResult validationResult
    ) {
        if (validationResult.hasErrors()) {
            List<String> errors = validationResult.getFieldErrors().stream()
                    .map(err -> err.getDefaultMessage())
                    .toList();
            throw new ValidationException(errors);
        }
        return userListService.findByIdAndUpdate(listId, currentUser, body);
    }

    @PostMapping("/{listId}/movies/{movieId}")
    public UserListDetailResponseDTO addMovie(
            @PathVariable UUID listId,
            @PathVariable UUID movieId,
            @AuthenticationPrincipal User currentUser
    ) {
        return userListService.addMovie(listId, movieId, currentUser);
    }

    @PostMapping("/{listId}/movies/tmdb/{tmdbId}")
    public UserListDetailResponseDTO addMovieByTmdbId(
            @PathVariable UUID listId,
            @PathVariable Long tmdbId,
            @AuthenticationPrincipal User currentUser
    ) {
        return userListService.addMovieByTmdbId(listId, tmdbId, currentUser);
    }

    @DeleteMapping("/{listId}/movies/{movieId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMovie(
            @PathVariable UUID listId,
            @PathVariable UUID movieId,
            @AuthenticationPrincipal User currentUser
    ) {
        userListService.removeMovie(listId, movieId, currentUser);
    }

    @DeleteMapping("/{listId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteList(
            @PathVariable UUID listId,
            @AuthenticationPrincipal User currentUser
    ) {
        userListService.findByIdAndDelete(listId, currentUser);
    }
}
