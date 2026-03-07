package com.gamesUP.service;

import com.gamesUP.dto.recommendation.RecommendationDtos.*;
import com.gamesUP.model.Game;
import com.gamesUP.model.Rating;
import com.gamesUP.repository.GameRepository;
import com.gamesUP.repository.RatingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final RatingRepository ratingRepository;
    private final GameRepository gameRepository;
    private final RestTemplate restTemplate;

    @Value("${python.api.url}")
    private String pythonApiUrl;

    public List<RecommendationResponse> getRecommendations(Long userId) {

        List<Rating> userRatings = ratingRepository.findByUserId(userId);

        log.info("Recommandations pour userId={}, {} notes trouvées", userId, userRatings.size());

        List<UserPurchaseRequest> purchases = userRatings.stream()
                .map(r -> new UserPurchaseRequest(
                        r.getGame().getId(),
                        r.getScore()   
                ))
                .collect(Collectors.toList());

        UserDataRequest requestBody = new UserDataRequest(userId, purchases);

        List<PythonRecommendation> pythonRecs = callPythonApi(requestBody);

        if (pythonRecs.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> gameIds = pythonRecs.stream()
                .map(PythonRecommendation::getGameId)
                .collect(Collectors.toList());

        Map<Long, Game> gamesById = gameRepository.findAllById(gameIds.stream().distinct().collect(Collectors.toList())).stream()
                .collect(Collectors.toMap(Game::getId, Function.identity()));

        Map<Long, Double> avgRatings = gameIds.stream()
                .distinct()  
                .collect(Collectors.toMap(
                        id -> id,
                        id -> {
                            Double avg = ratingRepository.calculateAverageRatingForGame(id);
                            return avg != null ? avg : 0.0;
                        }
                ));

        return pythonRecs.stream()
                .map(rec -> {
                    Game game = gamesById.get(rec.getGameId());
                    return new RecommendationResponse(
                            rec.getGameId(),
                            rec.getGameName(),
                            rec.getScore(),
                            avgRatings.get(rec.getGameId()),
                            game != null ? game.getPrice() : null
                    );
                })
                .collect(Collectors.toMap(
                        RecommendationResponse::getGameId,
                        r -> r,
                        (r1, r2) -> r1.getScore() >= r2.getScore() ? r1 : r2
                ))
                .values().stream()
                .sorted((r1, r2) -> Double.compare(r2.getScore(), r1.getScore()))
                .collect(Collectors.toList());
    }

    private List<PythonRecommendation> callPythonApi(UserDataRequest requestBody) {
        String url = pythonApiUrl + "/recommendations/";
        log.info("Appel API Python : {} avec userId={}", url, requestBody.getUserId());
        try {
            PythonApiResponse response = restTemplate.postForObject(
                    url,
                    requestBody,
                    PythonApiResponse.class
            );

            if (response == null || response.getRecommendations() == null) {
                return Collections.emptyList();
            }
            return response.getRecommendations();

        } catch (RestClientException e) {
            log.warn("API Python indisponible ({}). Aucune recommandation retournée. Erreur : {}",
                    url, e.getMessage());
            return Collections.emptyList();
        }
    }
}