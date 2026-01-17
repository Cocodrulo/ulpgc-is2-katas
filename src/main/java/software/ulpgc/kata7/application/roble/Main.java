package software.ulpgc.kata7.application.roble;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;
import software.ulpgc.kata7.application.DatabaseRecorder;
import software.ulpgc.kata7.application.DatabaseStore;
import software.ulpgc.kata7.application.MovieDeserializer;
import software.ulpgc.kata7.application.RemoteStore;
import software.ulpgc.kata7.model.Movie;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class Main {
    static void main() {
        Javalin app = Javalin.create();
        app.get("/movie", Main::movie);
        app.get("/movies", Main::movies);
        app.start(8080);
    }

    private static void movie(@NotNull Context context) throws SQLException {
        List<Movie> movies = getFilteredMovies(context);
        if (movies == null) {
            context.result("Bad Request");
            return;
        }

        context.json(movies.stream().limit(1).toList());
    }

    private static void movies(@NotNull Context context) throws SQLException {
        List<Movie> movies = getFilteredMovies(context);
        if (movies == null) {
            context.result("Bad Request");
            return;
        }

        context.json(movies);
    }

    private static List<Movie> getFilteredMovies(@NotNull Context context) throws SQLException {
        String title = getTitle(context);
        Integer year = getYear(context);

        if (isInvalidRequest(title, year)) {
            context.status(400);
            return null;
        }

        try (Connection con = openConnection()) {
            setupDatabase(con);
            Stream<Movie> movies = getMovies(con);

            return filterMovies(movies, title, year).toList();
        }
    }

    private static String getTitle(Context context) {
        return context.queryParam("title");
    }

    private static Integer getYear(Context context) {
        return toInt(context.queryParam("year"));
    }

    private static boolean isInvalidRequest(String title, Integer year) {
        return title == null && year == null;
    }

    private static Connection openConnection() throws SQLException {
        Connection con = DriverManager.getConnection("jdbc:sqlite:"+getPath());
        con.setAutoCommit(false);
        return con;
    }

    private static Path getPath(){
        String appData = System.getenv("LOCALAPPDATA");
        Path dir = Paths.get(appData, "Kata7");
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return dir.resolve("movies.db");
    }

    private static Stream<Movie> getMovies(Connection con) {
        return new DatabaseStore(con).movies();
    }

    private static Stream<Movie> filterMovies(Stream<Movie> movies, String title, Integer year) {
        return movies.filter(m ->
                (title == null || m.title().equals(title)) &&
                        (year == null || m.year() == year)
        );
    }

    private static void setupDatabase(Connection con) throws SQLException {
        if (new File("movies.db").length() > 0) return;
        Stream<Movie> movies = new RemoteStore(MovieDeserializer::fromTsv).movies();
        new DatabaseRecorder(con).record(movies);
    }

    private static Integer toInt(String year) {
        try {
            return Integer.parseInt(year);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
