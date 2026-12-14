import java.util.ArrayList;
import java.util.List;

public class MovieService {
    private List<Movie> movies = new ArrayList<>();

    public boolean addMovie(Movie movie) {
        if (movie == null || getMovieById(movie.getMovieId()) != null) {
            return false; // null or duplicate ID
        }
        return movies.add(movie);
    }

    public boolean updateMovie(int movieId, Movie updated) {
        Movie existing = getMovieById(movieId);

        if (existing == null || updated == null) return false;
        
        existing.setTitle(updated.getTitle());
        existing.setGenre(updated.getGenre());
        existing.setDuration(updated.getDuration());
        existing.setReleaseDate(updated.getReleaseDate());
        return true;
    }

    public boolean deleteMovie(int movieId) {
        return movies.removeIf(m -> m.getMovieId() == movieId);
    }

    public Movie getMovieById(int movieId) {
        for (Movie m : movies) {
            if (m.getMovieId() == movieId)
                return m;
        }
        return null;
    }

    public List<Movie> getAllMovies() {
        return new ArrayList<>(movies);
    }

    public List<Movie> searchMovieByTitle(String title) {
        List<Movie> result = new ArrayList<>();
        for (Movie m : movies) {
            if (m.getTitle().toLowerCase().contains(title.toLowerCase())) {
                result.add(m);
            }
        }
        return result;
    }
}
