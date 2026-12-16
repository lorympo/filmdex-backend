package lorenzomariapiscolla.filmdex.dto.progress;

import jakarta.validation.constraints.NotNull;
import lorenzomariapiscolla.filmdex.entities.WatchStatus;

public record UpdateWatchProgressDTO(
        @NotNull(message = "Lo stato di visione è obbligatorio")
        WatchStatus status
) {
}
