package software.ulpgc.kata7.application;

import software.ulpgc.kata7.model.Movie;

public class MovieDeserializer {
    public static Movie fromTsv(String line) {
        return from(line.split("\t"));
    }

    private static Movie from(String[] split) {
        return new Movie(split[2], toInt(split[7]), toInt(split[5]));
    }

    private static int toInt(String str) {
        if (isVoid(str)) return -1;
        return Integer.parseInt(str);
    }

    private static boolean isVoid(String str) {
        return str.equals("\\N");
    }
}
