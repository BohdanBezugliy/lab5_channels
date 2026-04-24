package example.ex5_3;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Server {
    int numClients;
    byte[] byteMessage;

    public Server(int numClients) {
        this.numClients = numClients;
    }

    public void start(String message) {
        byteMessage = message.getBytes(StandardCharsets.UTF_8);

        for (int i = 0; i < numClients; i++) {
            // Замість імені каналу генеруємо унікальний порт для кожного клієнта
            int port = 8000 + i;
            // Створюємо та запускаємо новий потік
            Thread t = new Thread(() -> serverThread(port));
            t.start();
        }
    }

    private void serverThread(int port) {
        try {
            // Створюємо серверний сокет на визначеному порту
            ServerSocket serverSocket = new ServerSocket(port);

            // Запускаємо клієнтський процес, передаючи йому порт як аргумент
            ProcessBuilder pb = new ProcessBuilder("java", "-cp",
                    System.getProperty("java.class.path"), "example.ex5_3.Client", String.valueOf(port));
            pb.inheritIO(); // Перенаправляємо вивід клієнта в поточну консоль
            Process client = pb.start();

            System.out.println("[" + port + "] Waiting for client...");
            Socket socket = serverSocket.accept(); // Аналог WaitForConnection()

            OutputStream out = socket.getOutputStream();
            InputStream in = socket.getInputStream();

            // Надсилаємо повідомлення (sending)
            out.write(byteMessage);
            out.flush();
            System.out.println("[" + port + "] Client has received the message");

            // Отримуємо відповідь (receive)
            byte[] reqBytes = new byte[100];
            int bytesRead = in.read(reqBytes);
            if (bytesRead > 0) {
                String response = new String(reqBytes, 0, bytesRead, StandardCharsets.UTF_8);
                System.out.println("[" + port + "] Got request: " + response);
            }

            // Чекаємо завершення роботи клієнта
            client.waitFor();
            System.out.println("[" + port + "] Client has exited");

            socket.close();
            serverSocket.close();

        } catch (Exception ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    static void main() {
        System.out.println("Process Server.");
        Scanner scanner = new Scanner(System.in);

        System.out.print("Count of processes: ");
        int count = scanner.nextInt();
        scanner.nextLine(); // Очищуємо буфер після введення числа

        // Створюємо сервер
        Server server = new Server(count);

        System.out.print("Enter message: ");
        String message = scanner.nextLine();

        // Запускаємо сервер
        server.start(message);

        scanner.close();
    }
}