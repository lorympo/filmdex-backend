package lorenzomariapiscolla.filmdex.dto.errors;

import java.time.LocalDateTime;

public record ErrorDTO(
        String message,
        LocalDateTime timestamp
) {
}
