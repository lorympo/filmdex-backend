package lorenzomariapiscolla.filmdex.dto.movies;

import lorenzomariapiscolla.filmdex.entities.AvailabilityType;

import java.util.UUID;

public record MovieAvailabilityResponseDTO(
        UUID id,
        UUID providerId,
        String providerName,
        String logoUrl,
        String countryCode,
        AvailabilityType availabilityType,
        String providerLink
) {
}
