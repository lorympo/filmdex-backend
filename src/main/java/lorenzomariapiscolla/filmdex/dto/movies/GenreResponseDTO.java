package lorenzomariapiscolla.filmdex.dto.movies;

import java.util.UUID;

public record GenreResponseDTO(
        UUID id,
        Integer tmdbGenreId,
        String name
) {
}
