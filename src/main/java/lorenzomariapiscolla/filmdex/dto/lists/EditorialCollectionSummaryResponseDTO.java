package lorenzomariapiscolla.filmdex.dto.lists;

import java.time.LocalDateTime;
import java.util.UUID;

public record EditorialCollectionSummaryResponseDTO(
        UUID id,
        String title,
        String description,
        String coverImageUrl,
        String themeCategory,
        boolean featured,
        String curatorName,
        LocalDateTime createdAt,
        int moviesCount
) {
}
