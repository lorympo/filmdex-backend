package lorenzomariapiscolla.filmdex.repositories;

import lorenzomariapiscolla.filmdex.entities.EditorialCollection;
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
public interface EditorialCollectionsRepository extends JpaRepository<EditorialCollection, UUID> {

    boolean existsByCreatedById(UUID userId);

    @Query("SELECT ec FROM EditorialCollection ec LEFT JOIN FETCH ec.movies WHERE ec.id = :id")
    Optional<EditorialCollection> findByIdWithMovies(@Param("id") UUID id);

    @Query("SELECT ec FROM EditorialCollection ec " +
            "WHERE (:filterTheme = false OR LOWER(ec.themeCategory) = :safeTheme) " +
            "AND (:filterFeatured = false OR ec.featured = :safeFeatured)")
    Page<EditorialCollection> findFilteredCollections(
            @Param("filterTheme") boolean filterTheme,
            @Param("safeTheme") String safeTheme,
            @Param("filterFeatured") boolean filterFeatured,
            @Param("safeFeatured") boolean safeFeatured,
            Pageable pageable
    );

    @Query("SELECT COUNT(m), AVG(m.runtimeMinutes), AVG(m.imdbRating), AVG(m.metascore) " +
            "FROM EditorialCollection ec LEFT JOIN ec.movies m WHERE ec.id = :collectionId")
    List<Object[]> getCollectionAggregatedStats(@Param("collectionId") UUID collectionId);
}