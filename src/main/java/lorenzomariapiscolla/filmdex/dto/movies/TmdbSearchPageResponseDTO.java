package lorenzomariapiscolla.filmdex.dto.movies;

import java.util.List;

public record TmdbSearchPageResponseDTO(
        int page,
        int totalPages,
        int totalResults,
        List<TmdbSearchItemResponseDTO> results
) {
}
