package lorenzomariapiscolla.filmdex.controllers;

import lorenzomariapiscolla.filmdex.dto.movies.ImportMovieResultDTO;
import lorenzomariapiscolla.filmdex.dto.movies.MovieDetailResponseDTO;
import lorenzomariapiscolla.filmdex.dto.movies.TmdbSearchPageResponseDTO;
import lorenzomariapiscolla.filmdex.services.MovieService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/movies")
public class MoviesController {

    private final MovieService movieService;

    public MoviesController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping("/search/tmdb")
    public TmdbSearchPageResponseDTO searchOnTmdb(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "1") int page
    ) {
        return movieService.searchOnTmdb(query, page);
    }

    @PostMapping("/import/{tmdbId}")
    public ResponseEntity<MovieDetailResponseDTO> importMovie(@PathVariable Long tmdbId) {
        ImportMovieResultDTO result = movieService.importMovieEndpoint(tmdbId);
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.movie());
    }

    @PostMapping("/{movieId}/sync")
    @PreAuthorize("hasAnyAuthority('CURATOR', 'ADMIN')")
    public MovieDetailResponseDTO syncMovie(@PathVariable UUID movieId) {
        return movieService.syncMovie(movieId);
    }
}
