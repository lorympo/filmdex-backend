package lorenzomariapiscolla.filmdex.dto.lists;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateEditorialCollectionDTO(
        @NotBlank(message = "Il titolo della collezione è obbligatorio")
        @Size(min = 3, max = 150, message = "Il titolo deve avere tra 3 e 150 caratteri")
        String title,
        @NotBlank(message = "La descrizione è obbligatoria")
        @Size(min = 10, max = 2000, message = "La descrizione deve avere tra 10 e 2000 caratteri")
        String description,
        @NotBlank(message = "La categoria tematica è obbligatoria")
        @Size(min = 2, max = 100, message = "La categoria deve avere tra 2 e 100 caratteri")
        String themeCategory,
        boolean featured
) {
}
