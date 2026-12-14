package com.mohamed.moviemining.config;

import java.nio.file.Path;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Where the JSON data files live. Everything can be overridden in application.properties.
 */
@ConfigurationProperties(prefix = "moviemining.data")
public class DataProperties {

    /** Folder that holds user-profiles.json and item-neighbors.json. */
    private String dir = "../data";

    /** Optional explicit path to user-profiles.json. */
    private String userProfiles;

    /** Optional explicit path to item-neighbors.json. */
    private String itemNeighbors;

    /** Optional explicit path to a movie catalogue file. Empty means the bundled one. */
    private String catalog;

    public String getDir() {
        return dir;
    }

    public void setDir(String dir) {
        this.dir = dir;
    }

    public String getUserProfiles() {
        return userProfiles;
    }

    public void setUserProfiles(String userProfiles) {
        this.userProfiles = userProfiles;
    }

    public String getItemNeighbors() {
        return itemNeighbors;
    }

    public void setItemNeighbors(String itemNeighbors) {
        this.itemNeighbors = itemNeighbors;
    }

    public String getCatalog() {
        return catalog;
    }

    public void setCatalog(String catalog) {
        this.catalog = catalog;
    }

    public Path userProfilesPath(Path dataDir) {
        return isBlank(userProfiles) ? dataDir.resolve("user-profiles.json") : Path.of(userProfiles);
    }

    public Path itemNeighborsPath(Path dataDir) {
        return isBlank(itemNeighbors) ? dataDir.resolve("item-neighbors.json") : Path.of(itemNeighbors);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
