package com.mohamed.moviemining.data;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mohamed.moviemining.config.DataProperties;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * Loads the JSON data once at startup and keeps it in plain arrays so lookups stay cheap.
 */
@Component
public class MovieDataStore {

    private static final Logger log = LoggerFactory.getLogger(MovieDataStore.class);
    private static final String CATALOG_RESOURCE = "movies-catalog.json";

    private final DataProperties properties;
    private final ObjectMapper objectMapper;

    private int[] userIds = new int[0];
    private int[][] userEntries = new int[0][];
    private Map<Integer, Integer> indexByUserId = Map.of();
    private int[][] neighbours = new int[0][];
    private int[][] similarities = new int[0][];
    private List<Movie> catalog = List.of();
    private Map<Integer, Integer> positionByMovieId = Map.of();
    private int[] movieIdByPosition = new int[0];
    private long ratingCount;
    private Path resolvedDataDir;

    public MovieDataStore(DataProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    void load() throws IOException {
        resolvedDataDir = resolveDataDir();
        loadUsers(properties.userProfilesPath(resolvedDataDir));
        loadNeighbours(properties.itemNeighborsPath(resolvedDataDir));
        loadCatalog();
        log.info("Loaded {} users, {} movies, {} ratings from {}",
                userIds.length, neighbours.length, ratingCount, resolvedDataDir.toAbsolutePath());
    }

    private Path resolveDataDir() {
        List<Path> candidates = new ArrayList<>();
        candidates.add(Path.of(properties.getDir()));
        candidates.add(Path.of("data"));
        candidates.add(Path.of("../data"));
        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate.resolve("user-profiles.json"))
                    && Files.isRegularFile(candidate.resolve("item-neighbors.json"))) {
                return candidate;
            }
        }
        throw new IllegalStateException("Could not find user-profiles.json and item-neighbors.json. Looked in "
                + candidates + ". Set moviemining.data.dir in api/src/main/resources/application.properties "
                + "to the folder that holds them.");
    }

    private void loadUsers(Path path) throws IOException {
        UserProfilesFile file = objectMapper.readValue(path.toFile(), UserProfilesFile.class);
        if (file.userIds() == null || file.profiles() == null
                || file.userIds().isEmpty() || file.userIds().size() != file.profiles().size()) {
            throw new IllegalStateException(path + " must hold two arrays of the same length: userIds and profiles.");
        }
        int size = file.userIds().size();
        userIds = new int[size];
        userEntries = new int[size][];
        Map<Integer, Integer> index = new HashMap<>(size * 2);
        long total = 0;
        for (int i = 0; i < size; i++) {
            userIds[i] = file.userIds().get(i);
            List<Integer> entries = file.profiles().get(i);
            int[] values = new int[entries.size()];
            for (int j = 0; j < values.length; j++) {
                values[j] = entries.get(j);
            }
            userEntries[i] = values;
            index.put(userIds[i], i);
            total += values.length;
        }
        indexByUserId = Map.copyOf(index);
        ratingCount = total;
    }

    private void loadNeighbours(Path path) throws IOException {
        ItemNeighborsFile file = objectMapper.readValue(path.toFile(), ItemNeighborsFile.class);
        if (file.idx() == null || file.sim1000() == null || file.idx().isEmpty()
                || file.idx().size() != file.sim1000().size()) {
            throw new IllegalStateException(path + " must hold two arrays of the same length: idx and sim1000.");
        }
        int rows = file.idx().size();
        neighbours = toMatrix(file.idx(), rows);
        similarities = toMatrix(file.sim1000(), rows);
        for (int row = 0; row < rows; row++) {
            if (neighbours[row].length != similarities[row].length) {
                throw new IllegalStateException(path + " row " + row
                        + " has " + neighbours[row].length + " neighbours but " + similarities[row].length + " scores.");
            }
        }
    }

    private static int[][] toMatrix(List<List<Integer>> source, int rows) {
        int[][] matrix = new int[rows][];
        for (int i = 0; i < rows; i++) {
            List<Integer> row = source.get(i);
            int[] values = new int[row.size()];
            for (int j = 0; j < values.length; j++) {
                values[j] = row.get(j);
            }
            matrix[i] = values;
        }
        return matrix;
    }

    private void loadCatalog() throws IOException {
        CatalogFile file = null;
        String configured = properties.getCatalog();
        if (configured != null && !configured.isBlank()) {
            Path path = Path.of(configured);
            if (Files.isRegularFile(path)) {
                file = objectMapper.readValue(path.toFile(), CatalogFile.class);
            } else {
                log.warn("moviemining.data.catalog points at {} which does not exist; using the bundled catalogue.",
                        configured);
            }
        }
        if (file == null) {
            ClassPathResource resource = new ClassPathResource(CATALOG_RESOURCE);
            if (resource.exists()) {
                try (InputStream in = resource.getInputStream()) {
                    file = objectMapper.readValue(in, CatalogFile.class);
                }
            }
        }
        int rows = neighbours.length;
        if (file == null || file.movies() == null || file.movies().size() != rows) {
            int found = file == null || file.movies() == null ? 0 : file.movies().size();
            log.warn("No usable movie catalogue ({} movies for {} similarity rows). "
                    + "Falling back to movie ids = row numbers.", found, rows);
            catalog = List.of();
            positionByMovieId = Map.of();
            movieIdByPosition = new int[rows];
            for (int i = 0; i < rows; i++) {
                movieIdByPosition[i] = i;
            }
            return;
        }
        catalog = List.copyOf(file.movies());
        Map<Integer, Integer> positions = new HashMap<>(catalog.size() * 2);
        int[] ids = new int[catalog.size()];
        for (int i = 0; i < catalog.size(); i++) {
            Movie movie = catalog.get(i);
            positions.put(movie.movieId(), i);
            ids[i] = movie.movieId();
        }
        positionByMovieId = Map.copyOf(positions);
        movieIdByPosition = ids;
    }

    public boolean hasCatalog() {
        return !catalog.isEmpty();
    }

    public int userCount() {
        return userIds.length;
    }

    public int movieCount() {
        return neighbours.length;
    }

    public long ratingCount() {
        return ratingCount;
    }

    public Path dataDir() {
        return resolvedDataDir;
    }

    /** Row of the user in the data, or -1 when the user id is unknown. */
    public int indexOfUser(int userId) {
        Integer index = indexByUserId.get(userId);
        return index == null ? -1 : index;
    }

    public int firstUserId() {
        int min = Integer.MAX_VALUE;
        for (int id : userIds) {
            min = Math.min(min, id);
        }
        return min;
    }

    public int lastUserId() {
        int max = Integer.MIN_VALUE;
        for (int id : userIds) {
            max = Math.max(max, id);
        }
        return max;
    }

    public int userIdAt(int index) {
        return userIds[index];
    }

    /** How many movies this user rated. */
    public int ratingCountOf(int index) {
        return userEntries[index].length;
    }

    /** The user's ratings as {@code position * 10 + rating} values. */
    public int[] entriesOf(int userIndex) {
        return userEntries[userIndex];
    }

    /** Catalogue row of a movie id, or -1 when the movie is unknown. */
    public int positionOfMovie(int movieId) {
        if (!hasCatalog()) {
            return movieId >= 0 && movieId < movieCount() ? movieId : -1;
        }
        Integer position = positionByMovieId.get(movieId);
        return position == null ? -1 : position;
    }

    public int movieIdAt(int position) {
        return position >= 0 && position < movieIdByPosition.length ? movieIdByPosition[position] : -1;
    }

    /** Catalogue entry for a row, or null when no catalogue is loaded. */
    public Movie movieAt(int position) {
        return position >= 0 && position < catalog.size() ? catalog.get(position) : null;
    }

    public int[] neighboursOf(int position) {
        return neighbours[position];
    }

    public int[] similaritiesOf(int position) {
        return similarities[position];
    }
}
