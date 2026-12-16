package lorenzomariapiscolla.filmdex.dto.progress;

import lorenzomariapiscolla.filmdex.entities.WatchStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record WatchProgressResponseDTO(
        UUID id,
        UUID movieId,
        Long tmdbId,
        String movieTitle,
        String posterUrl,
        Integer runtimeMinutes,
        WatchStatus status,
        LocalDateTime updatedAt
) {
}
