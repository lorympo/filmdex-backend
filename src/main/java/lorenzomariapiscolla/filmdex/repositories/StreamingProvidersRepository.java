package lorenzomariapiscolla.filmdex.repositories;

import lorenzomariapiscolla.filmdex.entities.StreamingProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StreamingProvidersRepository extends JpaRepository<StreamingProvider, UUID> {

    Optional<StreamingProvider> findByTmdbProviderId(Integer tmdbProviderId);

    List<StreamingProvider> findAllByOrderByNameAsc();
}
