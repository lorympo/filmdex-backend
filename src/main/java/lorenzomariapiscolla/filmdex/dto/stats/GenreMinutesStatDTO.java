package lorenzomariapiscolla.filmdex.dto.stats;

public record GenreMinutesStatDTO(
        String genreName,
        long totalMinutes,
        long moviesCount
) {
}
