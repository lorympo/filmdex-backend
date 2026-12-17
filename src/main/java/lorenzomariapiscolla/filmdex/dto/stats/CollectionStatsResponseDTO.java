package lorenzomariapiscolla.filmdex.dto.stats;

import java.util.UUID;

public record CollectionStatsResponseDTO(
        UUID collectionId,
        String title,
        long moviesCount,
        Double averageRuntimeMinutes,
        Double averageImdbRating,
        Double averageMetascore
) {
}
