package com.mohamed.moviemining.web;

import java.util.ArrayList;
import java.util.List;

import com.mohamed.moviemining.data.MovieDataStore;
import com.mohamed.moviemining.service.RecommendationService;
import com.mohamed.moviemining.web.dto.HealthResponse;
import com.mohamed.moviemining.web.dto.RecommendationsResponse;
import com.mohamed.moviemining.web.dto.SimilarResponse;
import com.mohamed.moviemining.web.dto.UserSummary;
import com.mohamed.moviemining.web.dto.UsersResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final MovieDataStore store;
    private final RecommendationService recommendations;

    public ApiController(MovieDataStore store, RecommendationService recommendations) {
        this.store = store;
        this.recommendations = recommendations;
    }

    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse("UP", store.userCount(), store.movieCount(), store.ratingCount(),
                store.hasCatalog(), store.dataDir().toAbsolutePath().toString());
    }

    @GetMapping("/users")
    public UsersResponse users(@RequestParam(defaultValue = "20") int limit) {
        int size = Math.max(1, Math.min(100, limit));
        List<UserSummary> users = new ArrayList<>();
        for (int i = 0; i < Math.min(size, store.userCount()); i++) {
            users.add(new UserSummary(store.userIdAt(i), store.ratingCountOf(i)));
        }
        return new UsersResponse(store.userCount(), users.size(), users);
    }

    @GetMapping("/users/{userId}/recommendations")
    public RecommendationsResponse userRecommendations(
            @PathVariable int userId,
            @RequestParam(defaultValue = "12") int limit) {
        return recommendations.recommend(userId, limit);
    }

    @GetMapping("/movies/{movieId}/similar")
    public SimilarResponse similarMovies(
            @PathVariable int movieId,
            @RequestParam(defaultValue = "12") int limit) {
        return recommendations.similar(movieId, limit);
    }
}
