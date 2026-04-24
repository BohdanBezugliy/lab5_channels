package example.ex5_1;

import java.util.Random;
import java.util.Scanner;

public class Client {
    static void main() {
        // Використовуємо System.err для консольних повідомлень, щоб вони
        // не потрапили в анонімний канал зв'язку (System.out) із сервером.
        System.out.println("PROCESS CLIENT.");
        Random rand = new Random();

        // Відправляємо 'sync message' серверу через анонімний канал
        System.out.println("SYNC");
        System.out.flush(); // Обов'язково виштовхуємо дані з буфера (аналог sw.AutoFlush = true)

        Scanner scanner = new Scanner(System.in);
        String input = "";

        do {
            // Генеруємо випадкове число від 0 до 99
            int num = rand.nextInt(100);

            // Відправляємо число серверу
            System.out.println(num);
            System.out.flush();

            // Виводимо повідомлення користувачу в консоль
            System.out.println("[CLIENT] Sended: " + num);
            System.out.print("[CLIENT] Enter 'q' to exit or any key to continue: ");

            // Чекаємо на введення від користувача
            if (scanner.hasNextLine()) {
                input = scanner.nextLine();
            } else {
                break;
            }

        } while (!"q".equals(input));

        scanner.close();
    }
}