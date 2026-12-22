package enums;

import lombok.Getter;

public enum MovieTable {
    MOVIES("movies", "movie_id"),
    MOVIE_GENRES("movie_genres", "movie_id");

    private final String tableName;
    @Getter
    private final String primaryKey;

    MovieTable(String tableName, String primaryKey) {
        this.tableName = tableName;
        this.primaryKey = primaryKey;
    }

    public String getName() {
        return tableName;
    }


}