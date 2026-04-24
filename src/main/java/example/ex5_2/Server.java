package example.ex5_2;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    static void main() {
        System.out.println("Process Server.");

        // Створюємо серверний сокет на порту 8000 (аналог NamedPipeServerStream)
        try (ServerSocket serverSocket = new ServerSocket(8000)) {
            System.out.println("Waiting for client...");

            // Блокуємо потік до підключення клієнта (аналог WaitForConnection)
            Socket clientSocket = serverSocket.accept();
            System.out.println("Client has connected...");

            // Очікування введення (аналог Console.ReadKey())
            System.out.println("Press Enter to continue");
            System.in.read();

            try {
                InputStream in = clientSocket.getInputStream();
                OutputStream out = clientSocket.getOutputStream();

                // Відправляємо байт (send)
                byte sendData = 48;
                out.write(sendData);
                out.flush(); // Важливо виштовхнути дані з буфера
                System.out.println("Sended: " + sendData);

                // Отримуємо байт (receive)
                int dataReceive = in.read();
                System.out.println("Received: " + dataReceive);

                clientSocket.close();
            } catch (IOException ex) {
                System.out.println("Error: " + ex.getMessage());
            }

        } catch (IOException ex) {
            System.out.println("Server Error: " + ex.getMessage());
        }
    }
}