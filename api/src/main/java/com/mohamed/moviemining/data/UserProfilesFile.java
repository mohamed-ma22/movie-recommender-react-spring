package com.mohamed.moviemining.data;

import java.util.List;

/**
 * Shape of data/user-profiles.json.
 *
 * <p>Each entry in a profile is {@code position * 10 + rating}: {@code position} is the row of the
 * movie in the catalogue, {@code rating} is the 1-5 star rating that user gave it. This is the same
 * encoding the original app used, so the file stays exactly as it is in the repo.</p>
 */
public record UserProfilesFile(List<Integer> userIds, List<List<Integer>> profiles) {
}
