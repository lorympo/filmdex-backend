package lorenzomariapiscolla.filmdex.dto.movies;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record MovieDetailResponseDTO(
        UUID id,
        Long tmdbId,
        String imdbId,
        String title,
        String originalTitle,
        String overview,
        LocalDate releaseDate,
        Integer runtimeMinutes,
        String director,
        String posterUrl,
        String backdropUrl,
        String trailerUrl,
        Double imdbRating,
        Integer metascore,
        Double criticScore,
        LocalDateTime lastSyncedAt,
        List<GenreResponseDTO> genres,
        List<MovieAvailabilityResponseDTO> availabilities
) {
}
