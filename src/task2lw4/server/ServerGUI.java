package task2lw4.server;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class ServerGUI extends JFrame {
    private JTextField portField;
    private JButton startButton;
    private JButton stopButton;
    private JTextArea logArea;
    private TaskServer server;
    private Thread serverThread;

    public ServerGUI() {
        initComponents();
        setTitle("Dynamic Task Server");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopServer();
                System.exit(0);
            }
        });
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Панель управління
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Server Control"));

        controlPanel.add(new JLabel("Port:"));
        portField = new JTextField("12345", 6);
        controlPanel.add(portField);

        startButton = new JButton("Start Server");
        stopButton = new JButton("Stop Server");
        stopButton.setEnabled(false);

        controlPanel.add(startButton);
        controlPanel.add(stopButton);

        // Область логування
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Server Log"));

        add(controlPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Дії кнопок
        startButton.addActionListener(e -> startServer());
        stopButton.addActionListener(e -> stopServer());
    }

    private void startServer() {
        try {
            int port = Integer.parseInt(portField.getText());
            server = new TaskServer(port);
            serverThread = new Thread(() -> server.start());
            serverThread.start();

            startButton.setEnabled(false);
            stopButton.setEnabled(true);
            portField.setEnabled(false);

            log("Server started on port " + port);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid port number!");
        }
    }

    private void stopServer() {
        if (server != null) {
            server.stop();
            log("Server stopped");
        }
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        portField.setEnabled(true);
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append("[" + new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date()) + "] " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ServerGUI().setVisible(true));
    }
}
