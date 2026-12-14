package lorenzomariapiscolla.filmdex.dto.movies;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record MovieSummaryResponseDTO(
        UUID id,
        Long tmdbId,
        String title,
        LocalDate releaseDate,
        Integer runtimeMinutes,
        String posterUrl,
        Double imdbRating,
        Integer metascore,
        Double criticScore,
        List<String> genres
) {
}
