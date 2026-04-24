package task.additional;

import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        // Клієнт читає дані зі свого стандартного вводу (System.in),
        // куди сервер пише дані через анонімний канал.
        Scanner scanner = new Scanner(System.in);

        try {
            // Очікуємо число від сервера
            if (scanner.hasNextInt()) {
                int count = scanner.nextInt();
                scanner.nextLine(); // Очищуємо буфер
                if(scanner.hasNextInt()){
                    int intMsg = scanner.nextInt();
                    scanner.nextLine();
                    // Очікуємо рядок від сервера
                    if (scanner.hasNextLine()) {
                        String message = scanner.nextLine();

                        System.out.println("=== Клієнтський процес ===");
                        System.out.println("[Клієнт] Отримано рядок: \"" + message + "\", кількість: " + count);

                        // Виводимо рядок задану кількість разів
                        for (int i = 0; i < count; i++) {
                            System.out.println((i + 1) + ". " + message + " число: " + intMsg);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[Клієнт] Помилка: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}