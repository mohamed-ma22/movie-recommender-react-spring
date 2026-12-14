package com.mohamed.moviemining.web.dto;

public record HealthResponse(
        String status,
        int users,
        int movies,
        long ratings,
        boolean catalogLoaded,
        String dataDir) {
}
