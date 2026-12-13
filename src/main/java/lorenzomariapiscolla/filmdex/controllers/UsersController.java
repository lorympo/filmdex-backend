package lorenzomariapiscolla.filmdex.controllers;

import lorenzomariapiscolla.filmdex.dto.users.*;
import lorenzomariapiscolla.filmdex.entities.User;
import lorenzomariapiscolla.filmdex.exceptions.ValidationException;
import lorenzomariapiscolla.filmdex.services.UserService;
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
@RequestMapping("/users")
public class UsersController {

    private final UserService userService;

    public UsersController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserResponseDTO getMe(@AuthenticationPrincipal User currentUser) {
        return userService.getMe(currentUser.getId());
    }

    @PutMapping("/me")
    public UserResponseDTO updateMe(
            @AuthenticationPrincipal User currentUser,
            @RequestBody @Validated UpdateProfileDTO body,
            BindingResult validationResult
    ) {
        checkValidation(validationResult);
        return userService.updateMe(currentUser.getId(), body);
    }

    @PutMapping("/me/providers")
    public UserResponseDTO updateMyProviders(
            @AuthenticationPrincipal User currentUser,
            @RequestBody @Validated UpdateProvidersDTO body,
            BindingResult validationResult
    ) {
        checkValidation(validationResult);
        return userService.updateMyProviders(currentUser.getId(), body);
    }

    @PatchMapping("/me/avatar")
    public UserResponseDTO uploadMyAvatar(
            @AuthenticationPrincipal User currentUser,
            @RequestParam("avatar") MultipartFile file
    ) {
        return userService.uploadMyAvatar(currentUser.getId(), file);
    }

    @PatchMapping("/me/password")
    public UserResponseDTO changeMyPassword(
            @AuthenticationPrincipal User currentUser,
            @RequestBody @Validated ChangePasswordDTO body,
            BindingResult validationResult
    ) {
        checkValidation(validationResult);
        return userService.changeMyPassword(currentUser.getId(), body);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public Page<UserResponseDTO> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "registrationDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        return userService.findAll(page, size, sortBy, direction);
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public UserResponseDTO getById(@PathVariable UUID userId) {
        return userService.getById(userId);
    }

    @PatchMapping("/{userId}/role")
    @PreAuthorize("hasAuthority('ADMIN')")
    public UserResponseDTO updateRole(
            @PathVariable UUID userId,
            @RequestBody @Validated UpdateRoleDTO body,
            BindingResult validationResult,
            @AuthenticationPrincipal User currentAdmin
    ) {
        checkValidation(validationResult);
        return userService.updateRole(userId, body, currentAdmin.getId());
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ADMIN')")
    public void deleteUser(@PathVariable UUID userId, @AuthenticationPrincipal User currentAdmin) {
        userService.findByIdAndDelete(userId, currentAdmin.getId());
    }

    private void checkValidation(BindingResult validationResult) {
        if (validationResult.hasErrors()) {
            List<String> errorsList = validationResult.getFieldErrors().stream()
                    .map(fieldError -> fieldError.getDefaultMessage())
                    .toList();
            throw new ValidationException(errorsList);
        }
    }
}
