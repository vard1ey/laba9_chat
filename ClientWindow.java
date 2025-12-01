package ru.example.chat.client;

import ru.example.network.TCPConnection;
import ru.example.network.TCPConnectionListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

public class ClientWindow extends JFrame implements ActionListener, TCPConnectionListener {
    private static final String IP_ADDR = "127.0.0.1";
    private static final int PORT = 8189;
    private static final int WIDTH = 600;
    private static final int HEIGHT = 400;

    private final JTextArea log = new JTextArea();
    private final JTextField fieldNickname = new JTextField("Гость");
    private final JTextField fieldInput = new JTextField();

    private TCPConnection connection;

    public ClientWindow() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(null);
        setAlwaysOnTop(true);

        // Панель для ника
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(new JLabel("Ник: "), BorderLayout.WEST);
        topPanel.add(fieldNickname, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Настройка области сообщений
        log.setEditable(false);
        log.setLineWrap(true);
        log.setFont(new Font("Arial", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(log);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Сообщения"));
        add(scrollPane, BorderLayout.CENTER);

        // Панель для ввода сообщения
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(new JLabel("Сообщение: "), BorderLayout.WEST);
        fieldInput.addActionListener(this);
        bottomPanel.add(fieldInput, BorderLayout.CENTER);

        // Кнопка отправки
        JButton sendButton = new JButton("Отправить");
        sendButton.addActionListener(this);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);

        // Подключаемся к серверу
        connectToServer();
    }

    private void connectToServer() {
        try {
            connection = new TCPConnection(this, IP_ADDR, PORT);
            printMessage("Подключение к серверу...");
        } catch (IOException e) {
            printMessage("Ошибка подключения: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Не удалось подключиться к серверу " + IP_ADDR + ":" + PORT,
                    "Ошибка подключения",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        sendMessage();
    }

    private void sendMessage() {
        String msg = fieldInput.getText().trim();
        if (msg.isEmpty()) return;

        String nickname = fieldNickname.getText().trim();
        if (nickname.isEmpty()) {
            nickname = "Гость";
            fieldNickname.setText(nickname);
        }

        if (connection != null) {
            connection.sendString(nickname + ": " + msg);
            fieldInput.setText("");
            fieldInput.requestFocus();
        } else {
            printMessage("Нет подключения к серверу");
        }
    }

    @Override
    public void onConnectionReady(TCPConnection tcpConnection) {
        printMessage("=== Подключение к серверу установлено ===");
        printMessage("Добро пожаловать в чат, " + fieldNickname.getText() + "!");
        printMessage("=============================");
    }

    @Override
    public void onReceiveString(TCPConnection tcpConnection, String value) {
        printMessage(value);
    }

    @Override
    public void onDisconnect(TCPConnection tcpConnection) {
        printMessage("=== Отключен от сервера ===");
        connection = null;

        // Предлагаем переподключиться
        SwingUtilities.invokeLater(() -> {
            int option = JOptionPane.showConfirmDialog(this,
                    "Соединение с сервером потеряно. Переподключиться?",
                    "Отключение от сервера",
                    JOptionPane.YES_NO_OPTION);

            if (option == JOptionPane.YES_OPTION) {
                connectToServer();
            }
        });
    }

    @Override
    public void onException(TCPConnection tcpConnection, IOException e) {
        printMessage("Ошибка: " + e.getMessage());
    }

    private synchronized void printMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            log.append(message + "\n");
            // Автопрокрутка к новому сообщению
            log.setCaretPosition(log.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientWindow());
    }
}