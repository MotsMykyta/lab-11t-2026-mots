import exceptions.IllegalInputTimeSpanException;
import exceptions.IllegalScaleFactorException;
import exceptions.NegativeTimeSpanException;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        TimeSpan span = new TimeSpan(2, 30);
        System.out.println("Початковий інтервал: " + span);

        try {
            new TimeSpan(1, 75);
        } catch (IllegalInputTimeSpanException e) {
            System.err.println("Помилка вводу: " + e.getMessage());
        }

        try {
            span.subtract(3, 0);
        } catch (NegativeTimeSpanException e) {
            System.err.println("Від'ємний інтервал: " + e.getMessage());
        }

        try {
            span.scale(0);
        } catch (IllegalScaleFactorException e) {
            System.err.println("Помилка множника: " + e.getMessage());
        }

        ClientInterface clientInterface = new ClientInterface();
        clientInterface.start();
    }
}