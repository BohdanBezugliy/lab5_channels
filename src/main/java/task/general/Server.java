package task.general;

import javax.swing.*;
import java.awt.*;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Server extends JFrame {
    private JTextField num1Field, num2Field;
    private JLabel resultLabel;
    private JButton sendButton;

    public Server() {
        setTitle("Сервер (Завдання 3)");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(200, 200);
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel(" Введіть число 1:"));
        num1Field = new JTextField("10");
        add(num1Field);

        add(new JLabel(" Введіть число 2:"));
        num2Field = new JTextField("5");
        add(num2Field);

        sendButton = new JButton("Надіслати клієнту");
        add(sendButton);

        resultLabel = new JLabel(" Результат: (очікування)");
        add(resultLabel);

        sendButton.addActionListener(e -> startServer());
    }

    private void startServer() {
        sendButton.setEnabled(false);
        resultLabel.setText(" Результат: очікування клієнта...");

        // Запускаємо мережеву роботу в окремому потоці, щоб не блокувати інтерфейс (GUI)
        new Thread(() -> {
            try {
                double n1 = Double.parseDouble(num1Field.getText());
                double n2 = Double.parseDouble(num2Field.getText());

                try (ServerSocket serverSocket = new ServerSocket(8003)) {
                    // Автоматично запускаємо клієнтський процес
                    ProcessBuilder pb = new ProcessBuilder("java", "-cp", System.getProperty("java.class.path"), "task.ClientTask3", "8003");
                    pb.start();

                    // Чекаємо підключення клієнта
                    Socket socket = serverSocket.accept();
                    DataOutputStream out = new DataOutputStream(socket.getOutputStream());
                    DataInputStream in = new DataInputStream(socket.getInputStream());

                    // Надсилаємо два числа клієнту
                    out.writeDouble(n1);
                    out.writeDouble(n2);

                    // Чекаємо обчислений результат (рядок) від клієнта
                    String result = in.readUTF();

                    // Оновлюємо інтерфейс результатами
                    SwingUtilities.invokeLater(() -> {
                        resultLabel.setText(" Результат: " + result);
                        sendButton.setEnabled(true);
                    });
                }
            } catch (NumberFormatException ex) {
                SwingUtilities.invokeLater(() -> {
                    resultLabel.setText(" Помилка: Введіть коректні числа!");
                    sendButton.setEnabled(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    resultLabel.setText(" Помилка: " + ex.getMessage());
                    sendButton.setEnabled(true);
                });
            }
        }).start();
    }

    public static void main(String[] args) {
        // Запуск Swing-застосунку
        SwingUtilities.invokeLater(() -> new Server().setVisible(true));
    }
}