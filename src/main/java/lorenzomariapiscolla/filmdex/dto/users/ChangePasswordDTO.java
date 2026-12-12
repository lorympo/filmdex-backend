package lorenzomariapiscolla.filmdex.dto.users;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangePasswordDTO(
        @NotBlank(message = "La password attuale è obbligatoria")
        String currentPassword,

        @NotBlank(message = "La nuova password è obbligatoria")
        @Size(min = 8, max = 64, message = "La nuova password deve avere tra 8 e 64 caratteri")
        @Pattern(regexp = "^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z]).{8,}$", message = "La nuova password deve contenere almeno 8 caratteri, una maiuscola, una minuscola e un numero")
        String newPassword
) {
}
