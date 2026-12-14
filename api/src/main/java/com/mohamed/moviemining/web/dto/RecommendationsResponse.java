package com.mohamed.moviemining.web.dto;

import java.util.List;

public record RecommendationsResponse(
        int userId,
        int ratedMovies,
        int likedMovies,
        int limit,
        List<Recommendation> recommendations) {
}
