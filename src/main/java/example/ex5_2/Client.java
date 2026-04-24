package example.ex5_2;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

public class Client {
    static void main() {
        System.out.println("Process client.");

        // Підключаємося до локального сервера на порт 8000 (аналог NamedPipeClientStream)
        try (Socket socket = new Socket("localhost", 8000)) {
            System.out.println("Connected with server");

            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

            // Читаємо дані від сервера (read data)
            int dataReceive = in.read();
            System.out.println("Client receive: " + dataReceive);

            // Відправляємо дані серверу (write data)
            byte dataSend = 24;
            out.write(dataSend);
            out.flush(); // Виштовхуємо дані з буфера
            System.out.println("Client send: " + dataSend);

        } catch (IOException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}