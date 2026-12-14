package com.mohamed.moviemining.data;

import java.util.List;

/**
 * Shape of data/item-neighbors.json.
 *
 * <p>{@code idx.get(row)} holds the 50 nearest movies (as catalogue rows) for the movie at that row,
 * ranked from most to least similar. {@code sim1000.get(row)} holds the matching similarity scores,
 * multiplied by 1000 and rounded to integers.</p>
 */
public record ItemNeighborsFile(List<List<Integer>> idx, List<List<Integer>> sim1000) {
}
