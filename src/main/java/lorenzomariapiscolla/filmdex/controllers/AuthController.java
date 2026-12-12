package lorenzomariapiscolla.filmdex.controllers;

import lorenzomariapiscolla.filmdex.dto.auth.LoginDTO;
import lorenzomariapiscolla.filmdex.dto.auth.LoginResponseDTO;
import lorenzomariapiscolla.filmdex.dto.auth.NewUserDTO;
import lorenzomariapiscolla.filmdex.dto.users.UserResponseDTO;
import lorenzomariapiscolla.filmdex.exceptions.ValidationException;
import lorenzomariapiscolla.filmdex.services.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO register(@RequestBody @Validated NewUserDTO body, BindingResult validationResult) {
        checkValidation(validationResult);
        return authService.register(body);
    }

    @PostMapping("/login")
    public LoginResponseDTO login(@RequestBody @Validated LoginDTO body, BindingResult validationResult) {
        checkValidation(validationResult);
        return authService.checkCredentialsAndGenerateToken(body);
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
