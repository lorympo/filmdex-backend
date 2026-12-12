package lorenzomariapiscolla.filmdex.dto.users;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateProfileDTO(
        @NotBlank(message = "Il nome è obbligatorio")
        @Size(min = 2, max = 50, message = "Il nome deve avere tra 2 e 50 caratteri")
        String firstName,

        @NotBlank(message = "Il cognome è obbligatorio")
        @Size(min = 2, max = 50, message = "Il cognome deve avere tra 2 e 50 caratteri")
        String lastName,

        @Past(message = "La data di nascita deve essere nel passato")
        LocalDate dateOfBirth,

        @NotBlank(message = "Il codice paese è obbligatorio")
        @Pattern(regexp = "^[A-Za-z]{2}$", message = "Il codice paese deve contenere esattamente 2 lettere ISO (es. IT)")
        String preferredCountry
) {
}
