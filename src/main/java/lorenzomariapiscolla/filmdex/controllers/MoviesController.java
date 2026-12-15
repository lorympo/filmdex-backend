package lorenzomariapiscolla.filmdex.controllers;

import lorenzomariapiscolla.filmdex.dto.movies.ImportMovieResultDTO;
import lorenzomariapiscolla.filmdex.dto.movies.MovieDetailResponseDTO;
import lorenzomariapiscolla.filmdex.dto.movies.MovieSummaryResponseDTO;
import lorenzomariapiscolla.filmdex.dto.movies.TmdbSearchPageResponseDTO;
import lorenzomariapiscolla.filmdex.entities.AvailabilityType;
import lorenzomariapiscolla.filmdex.entities.User;
import lorenzomariapiscolla.filmdex.services.MovieService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/movies")
public class MoviesController {

    private final MovieService movieService;

    public MoviesController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public Page<MovieSummaryResponseDTO> discoverMovies(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) UUID genreId,
            @RequestParam(required = false) UUID providerId,
            @RequestParam(required = false) Boolean onlyMyProviders,
            @RequestParam(required = false) AvailabilityType availabilityType,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) Integer minMetascore,
            @RequestParam(required = false) Double minImdb,
            @RequestParam(required = false) Integer yearFrom,
            @RequestParam(required = false) Integer yearTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "criticScore") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        return movieService.discoverMovies(
                currentUser,
                keyword,
                genreId,
                providerId,
                onlyMyProviders,
                availabilityType,
                country,
                minMetascore,
                minImdb,
                yearFrom,
                yearTo,
                page,
                size,
                sortBy,
                direction
        );
    }

    @GetMapping("/{movieId}")
    public MovieDetailResponseDTO getById(@PathVariable UUID movieId) {
        return movieService.getById(movieId);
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

    @DeleteMapping("/{movieId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ADMIN')")
    public void deleteMovie(@PathVariable UUID movieId) {
        movieService.findByIdAndDelete(movieId);
    }
}