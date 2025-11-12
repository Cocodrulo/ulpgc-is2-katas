package software.ulpgc.kata3.serializers;

import software.ulpgc.kata3.model.Movie;

public class TsvMovieParser implements MovieParser {
    @Override
    public Movie from(String line) {
        return from(line.split("\t"));
    }

    private Movie from(String[] split) {
        return new Movie(split[2], toInt(split[7]));
    }

    private int toInt(String str) {
        if (isVoid(str)) return -1;
        return Integer.parseInt(str);
    }

    private static boolean isVoid(String str) {
        return str.equals("\\N");
    }
}
