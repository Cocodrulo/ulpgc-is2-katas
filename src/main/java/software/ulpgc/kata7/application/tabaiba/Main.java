package software.ulpgc.kata7.application.tabaiba;

import software.ulpgc.kata7.application.*;
import software.ulpgc.kata7.model.Movie;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.stream.Stream;

public class Main {
    static void main() throws SQLException{
        try (Connection con = DriverManager.getConnection("jdbc:sqlite:"+getPath())) {
            con.setAutoCommit(false);
            importIfNeeded(con);
            Desktop
                    .create(new DatabaseStore(con))
                    .display()
                    .setVisible(true);
        }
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

    private static void importIfNeeded(Connection con) throws SQLException {
        if (new File("movies.db").length() > 0) return;
        Stream<Movie> movies = new RemoteStore(MovieDeserializer::fromTsv).movies();
        new DatabaseRecorder(con).record(movies);
    }
}
