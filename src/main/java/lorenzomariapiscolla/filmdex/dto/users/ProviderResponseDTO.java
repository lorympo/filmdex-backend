package lorenzomariapiscolla.filmdex.dto.users;

import java.util.UUID;

public record ProviderResponseDTO(
        UUID id,
        Integer tmdbProviderId,
        String name,
        String logoUrl
) {
}
