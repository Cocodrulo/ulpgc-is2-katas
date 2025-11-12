package software.ulpgc.kata2;

import software.ulpgc.kata2.io.RemoteMovieLoader;
import software.ulpgc.kata2.model.Movie;

import java.util.List;

public class Main {
    static void main(String[] args) {
        RemoteMovieLoader loader = new RemoteMovieLoader();
        List<Movie> movies = loader.loadAll();

        IO.println(movies.size());

        for (Movie movie : movies) {
            IO.println(movie);
        }

    }
}
