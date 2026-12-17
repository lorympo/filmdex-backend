package lorenzomariapiscolla.filmdex.dto.stats;

import java.util.List;

public record UserStatsResponseDTO(
        long planToWatchCount,
        long completedCount,
        long totalWatchedMinutes,
        List<GenreMinutesStatDTO> minutesByGenre
) {
}
