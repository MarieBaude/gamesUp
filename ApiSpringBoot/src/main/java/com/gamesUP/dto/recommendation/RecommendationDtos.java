package com.gamesUP.dto.recommendation;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class RecommendationDtos {
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserPurchaseRequest {
        @JsonProperty("game_id")
        private Long gameId;

        // Note sur 10
        private Double rating;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserDataRequest {
        @JsonProperty("user_id")
        private Long userId;

        private List<UserPurchaseRequest> purchases;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PythonApiResponse {
        @JsonProperty("user_id")
        private Long userId;

        private List<PythonRecommendation> recommendations;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PythonRecommendation {
        @JsonProperty("game_id")
        private Long gameId;

        @JsonProperty("game_name")
        private String gameName;

        private Double score;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecommendationResponse {
        private Long gameId;
        private String gameName;
        private Double score;      
        private Double averageRating; 
        private Double price;  
    }
}