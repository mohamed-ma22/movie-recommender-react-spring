package com.mohamed.moviemining.web.dto;

import java.util.List;

public record SimilarMovie(
        int rank,
        int movieId,
        String title,
        Integer year,
        List<String> genres,
        double score) {
}
