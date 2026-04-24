package task.additional;

import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Server {
    static void main() {
        System.out.println("=== Серверний процес ===");
        Scanner scanner = new Scanner(System.in);

        // 1. Отримуємо дані від користувача
        System.out.print("Введіть число (кількість повторень): ");
        int count = scanner.nextInt();
        scanner.nextLine(); // Очищуємо буфер після введення числа

        System.out.print("Введіть рядок для відправки: ");
        String message = scanner.nextLine();
        int intMsg;
        try{
            System.out.print("Введіть число для відправки: ");
            intMsg = scanner.nextInt();
            }catch(InputMismatchException e){
            scanner.close();
            System.err.println("Це не число!");
            return;
        }


        try {
            // 2. Налаштовуємо запуск клієнтського процесу
            ProcessBuilder pb = new ProcessBuilder("java", "-cp",
                    System.getProperty("java.class.path"), "task.additional.Client");

            // Перенаправляємо вивід клієнта в поточну консоль, щоб бачити результат
            pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);
            pb.redirectError(ProcessBuilder.Redirect.INHERIT);

            // Запускаємо процес
            Process client = pb.start();

            // 3. Отримуємо доступ до анонімного каналу (ввід клієнта)
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(client.getOutputStream()));

            // Надсилаємо число і рядок (кожен з нового рядка для зручності зчитування)
            writer.write(count + "\n");
            writer.write(intMsg + "\n");
            writer.write(message + "\n");

            // Обов'язково виштовхуємо дані з буфера та закриваємо потік
            writer.flush();
            writer.close();

            System.out.println("\n[Сервер] Дані успішно надіслано клієнту. Очікування результату...\n");

            // Чекаємо, поки клієнт завершить свою роботу
            client.waitFor();
            System.out.println("\n=== Сервер завершив роботу ===");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}