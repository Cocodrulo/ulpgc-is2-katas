package software.ulpgc.kata3.application;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.zip.GZIPInputStream;

import software.ulpgc.kata3.io.MovieLoader;
import software.ulpgc.kata3.model.Movie;

public class RemoteMovieLoader implements MovieLoader {
    private static final String REMOTE_URL = "https://datasets.imdbws.com/title.basics.tsv.gz";
    private static final int BUFFER_SIZE = 65536;
    private final Function<String, Movie> deseralizer;

    public RemoteMovieLoader(Function<String, Movie> deserializer) {
        this.deseralizer = deserializer;
    }

    @Override
    public List<Movie> loadAll() {
        try {
            return loadAllFrom(URI.create(REMOTE_URL).toURL());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Movie> loadAllFrom(URL url) throws IOException {
        return loadAllFrom(url.openConnection());
    }

    private List<Movie> loadAllFrom(URLConnection connection) throws IOException {
        try (GZIPInputStream is = new GZIPInputStream(new BufferedInputStream(connection.getInputStream(), BUFFER_SIZE))) {
            return loadAllFrom(is);
        }
    }

    private List<Movie> loadAllFrom(InputStream inputStream) throws IOException {
        return loadFrom(new BufferedReader(new InputStreamReader(inputStream)));
    }

    private List<Movie> loadFrom(BufferedReader reader) throws IOException {
        List<Movie> list = new ArrayList<>();
        reader.readLine();
        while (true) {
            String line = reader.readLine();
            if (line == null) break;
            list.add(deseralizer.apply(line));
        }
        return list;
    }
}
