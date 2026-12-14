package com.mohamed.moviemining.data;

import java.util.List;

/** Shape of the bundled movies-catalog.json. */
public record CatalogFile(String note, Integer count, List<Movie> movies) {
}
