package com.mohamed.moviemining;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mohamed.moviemining.config.DataProperties;
import com.mohamed.moviemining.data.MovieDataStore;
import com.mohamed.moviemining.service.RecommendationService;
import com.mohamed.moviemining.web.NotFoundException;
import com.mohamed.moviemining.web.dto.Recommendation;
import com.mohamed.moviemining.web.dto.RecommendationsResponse;
import com.mohamed.moviemining.web.dto.SimilarResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Loads the real files from ../data, so the test proves the data in this repo parses and the
 * recommender answers sensibly. Skipped when the data folder is not next to the api module.
 */
class MovieDataStoreTest {

    private static MovieDataStore store;
    private static RecommendationService service;

    @BeforeAll
    static void loadData() {
        Assumptions.assumeTrue(Files.isRegularFile(Path.of("../data/user-profiles.json")),
                "data folder is not next to the api module");
        DataProperties properties = new DataProperties();
        properties.setDir("../data");
        store = new MovieDataStore(properties, new ObjectMapper());
        ReflectionTestUtils.invokeMethod(store, "load");
        service = new RecommendationService(store);
    }

    @Test
    void loadsEveryUserAndMovie() {
        assertThat(store.userCount()).isEqualTo(6040);
        assertThat(store.movieCount()).isEqualTo(3883);
        assertThat(store.ratingCount()).isEqualTo(1_000_209L);
        assertThat(store.hasCatalog()).isTrue();
    }

    @Test
    void recommendsMoviesTheUserHasNotRated() {
        RecommendationsResponse response = service.recommend(1, 12);
        assertThat(response.recommendations()).hasSize(12);
        assertThat(response.recommendations().get(0).score()).isGreaterThan(0);
        assertThat(response.recommendations()).allSatisfy(recommendation ->
                assertThat(recommendation.title()).isNotBlank());
        assertThat(response.ratedMovies()).isEqualTo(53);
    }

    @Test
    void unknownUserIsReported() {
        assertThrows(NotFoundException.class, () -> service.recommend(99_999, 5));
    }

    @Test
    void similarMoviesComeBackRanked() {
        SimilarResponse response = service.similar(1, 5);
        assertThat(response.title()).isEqualTo("Toy Story");
        assertThat(response.similar()).hasSize(5);
        assertThat(response.similar().get(0).score())
                .isGreaterThanOrEqualTo(response.similar().get(4).score());
    }

    @Test
    void recommendationsNeverRepeatRatedMovies() {
        RecommendationsResponse response = service.recommend(1, 20);
        int[] entries = store.entriesOf(store.indexOfUser(1));
        for (Recommendation recommendation : response.recommendations()) {
            int position = store.positionOfMovie(recommendation.movieId());
            for (int entry : entries) {
                assertThat(entry / 10).isNotEqualTo(position);
            }
        }
    }
}
