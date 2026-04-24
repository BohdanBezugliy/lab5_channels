package task.general;

import javax.swing.*;
import java.awt.*;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;

public class Client extends JFrame {
    private JLabel infoLabel;
    private JButton addBtn, subBtn, mulBtn, divBtn;
    private double n1, n2;
    private DataOutputStream out;
    private Socket socket;

    public Client(int port) {
        setTitle("Клієнт (Вибір операції)");
        setSize(400, 150);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(620, 200);
        setLayout(new FlowLayout());

        infoLabel = new JLabel("Підключення до сервера...");
        add(infoLabel);

        addBtn = new JButton("+");
        subBtn = new JButton("-");
        mulBtn = new JButton("*");
        divBtn = new JButton("/");

        // Вимикаємо кнопки до отримання даних від сервера
        addBtn.setEnabled(false);
        subBtn.setEnabled(false);
        mulBtn.setEnabled(false);
        divBtn.setEnabled(false);

        add(addBtn); add(subBtn); add(mulBtn); add(divBtn);

        // Прив'язуємо дії до кнопок
        addBtn.addActionListener(e -> sendResult(n1 + n2, "+"));
        subBtn.addActionListener(e -> sendResult(n1 - n2, "-"));
        mulBtn.addActionListener(e -> sendResult(n1 * n2, "*"));
        divBtn.addActionListener(e -> {
            if (n2 != 0) {
                sendResult(n1 / n2, "/");
            } else {
                JOptionPane.showMessageDialog(this, "Ділення на нуль неможливе!", "Помилка", JOptionPane.ERROR_MESSAGE);
            }
        });

        connectToServer(port);
    }

    private void connectToServer(int port) {
        new Thread(() -> {
            try {
                // Підключаємося до сервера
                socket = new Socket("localhost", port);
                DataInputStream in = new DataInputStream(socket.getInputStream());
                out = new DataOutputStream(socket.getOutputStream());

                // Зчитуємо надіслані числа
                n1 = in.readDouble();
                n2 = in.readDouble();

                // Оновлюємо інтерфейс
                SwingUtilities.invokeLater(() -> {
                    infoLabel.setText("Числа: " + n1 + " та " + n2 + ". Оберіть дію:");
                    addBtn.setEnabled(true);
                    subBtn.setEnabled(true);
                    mulBtn.setEnabled(true);
                    divBtn.setEnabled(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> infoLabel.setText("Помилка підключення до сервера."));
            }
        }).start();
    }

    private void sendResult(double result, String op) {
        try {
            // Формуємо рядок з результатом
            String response = n1 + " " + op + " " + n2 + " = " + result;

            // Надсилаємо серверу
            out.writeUTF(response);

            // Закриваємо з'єднання та блокуємо кнопки
            socket.close();
            infoLabel.setText("Результат відправлено!");
            addBtn.setEnabled(false);
            subBtn.setEnabled(false);
            mulBtn.setEnabled(false);
            divBtn.setEnabled(false);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // Отримуємо порт з аргументів (його передає сервер при запуску)
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8003;
        SwingUtilities.invokeLater(() -> new Client(port).setVisible(true));
    }
}