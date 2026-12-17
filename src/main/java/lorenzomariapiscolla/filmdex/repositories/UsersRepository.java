package lorenzomariapiscolla.filmdex.repositories;

import lorenzomariapiscolla.filmdex.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsersRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.subscribedProviders WHERE u.id = :id")
    Optional<User> findByIdWithProviders(@Param("id") UUID id);

    @Query("SELECT u.role, COUNT(u) FROM User u GROUP BY u.role")
    List<Object[]> countUsersByRole();

    @Query("SELECT p.name, COUNT(u) FROM User u JOIN u.subscribedProviders p GROUP BY p.id, p.name ORDER BY COUNT(u) DESC")
    List<Object[]> countSubscribersByProvider();
}