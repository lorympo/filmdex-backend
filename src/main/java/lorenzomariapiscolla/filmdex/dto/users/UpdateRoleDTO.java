package lorenzomariapiscolla.filmdex.dto.users;

import jakarta.validation.constraints.NotNull;
import lorenzomariapiscolla.filmdex.entities.Role;

public record UpdateRoleDTO(
        @NotNull(message = "Il ruolo è obbligatorio")
        Role role
) {
}
