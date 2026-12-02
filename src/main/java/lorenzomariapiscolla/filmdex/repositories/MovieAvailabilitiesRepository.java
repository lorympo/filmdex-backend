package lorenzomariapiscolla.filmdex.repositories;

import lorenzomariapiscolla.filmdex.entities.MovieAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MovieAvailabilitiesRepository extends JpaRepository<MovieAvailability, UUID> {

    List<MovieAvailability> findAllByMovieId(UUID movieId);

    @Query("SELECT ma FROM MovieAvailability ma JOIN FETCH ma.provider WHERE ma.movie.id = :movieId ORDER BY ma.countryCode ASC, ma.availabilityType ASC")
    List<MovieAvailability> findByMovieIdWithProvider(@Param("movieId") UUID movieId);
}
