package com.gamesUP.repository;

import com.gamesUP.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    Optional<Rating> findByUserIdAndGameId(Long userId, Long gameId);

    boolean existsByUserIdAndGameId(Long userId, Long gameId);

    List<Rating> findByUserId(Long userId);

    List<Rating> findByGameId(Long gameId);

    @Query("SELECT AVG(r.score) FROM Rating r WHERE r.game.id = :gameId")
    Double calculateAverageRatingForGame(@Param("gameId") Long gameId);

    @Query("SELECT COUNT(r) FROM Rating r WHERE r.game.id = :gameId")
    Long countRatingsByGameId(@Param("gameId") Long gameId);

    @Query("SELECT r FROM Rating r WHERE r.user.id = :userId ORDER BY r.createdAt DESC")
    List<Rating> findRecentRatingsByUser(@Param("userId") Long userId);

    @Query("SELECT r.game.id, AVG(r.score) as avgScore FROM Rating r " +
           "GROUP BY r.game.id " +
           "HAVING COUNT(r) >= :minRatings " +
           "ORDER BY avgScore DESC")
    List<Object[]> findTopRatedGames(@Param("minRatings") Long minRatings);
}