package com.mohamed.moviemining.web.dto;

public record ApiError(int status, String error, String message) {
}
