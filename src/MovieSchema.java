
public final class MovieSchema {
    private MovieSchema() {
    }


    public static boolean deleteMovie(DeleteMovieParams p) {
        System.out.println(p);
        var table = p.table();
        return p.db().deleteRecord(table.getName(), table.getPrimaryKey(), p.movieId());
    }

}
