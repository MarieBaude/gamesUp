package com.gamesUP.repository;

import com.gamesUP.model.Purchase;
import com.gamesUP.model.PurchaseStatus;
import com.gamesUP.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    List<Purchase> findByUserOrderByPurchaseDateDesc(User user);

    List<Purchase> findAllByOrderByPurchaseDateDesc();

    @Query("SELECT CASE WHEN COUNT(pl) > 0 THEN true ELSE false END " +
           "FROM PurchaseLine pl " +
           "WHERE pl.purchase.user.id = :userId " +
           "AND pl.game.id = :gameId " +
           "AND pl.purchase.status IN :validStatuses")
    boolean existsByUserIdAndGameId(
            @Param("userId") Long userId,
            @Param("gameId") Long gameId,
            @Param("validStatuses") List<PurchaseStatus> validStatuses
    );
}