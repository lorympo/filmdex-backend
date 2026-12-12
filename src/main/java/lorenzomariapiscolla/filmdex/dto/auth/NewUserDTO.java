package lorenzomariapiscolla.filmdex.dto.auth;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record NewUserDTO(
        @NotBlank(message = "Il nome è obbligatorio")
        @Size(min = 2, max = 50, message = "Il nome deve avere tra 2 e 50 caratteri")
        String firstName,

        @NotBlank(message = "Il cognome è obbligatorio")
        @Size(min = 2, max = 50, message = "Il cognome deve avere tra 2 e 50 caratteri")
        String lastName,

        @NotBlank(message = "L'email è obbligatoria")
        @Email(message = "Formato email non valido")
        @Size(max = 100, message = "L'email non può superare 100 caratteri")
        String email,

        @NotBlank(message = "La password è obbligatoria")
        @Size(min = 8, max = 64, message = "La password deve avere tra 8 e 64 caratteri")
        @Pattern(regexp = "^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z]).{8,}$", message = "La password deve contenere almeno 8 caratteri, una maiuscola, una minuscola e un numero")
        String password,

        @Past(message = "La data di nascita deve essere nel passato")
        LocalDate dateOfBirth,

        @Pattern(regexp = "^[A-Za-z]{2}$", message = "Il codice paese deve contenere esattamente 2 lettere ISO (es. IT)")
        String preferredCountry
) {
}
