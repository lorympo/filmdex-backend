package lorenzomariapiscolla.filmdex.repositories;

import lorenzomariapiscolla.filmdex.entities.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GenresRepository extends JpaRepository<Genre, UUID> {

    Optional<Genre> findByTmdbGenreId(Integer tmdbGenreId);

    List<Genre> findAllByOrderByNameAsc();
}
