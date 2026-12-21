package lorenzomariapiscolla.filmdex.controllers;

import lorenzomariapiscolla.filmdex.dto.movies.MovieAvailabilityResponseDTO;
import lorenzomariapiscolla.filmdex.entities.Genre;
import lorenzomariapiscolla.filmdex.entities.Movie;
import lorenzomariapiscolla.filmdex.services.MovieService;
import org.springframework.data.domain.Page;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.UUID;

@Controller
public class MoviesGraphQLController {

    private final MovieService movieService;

    public MoviesGraphQLController(MovieService movieService) {
        this.movieService = movieService;
    }

    @QueryMapping
    public Movie movieById(@Argument UUID id) {
        return movieService.findById(id);
    }

    @QueryMapping
    public Page<Movie> movies(@Argument Integer page, @Argument Integer size, @Argument String sortBy) {
        return movieService.findAllEntities(
                page == null ? 0 : page,
                size == null ? 10 : size,
                sortBy == null ? "criticScore" : sortBy
        );
    }

    @SchemaMapping(typeName = "Movie", field = "genres")
    public List<Genre> genres(Movie movie) {
        return movieService.getGenresByMovieId(movie.getId());
    }

    @SchemaMapping(typeName = "Movie", field = "availabilities")
    public List<MovieAvailabilityResponseDTO> availabilities(Movie movie) {
        return movieService.getAvailabilitiesByMovieId(movie.getId());
    }
}
