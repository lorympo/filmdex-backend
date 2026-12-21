package lorenzomariapiscolla.filmdex.repositories;

import lorenzomariapiscolla.filmdex.entities.WatchProgress;
import lorenzomariapiscolla.filmdex.entities.WatchStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WatchProgressRepository extends JpaRepository<WatchProgress, UUID> {

    Optional<WatchProgress> findByUserIdAndMovieId(UUID userId, UUID movieId);

    List<WatchProgress> findAllByUserId(UUID userId);

    List<WatchProgress> findAllByMovieId(UUID movieId);

    Page<WatchProgress> findByUserId(UUID userId, Pageable pageable);

    Page<WatchProgress> findByUserIdAndStatus(UUID userId, WatchStatus status, Pageable pageable);

    @Query("SELECT wp FROM WatchProgress wp JOIN FETCH wp.movie WHERE wp.user.id = :userId ORDER BY wp.updatedAt DESC")
    List<WatchProgress> findAllByUserIdWithMovieOrderByUpdatedAtDesc(@Param("userId") UUID userId);

    long countByUserIdAndStatus(UUID userId, WatchStatus status);

    @Query("SELECT SUM(m.runtimeMinutes) FROM WatchProgress wp JOIN wp.movie m WHERE wp.user.id = :userId AND wp.status = :status")
    Long sumWatchedMinutesByUser(@Param("userId") UUID userId, @Param("status") WatchStatus status);

    @Query("SELECT g.name, SUM(m.runtimeMinutes), COUNT(m) FROM WatchProgress wp JOIN wp.movie m JOIN m.genres g " +
            "WHERE wp.user.id = :userId AND wp.status = :status AND m.runtimeMinutes > 0 " +
            "GROUP BY g.id, g.name ORDER BY SUM(m.runtimeMinutes) DESC")
    List<Object[]> sumMinutesByGenreForUser(@Param("userId") UUID userId, @Param("status") WatchStatus status);

    @Query("SELECT wp.movie.id, wp.movie.title, COUNT(wp) FROM WatchProgress wp " +
            "GROUP BY wp.movie.id, wp.movie.title ORDER BY COUNT(wp) DESC")
    List<Object[]> findMostTrackedMovies();
}