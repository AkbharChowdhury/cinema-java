import enums.MovieTable;

import java.text.MessageFormat;

public record DeleteMovieParams(
        MovieTable table,
        int movieId,
        MovieDatabase db
) {
    @Override
    public String toString() {
        return MessageFormat.format("[table={0}, movieId={1}]", table(), movieId());
    }
}