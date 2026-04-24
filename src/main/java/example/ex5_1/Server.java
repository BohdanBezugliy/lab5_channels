package example.ex5_1;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Server {
    static void main() {
        System.out.println("\tPROCESS SERVER.");

        try {
            // Вказуємо клас клієнта для запуску
            ProcessBuilder pb = new ProcessBuilder("java", "-cp",
                    System.getProperty("java.class.path"), "example.ex5_1.Client");

            // Важливо: перенаправляємо помилки та ввід клієнта у поточну консоль,
            // щоб користувач міг бачити повідомлення клієнта та вводити текст (клавішу 'q')
            pb.redirectError(ProcessBuilder.Redirect.INHERIT);
            pb.redirectInput(ProcessBuilder.Redirect.INHERIT);

            // Запускаємо процес (це автоматично створює анонімний канал між ними)
            Process client = pb.start();

            // Читаємо дані з анонімного каналу (з System.out клієнта)
            BufferedReader sr = new BufferedReader(new InputStreamReader(client.getInputStream()));
            String temp;

            // Очікуємо на повідомлення синхронізації від клієнта
            do {
                System.out.println("\t[SERVER] Wait for sync...");
                temp = sr.readLine();
                if (temp == null) break;
            } while (!temp.contains("SYNC"));

            System.out.println("\t[SERVER] Client has connected");

            // Читаємо надіслані числа, поки клієнт не завершить роботу
            while ((temp = sr.readLine()) != null) {
                if (temp.trim().isEmpty()) {
                    System.out.println("\t[SERVER] No response from client");
                } else {
                    System.out.println("\t[SERVER] Received: " + temp);
                }
            }

            // Очікуємо повного завершення дочірнього процесу
            client.waitFor();
            System.out.println("\t[SERVER] Client quit. Server terminating.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}