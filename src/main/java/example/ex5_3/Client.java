package example.ex5_3;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Client {
    int port;
    long clientID;

    public Client(String serverID) {
        this.port = Integer.parseInt(serverID);
        // Отримуємо ID поточного процесу (аналог Process.GetCurrentProcess().Id)
        this.clientID = ProcessHandle.current().pid();
    }

    public void start() {
        try {
            // Підключаємося (receive)
            Socket clientPipe = new Socket("localhost", port);
            InputStream in = clientPipe.getInputStream();
            OutputStream out = clientPipe.getOutputStream();

            byte[] inBytes = new byte[100];
            int bytesRead = in.read(inBytes);
            if (bytesRead > 0) {
                String inStr = new String(inBytes, 0, bytesRead, StandardCharsets.UTF_8);
                System.out.println("\t Received from server: " + inStr);
            }

            // Відправляємо відповідь (send)
            System.out.println("\t Sending message to server...");
            String replyMessage = "\t Hello, server! I'm your client #" + clientID;
            byte[] outBytes = replyMessage.getBytes(StandardCharsets.UTF_8);

            out.write(outBytes);
            out.flush();

            System.out.println("\t The message has been received by server");

            clientPipe.close();

        } catch (Exception ex) {
            System.out.println("\t Error: " + ex.getMessage());
        }
    }

    static void main(String[] args) {
        System.out.println("\t Process client.");
        if (args.length > 0) {
            Client client = new Client(args[0]);
            client.start();
        } else {
            System.out.println("\t Error: Port argument is missing.");
        }
    }
}