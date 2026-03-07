package com.gamesUP.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameRatingStats {

    private Long gameId;
    private String gameName;
    private Double averageRating;
    private Long totalRatings;
}