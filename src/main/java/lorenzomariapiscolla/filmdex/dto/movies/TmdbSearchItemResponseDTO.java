package lorenzomariapiscolla.filmdex.dto.movies;

public record TmdbSearchItemResponseDTO(
        Long tmdbId,
        String title,
        String originalTitle,
        String overview,
        String releaseDate,
        String posterUrl,
        boolean alreadyImported
) {
}
