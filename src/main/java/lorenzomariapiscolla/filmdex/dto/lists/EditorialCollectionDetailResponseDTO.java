package lorenzomariapiscolla.filmdex.dto.lists;

import lorenzomariapiscolla.filmdex.dto.movies.MovieSummaryResponseDTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record EditorialCollectionDetailResponseDTO(
        UUID id,
        String title,
        String description,
        String coverImageUrl,
        String themeCategory,
        boolean featured,
        UUID curatorId,
        String curatorName,
        LocalDateTime createdAt,
        List<MovieSummaryResponseDTO> movies
) {
}
