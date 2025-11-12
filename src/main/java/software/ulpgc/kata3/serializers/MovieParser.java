package software.ulpgc.kata3.serializers;

import software.ulpgc.kata3.model.Movie;

public interface MovieParser {
    public Movie from(String line);
}
