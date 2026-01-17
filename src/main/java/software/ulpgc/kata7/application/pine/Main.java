package software.ulpgc.kata7.application.pine;

import software.ulpgc.kata7.application.Desktop;
import software.ulpgc.kata7.application.MovieDeserializer;
import software.ulpgc.kata7.application.RemoteStore;

public class Main {
    public static void main(String[] args) {
        Desktop
                .create(new RemoteStore(MovieDeserializer::fromTsv))
                .display()
                .setVisible(true);
    }
}
