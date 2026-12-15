package lorenzomariapiscolla.filmdex.repositories;

import lorenzomariapiscolla.filmdex.entities.AvailabilityType;
import lorenzomariapiscolla.filmdex.entities.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface MoviesRepository extends JpaRepository<Movie, UUID> {

    Optional<Movie> findByTmdbId(Long tmdbId);

    boolean existsByTmdbId(Long tmdbId);

    @Query("SELECT m FROM Movie m LEFT JOIN FETCH m.genres WHERE m.id = :id")
    Optional<Movie> findByIdWithGenres(@Param("id") UUID id);

    // Flag booleani + valori safe per PostgreSQL, EXISTS evita duplicati nella paginazione
    @Query("""
            SELECT m FROM Movie m
            WHERE (:keywordPattern = '' OR LOWER(m.title) LIKE :keywordPattern)
              AND (:filterGenre = false OR EXISTS (SELECT 1 FROM Movie m2 JOIN m2.genres g WHERE m2 = m AND g.id = :safeGenreId))
              AND (:filterMinMetascore = false OR m.metascore >= :safeMinMetascore)
              AND (:filterMinImdb = false OR m.imdbRating >= :safeMinImdb)
              AND (:filterDateFrom = false OR m.releaseDate >= :safeDateFrom)
              AND (:filterDateTo = false OR m.releaseDate <= :safeDateTo)
              AND (:filterAvailability = false OR EXISTS (
                    SELECT 1 FROM MovieAvailability ma
                    WHERE ma.movie = m
                      AND ma.countryCode = :safeCountry
                      AND (:filterProvider = false OR ma.provider.id IN :safeProviderIds)
                      AND (:filterType = false OR ma.availabilityType = :safeAvailabilityType)
                  ))
            """)
    Page<Movie> discoverMovies(
            @Param("keywordPattern") String keywordPattern,
            @Param("filterGenre") boolean filterGenre,
            @Param("safeGenreId") UUID safeGenreId,
            @Param("filterMinMetascore") boolean filterMinMetascore,
            @Param("safeMinMetascore") int safeMinMetascore,
            @Param("filterMinImdb") boolean filterMinImdb,
            @Param("safeMinImdb") double safeMinImdb,
            @Param("filterDateFrom") boolean filterDateFrom,
            @Param("safeDateFrom") LocalDate safeDateFrom,
            @Param("filterDateTo") boolean filterDateTo,
            @Param("safeDateTo") LocalDate safeDateTo,
            @Param("filterAvailability") boolean filterAvailability,
            @Param("safeCountry") String safeCountry,
            @Param("filterProvider") boolean filterProvider,
            @Param("safeProviderIds") Set<UUID> safeProviderIds,
            @Param("filterType") boolean filterType,
            @Param("safeAvailabilityType") AvailabilityType safeAvailabilityType,
            Pageable pageable
    );
}
