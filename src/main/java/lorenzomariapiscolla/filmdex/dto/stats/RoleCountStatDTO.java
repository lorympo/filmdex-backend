package lorenzomariapiscolla.filmdex.dto.stats;

import lorenzomariapiscolla.filmdex.entities.Role;

public record RoleCountStatDTO(
        Role role,
        long usersCount
) {
}
