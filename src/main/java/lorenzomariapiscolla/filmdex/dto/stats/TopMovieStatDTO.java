package lorenzomariapiscolla.filmdex.dto.stats;

import java.util.UUID;

public record TopMovieStatDTO(
        UUID movieId,
        String title,
        long count
) {
}
