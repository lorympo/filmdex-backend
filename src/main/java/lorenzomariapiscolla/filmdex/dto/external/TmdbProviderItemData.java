package lorenzomariapiscolla.filmdex.dto.external;

import lorenzomariapiscolla.filmdex.entities.AvailabilityType;

public record TmdbProviderItemData(
        Integer tmdbProviderId,
        String name,
        String logoUrl,
        String countryCode,
        AvailabilityType availabilityType,
        String providerLink
) {
}
