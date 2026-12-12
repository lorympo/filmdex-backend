package lorenzomariapiscolla.filmdex.dto.users;

import lorenzomariapiscolla.filmdex.entities.Role;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record UserResponseDTO(
        UUID id,
        String firstName,
        String lastName,
        String email,
        String avatarUrl,
        LocalDate dateOfBirth,
        String preferredCountry,
        LocalDate registrationDate,
        Role role,
        List<ProviderResponseDTO> subscribedProviders
) {
}
