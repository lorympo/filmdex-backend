package lorenzomariapiscolla.filmdex.repositories;

import lorenzomariapiscolla.filmdex.entities.WatchProgress;
import lorenzomariapiscolla.filmdex.entities.WatchStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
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

    long countByUserIdAndStatus(UUID userId, WatchStatus status);
}
