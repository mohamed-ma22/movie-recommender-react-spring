package com.mohamed.moviemining.web.dto;

import java.util.List;

public record SimilarResponse(
        int movieId,
        String title,
        Integer year,
        List<String> genres,
        List<SimilarMovie> similar) {
}
