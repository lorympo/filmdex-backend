package lorenzomariapiscolla.filmdex.services;

import lorenzomariapiscolla.filmdex.dto.movies.GenreResponseDTO;
import lorenzomariapiscolla.filmdex.entities.Genre;
import lorenzomariapiscolla.filmdex.repositories.GenresRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GenreService {

    private final GenresRepository genresRepository;

    public GenreService(GenresRepository genresRepository) {
        this.genresRepository = genresRepository;
    }

    public Genre findOrCreate(Integer tmdbGenreId, String name) {
        return genresRepository.findByTmdbGenreId(tmdbGenreId)
                .orElseGet(() -> genresRepository.save(new Genre(tmdbGenreId, name)));
    }

    public List<GenreResponseDTO> findAll() {
        return genresRepository.findAllByOrderByNameAsc().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public GenreResponseDTO toResponseDTO(Genre genre) {
        return new GenreResponseDTO(
                genre.getId(),
                genre.getTmdbGenreId(),
                genre.getName()
        );
    }
}
