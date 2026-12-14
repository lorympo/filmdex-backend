package lorenzomariapiscolla.filmdex.dto.external;

import java.time.LocalDate;
import java.util.List;

public record TmdbMovieData(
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
        List<TmdbGenreData> genres,
        List<TmdbProviderItemData> availabilities
) {
}
