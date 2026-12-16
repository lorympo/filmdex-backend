package lorenzomariapiscolla.filmdex.dto.lists;

import lorenzomariapiscolla.filmdex.dto.movies.MovieSummaryResponseDTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UserListDetailResponseDTO(
        UUID id,
        String title,
        boolean defaultWatchlist,
        String personalNotes,
        LocalDateTime createdAt,
        List<MovieSummaryResponseDTO> movies
) {
}
