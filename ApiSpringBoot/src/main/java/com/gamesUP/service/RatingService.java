package com.gamesUP.service;

import com.gamesUP.dto.request.RatingRequest;
import com.gamesUP.dto.response.GameRatingStats;
import com.gamesUP.dto.response.RatingResponse;
import com.gamesUP.model.Game;
import com.gamesUP.model.PurchaseStatus;
import com.gamesUP.model.Rating;
import com.gamesUP.model.User;
import com.gamesUP.repository.GameRepository;
import com.gamesUP.repository.PurchaseRepository;
import com.gamesUP.repository.RatingRepository;
import com.gamesUP.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;
    private final GameRepository gameRepository;
    private final PurchaseRepository purchaseRepository;

    private static final List<PurchaseStatus> VALID_PURCHASE_STATUSES = List.of(
            PurchaseStatus.PAID
    );

    @Transactional
    public RatingResponse createRating(Long userId, RatingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé avec l'ID : " + userId));

        Game game = gameRepository.findById(request.getGameId())
                .orElseThrow(() -> new IllegalArgumentException("Jeu non trouvé avec l'ID : " + request.getGameId()));

        boolean hasPurchased = purchaseRepository.existsByUserIdAndGameId(
                userId, request.getGameId(), VALID_PURCHASE_STATUSES
        );
        if (!hasPurchased) {
            throw new IllegalStateException("Vous devez avoir acheté ce jeu pour pouvoir le noter");
        }

        if (ratingRepository.existsByUserIdAndGameId(userId, request.getGameId())) {
            throw new IllegalStateException(
                    "Vous avez déjà noté ce jeu. Utilisez la modification pour changer votre note."
            );
        }

        Rating rating = Rating.builder()
                .score(request.getScore())
                .comment(request.getComment())
                .user(user)
                .game(game)
                .build();

        return RatingResponse.fromEntity(ratingRepository.save(rating));
    }

    @Transactional
    public RatingResponse updateRating(Long userId, Long ratingId, RatingRequest request) {
        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new IllegalArgumentException("Note non trouvée avec l'ID : " + ratingId));

        if (!rating.getUser().getId().equals(userId)) {
            throw new IllegalStateException("Vous ne pouvez modifier que vos propres notes");
        }

        if (!rating.getGame().getId().equals(request.getGameId())) {
            throw new IllegalArgumentException("Vous ne pouvez pas changer le jeu d'une note existante");
        }

        rating.setScore(request.getScore());
        rating.setComment(request.getComment());

        return RatingResponse.fromEntity(ratingRepository.save(rating));
    }

    @Transactional
    public void deleteRating(Long userId, Long ratingId) {
        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new IllegalArgumentException("Note non trouvée avec l'ID : " + ratingId));

        if (!rating.getUser().getId().equals(userId)) {
            throw new IllegalStateException("Vous ne pouvez supprimer que vos propres notes");
        }

        ratingRepository.deleteById(ratingId);
    }

    @Transactional(readOnly = true)
    public List<RatingResponse> getUserRatings(Long userId) {
        return ratingRepository.findByUserId(userId).stream()
                .map(RatingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RatingResponse getUserRatingForGame(Long userId, Long gameId) {
        return ratingRepository.findByUserIdAndGameId(userId, gameId)
                .map(RatingResponse::fromEntity)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<RatingResponse> getGameRatings(Long gameId) {
        return ratingRepository.findByGameId(gameId).stream()
                .map(RatingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public GameRatingStats getGameRatingStats(Long gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Jeu non trouvé avec l'ID : " + gameId));

        Double averageRating = ratingRepository.calculateAverageRatingForGame(gameId);
        Long totalRatings = ratingRepository.countRatingsByGameId(gameId);

        return GameRatingStats.builder()
                .gameId(gameId)
                .gameName(game.getName())
                .averageRating(averageRating != null ? averageRating : 0.0)
                .totalRatings(totalRatings)
                .build();
    }

    @Transactional(readOnly = true)
    public boolean canUserRateGame(Long userId, Long gameId) {
        boolean hasPurchased = purchaseRepository.existsByUserIdAndGameId(
                userId, gameId, VALID_PURCHASE_STATUSES
        );
        boolean hasAlreadyRated = ratingRepository.existsByUserIdAndGameId(userId, gameId);
        return hasPurchased && !hasAlreadyRated;
    }
}