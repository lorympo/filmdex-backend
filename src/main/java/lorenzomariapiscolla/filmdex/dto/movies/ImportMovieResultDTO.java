package lorenzomariapiscolla.filmdex.dto.movies;

public record ImportMovieResultDTO(
        MovieDetailResponseDTO movie,
        boolean created
) {
}
