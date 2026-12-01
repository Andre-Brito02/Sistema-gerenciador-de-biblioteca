package application;

import java.time.LocalDate;

public class teste {
    static void main() {
        LocalDate teste = LocalDate.now();
        LocalDate teste2 = teste.plusDays(14);

        IO.println(teste);
        IO.println(teste2);
    }
}
