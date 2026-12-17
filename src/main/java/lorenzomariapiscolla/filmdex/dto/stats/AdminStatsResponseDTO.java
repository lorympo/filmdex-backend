package lorenzomariapiscolla.filmdex.dto.stats;

import java.util.List;

public record AdminStatsResponseDTO(
        long totalUsers,
        long totalMovies,
        long totalUserLists,
        long totalEditorialCollections,
        List<RoleCountStatDTO> usersByRole,
        List<TopMovieStatDTO> mostTrackedMovies,
        List<ProviderHighRatedStatDTO> topProvidersByHighRatedMovies,
        List<ProviderSubscribersStatDTO> mostSubscribedProviders
) {
}
