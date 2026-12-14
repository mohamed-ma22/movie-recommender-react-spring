package com.mohamed.moviemining.data;

import java.util.List;

/**
 * One movie from the catalogue. The catalogue is optional: without it the API still works and
 * falls back to using the row number of the similarity matrix as the movie id.
 */
public record Movie(
        int movieId,
        String title,
        int year,
        List<String> genres,
        double avgRating,
        int numRatings) {
}
