package lorenzomariapiscolla.filmdex.repositories;

import lorenzomariapiscolla.filmdex.entities.UserList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserListsRepository extends JpaRepository<UserList, UUID> {

    @Query("SELECT ul FROM UserList ul LEFT JOIN FETCH ul.movies WHERE ul.createdBy.id = :userId ORDER BY ul.createdAt ASC")
    List<UserList> findAllByCreatedByIdWithMovies(@Param("userId") UUID userId);

    @Query("SELECT ul FROM UserList ul LEFT JOIN FETCH ul.movies WHERE ul.id = :id")
    Optional<UserList> findByIdWithMovies(@Param("id") UUID id);
}
