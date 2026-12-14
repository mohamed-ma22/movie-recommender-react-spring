package com.mohamed.moviemining.web;

/** Thrown when a user or movie id is not in the data; rendered as HTTP 404 with a readable message. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
