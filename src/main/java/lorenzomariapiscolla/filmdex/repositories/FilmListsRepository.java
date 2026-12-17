package lorenzomariapiscolla.filmdex.repositories;

import lorenzomariapiscolla.filmdex.entities.FilmList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FilmListsRepository extends JpaRepository<FilmList, UUID> {

    // Senza JOIN FETCH: dentro @Transactional carica l'intera collezione movies prima di rimuovere il singolo film
    @Query("SELECT fl FROM FilmList fl JOIN fl.movies m WHERE m.id = :movieId")
    List<FilmList> findAllContainingMovie(@Param("movieId") UUID movieId);

    @Query("SELECT TYPE(fl), COUNT(fl) FROM FilmList fl GROUP BY TYPE(fl)")
    List<Object[]> countByListType();
}