package lorenzomariapiscolla.filmdex.dto.lists;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserListDTO(
        @NotBlank(message = "Il titolo della lista è obbligatorio")
        @Size(min = 2, max = 150, message = "Il titolo deve avere tra 2 e 150 caratteri")
        String title,
        @Size(max = 2000, message = "Le note personali non possono superare 2000 caratteri")
        String personalNotes
) {
}
