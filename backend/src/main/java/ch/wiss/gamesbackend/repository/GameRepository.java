package ch.wiss.gamesbackend.repository;

import ch.wiss.gamesbackend.model.AppUser;
import ch.wiss.gamesbackend.model.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// Datenzugriff 
// Wurde mit hilfe von claude erstellt / N+1 problem lösung
public interface GameRepository extends JpaRepository<Game, Long> {

    @Query("SELECT DISTINCT g FROM Game g LEFT JOIN FETCH g.reviews")
    List<Game> findAllWithReviews();

    @Query("SELECT DISTINCT g FROM Game g LEFT JOIN FETCH g.reviews WHERE g.owner = :owner ORDER BY g.id")
    List<Game> findAllWithReviewsByOwner(@Param("owner") AppUser owner);

    Optional<Game> findByIdAndOwner(Long id, AppUser owner);

    List<Game> findByOwner(AppUser owner);

    List<Game> findByOwnerIsNull();
}
