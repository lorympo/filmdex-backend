package lorenzomariapiscolla.filmdex.dto.lists;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserListSummaryResponseDTO(
        UUID id,
        String title,
        boolean defaultWatchlist,
        String personalNotes,
        LocalDateTime createdAt,
        int moviesCount
) {
}
