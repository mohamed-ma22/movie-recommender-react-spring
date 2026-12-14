package com.mohamed.moviemining.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.mohamed.moviemining.data.Movie;
import com.mohamed.moviemining.data.MovieDataStore;
import com.mohamed.moviemining.web.NotFoundException;
import com.mohamed.moviemining.web.dto.Recommendation;
import com.mohamed.moviemining.web.dto.RecommendationsResponse;
import com.mohamed.moviemining.web.dto.SimilarMovie;
import com.mohamed.moviemining.web.dto.SimilarResponse;
import org.springframework.stereotype.Service;

/**
 * Item-to-item recommendations.
 *
 * <p>For every movie the user rated 4 or 5, take the 50 movies that the data says behave most
 * similarly (the precomputed item-neighbour list) and add each neighbour's similarity to that
 * neighbour's score. A rating of 5 counts twice as much as a 4. Movies the user already rated are
 * skipped. The highest scoring movies are the recommendations.</p>
 */
@Service
public class RecommendationService {

    private static final int LIKED_THRESHOLD = 4;
    private static final int FALLBACK_THRESHOLD = 3;
    private static final int MAX_LIMIT = 50;

    private final MovieDataStore store;

    public RecommendationService(MovieDataStore store) {
        this.store = store;
    }

    public RecommendationsResponse recommend(int userId, int limit) {
        int userIndex = store.indexOfUser(userId);
        if (userIndex < 0) {
            throw new NotFoundException("User " + userId + " is not in the data. "
                    + "User ids in this data set run from " + store.firstUserId() + " to " + store.lastUserId() + ".");
        }
        int size = clamp(limit);
        int[] entries = store.entriesOf(userIndex);

        boolean[] rated = new boolean[store.movieCount()];
        int ratedCount = 0;
        int likedCount = 0;
        for (int entry : entries) {
            int position = entry / 10;
            if (position < 0 || position >= rated.length) {
                continue;
            }
            rated[position] = true;
            ratedCount++;
            if (entry % 10 >= LIKED_THRESHOLD) {
                likedCount++;
            }
        }
        // A user who never rated anything 4 or 5 still deserves an answer, so fall back to 3 and up.
        int threshold = likedCount > 0 ? LIKED_THRESHOLD : FALLBACK_THRESHOLD;

        double[] scores = new double[store.movieCount()];
        int[] bestSource = new int[store.movieCount()];
        double[] bestContribution = new double[store.movieCount()];
        Arrays.fill(bestSource, -1);

        for (int entry : entries) {
            int position = entry / 10;
            int rating = entry % 10;
            if (position < 0 || position >= rated.length || rating < threshold) {
                continue;
            }
            double weight = likedCount > 0 ? rating - (LIKED_THRESHOLD - 1) : 1.0;
            int[] neighbours = store.neighboursOf(position);
            int[] similarities = store.similaritiesOf(position);
            for (int i = 0; i < neighbours.length; i++) {
                int candidate = neighbours[i];
                if (candidate < 0 || candidate >= scores.length || rated[candidate]) {
                    continue;
                }
                double contribution = weight * similarities[i] / 1000.0;
                if (contribution <= 0) {
                    continue;
                }
                scores[candidate] += contribution;
                if (contribution > bestContribution[candidate]) {
                    bestContribution[candidate] = contribution;
                    bestSource[candidate] = position;
                }
            }
        }

        List<Integer> order = new ArrayList<>();
        for (int position = 0; position < scores.length; position++) {
            if (scores[position] > 0) {
                order.add(position);
            }
        }
        order.sort((left, right) -> {
            int byScore = Double.compare(scores[right], scores[left]);
            return byScore != 0 ? byScore : Integer.compare(store.movieIdAt(left), store.movieIdAt(right));
        });

        List<Recommendation> recommendations = new ArrayList<>();
        for (int i = 0; i < Math.min(size, order.size()); i++) {
            int position = order.get(i);
            Movie movie = store.movieAt(position);
            recommendations.add(new Recommendation(
                    i + 1,
                    store.movieIdAt(position),
                    movie == null ? null : movie.title(),
                    movie == null ? null : movie.year(),
                    movie == null ? List.of() : movie.genres(),
                    round(scores[position]),
                    bestSource[position] < 0 ? null : titleOf(bestSource[position])));
        }
        return new RecommendationsResponse(userId, ratedCount, likedCount, size, recommendations);
    }

    public SimilarResponse similar(int movieId, int limit) {
        int position = store.positionOfMovie(movieId);
        if (position < 0) {
            String hint = store.hasCatalog()
                    ? "Movie ids come from the MovieLens data, for example 1 (Toy Story) or 1196 (The Empire Strikes Back)."
                    : "Movie ids are rows of the similarity matrix, from 0 to " + (store.movieCount() - 1) + ".";
            throw new NotFoundException("Movie " + movieId + " is not in the catalogue. " + hint);
        }
        int size = clamp(limit);
        int[] neighbours = store.neighboursOf(position);
        int[] similarities = store.similaritiesOf(position);
        List<SimilarMovie> similar = new ArrayList<>();
        for (int i = 0; i < neighbours.length && similar.size() < size; i++) {
            int neighbour = neighbours[i];
            if (neighbour < 0 || neighbour >= store.movieCount() || neighbour == position) {
                continue;
            }
            Movie movie = store.movieAt(neighbour);
            similar.add(new SimilarMovie(
                    similar.size() + 1,
                    store.movieIdAt(neighbour),
                    movie == null ? null : movie.title(),
                    movie == null ? null : movie.year(),
                    movie == null ? List.of() : movie.genres(),
                    round(similarities[i] / 1000.0)));
        }
        Movie movie = store.movieAt(position);
        return new SimilarResponse(
                movieId,
                movie == null ? null : movie.title(),
                movie == null ? null : movie.year(),
                movie == null ? List.of() : movie.genres(),
                similar);
    }

    private String titleOf(int position) {
        Movie movie = store.movieAt(position);
        return movie == null ? "#" + store.movieIdAt(position) : movie.title();
    }

    private static int clamp(int limit) {
        return Math.max(1, Math.min(MAX_LIMIT, limit));
    }

    private static double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
