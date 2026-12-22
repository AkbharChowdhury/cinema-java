
public final class MovieSchema {
    private MovieSchema() {
    }


    public static boolean deleteMovie(DeleteMovieParams p) {
        var table = p.table();
        return p.db().deleteRecord(table.getName(), table.getPrimaryKey(), p.movieId());
    }

}
