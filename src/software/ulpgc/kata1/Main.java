package software.ulpgc.kata1;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        Person person = new Person("Luis", LocalDate.of(2005, 4, 29));
        System.out.println(person);
    }
}
