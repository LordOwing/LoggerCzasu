import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Main {
    private static LocalDateTime startSesji = null;
    private static final String PLIK_SESJE = "sesje.txt";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean dziala = true;

        while (dziala) {
            System.out.println("1. Rozpocznij nową sesję");
            System.out.println("2. Zakończ sesję");
            System.out.println("3. Pokaż historię sesji");
            System.out.println("4. Wyjdź");
            System.out.print("Wybierz opcję: ");

            try {
                int wybor = Integer.parseInt(scanner.nextLine());

                switch (wybor) {
                    case 1:
                        rozpocznijSesje();
                        break;
                    case 2:
                        zakonczSesje();
                        break;
                    case 3:
                        pokazHistorie();
                        break;
                    case 4:
                        dziala = false;
                        break;
                    default:
                        System.out.println("Nieprawidłowy wybór!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Wprowadź liczbę!");
            } finally {
                System.out.println("Operacja zakończona.");
            }
        }
        scanner.close();
    }

    private static void rozpocznijSesje() {
        if (startSesji != null) {
            throw new IllegalStateException("Sesja już trwa!");
        }
        startSesji = LocalDateTime.now();
        System.out.println("Sesja rozpoczęta: " + startSesji.format(FORMATTER));
    }

    private static void zakonczSesje() {
        if (startSesji == null) {
            throw new IllegalStateException("Nie rozpoczęto sesji!");
        }

        LocalDateTime endSesji = LocalDateTime.now();
        long czasTrwania = Duration.between(startSesji, endSesji).toMinutes();

        try (FileWriter writer = new FileWriter(PLIK_SESJE, true)) {
            String wpis = "[" + startSesji.format(FORMATTER) + "] Sesja trwała: " + czasTrwania + " minut\n";
            writer.write(wpis);
            System.out.println("Sesja zakończona. Czas: " + czasTrwania + " minut");
        } catch (IOException e) {
            System.out.println("Błąd zapisu do pliku: " + e.getMessage());
        }

        startSesji = null;
    }

    private static void pokazHistorie() {
        File plik = new File(PLIK_SESJE);

        if (!plik.exists()) {
            try {
                plik.createNewFile();
                System.out.println("Brak zapisanych sesji.");
                return;
            } catch (IOException e) {
                System.out.println("Błąd tworzenia pliku: " + e.getMessage());
                return;
            }
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(PLIK_SESJE))) {
            String linia;
            boolean czyPuste = true;

            while ((linia = reader.readLine()) != null) {
                System.out.println(linia);
                czyPuste = false;
            }

            if (czyPuste) {
                System.out.println("Brak zapisanych sesji.");
            }
        } catch (IOException e) {
            System.out.println("Błąd odczytu pliku: " + e.getMessage());
        }
    }
}