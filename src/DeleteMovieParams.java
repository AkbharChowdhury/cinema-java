import enums.MovieTable;

public record DeleteMovieParams (
        MovieTable table,
        int movieId,
        MovieDatabase db
) {}