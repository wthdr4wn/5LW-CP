package task2lw4.client;

import task2lw4.common.Result;

import javax.swing.*;
import java.awt.*;

public class ClientGUI extends JFrame {
    private JTextField hostField, portField, paramField;
    private JTextArea resultArea;
    private JButton calculateButton, clearButton, exitButton;
    private TaskClient client;

    public ClientGUI() {
        initComponents();
        setTitle("Dynamic Task Client - Factorial Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Панель підключення
        JPanel connPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        connPanel.setBorder(BorderFactory.createTitledBorder("Server Connection"));
        connPanel.add(new JLabel("Host:"));
        hostField = new JTextField("localhost", 10);
        connPanel.add(hostField);
        connPanel.add(new JLabel("Port:"));
        portField = new JTextField("12345", 6);
        connPanel.add(portField);

        // Панель параметрів
        JPanel paramPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        paramPanel.setBorder(BorderFactory.createTitledBorder("Task Parameter"));
        paramPanel.add(new JLabel("Factorial of:"));
        paramField = new JTextField("10", 10);
        paramPanel.add(paramField);

        calculateButton = new JButton("Calculate Factorial");
        paramPanel.add(calculateButton);

        // Панель кнопок
        JPanel btnPanel = new JPanel(new FlowLayout());
        clearButton = new JButton("Clear");
        exitButton = new JButton("Exit");
        btnPanel.add(clearButton);
        btnPanel.add(exitButton);

        // Область результатів
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Result"));

        // Розміщення
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.add(connPanel);
        topPanel.add(paramPanel);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        // Дії кнопок
        calculateButton.addActionListener(e -> calculate());
        clearButton.addActionListener(e -> resultArea.setText(""));
        exitButton.addActionListener(e -> System.exit(0));
    }

    private void calculate() {
        try {
            String host = hostField.getText();
            int port = Integer.parseInt(portField.getText());
            int n = Integer.parseInt(paramField.getText());

            if (n < 0) {
                JOptionPane.showMessageDialog(this, "Please enter a non-negative integer!");
                return;
            }

            client = new TaskClient(host, port);

            resultArea.append("Connecting to " + host + ":" + port + "...\n");
            resultArea.append("Calculating factorial of " + n + "...\n");

            JobFactorial job = new JobFactorial();
            Result result = client.executeTask(job, n);

            if (result != null && result.getCompletionTime() >= 0) {
                resultArea.append("✓ Result: " + result.getOutput() + "\n");
                resultArea.append("✓ Time: " + result.getCompletionTime() + " ms\n");
                resultArea.append("----------------------------------------\n");
            } else {
                resultArea.append("✗ Error: " + (result != null ? result.getOutput() : "Unknown error") + "\n");
                resultArea.append("----------------------------------------\n");
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid port or number format!");
        } catch (Exception e) {
            resultArea.append("✗ Error: " + e.getMessage() + "\n");
            resultArea.append("----------------------------------------\n");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientGUI().setVisible(true));
    }
}
