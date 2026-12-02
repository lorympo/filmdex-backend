package lorenzomariapiscolla.filmdex.repositories;

import lorenzomariapiscolla.filmdex.entities.EditorialCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EditorialCollectionsRepository extends JpaRepository<EditorialCollection, UUID> {

    boolean existsByCreatedById(UUID userId);

    @Query("SELECT ec FROM EditorialCollection ec LEFT JOIN FETCH ec.movies WHERE ec.id = :id")
    Optional<EditorialCollection> findByIdWithMovies(@Param("id") UUID id);
}
