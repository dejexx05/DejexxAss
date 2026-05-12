import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class InfiniteQueue extends JFrame implements ActionListener {
    private final JTextField lambdaField;
    private final JTextField muField;
    private final JTextField customersField;
    private final JTextArea resultArea;
    private final JButton calculateButton;

    public InfiniteQueue() {
        setTitle("M/M/1 Infinite Queue Simulator");
        setSize(640, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(12, 18, 31));
        setLayout(new BorderLayout(14, 14));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(18, 33, 63));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        JLabel titleLabel = new JLabel("Infinite Queue Performance Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(200, 225, 255));
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(new Color(20, 35, 58));
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(56, 189, 248, 180), 1, true),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel lambdaLabel = new JLabel("Arrival rate (lambda) per hour:");
        lambdaLabel.setForeground(new Color(216, 226, 239));
        inputPanel.add(lambdaLabel, gbc);

        gbc.gridx = 1;
        lambdaField = new JTextField("8.0", 12);
        styleInputField(lambdaField);
        inputPanel.add(lambdaField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel muLabel = new JLabel("Service rate (mu) per hour:");
        muLabel.setForeground(new Color(216, 226, 239));
        inputPanel.add(muLabel, gbc);

        gbc.gridx = 1;
        muField = new JTextField("9.0", 12);
        styleInputField(muField);
        inputPanel.add(muField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel customersLabel = new JLabel("Customer count (n) for Pn:");
        customersLabel.setForeground(new Color(216, 226, 239));
        inputPanel.add(customersLabel, gbc);

        gbc.gridx = 1;
        customersField = new JTextField("2", 12);
        styleInputField(customersField);
        inputPanel.add(customersField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        calculateButton = new JButton("Calculate Metrics");
        calculateButton.addActionListener(this);
        calculateButton.setBackground(new Color(56, 189, 248));
        calculateButton.setForeground(new Color(10, 15, 25));
        calculateButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        calculateButton.setFocusPainted(false);
        calculateButton.setBorder(BorderFactory.createLineBorder(new Color(56, 189, 248), 1, true));
        calculateButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        calculateButton.setPreferredSize(new Dimension(210, 42));
        inputPanel.add(calculateButton, gbc);

        add(inputPanel, BorderLayout.WEST);

        JPanel outputPanel = new JPanel(new BorderLayout());
        outputPanel.setBackground(new Color(12, 18, 31));
        outputPanel.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 16));

        JLabel outputTitle = new JLabel("Queue Metrics", SwingConstants.LEFT);
        outputTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        outputTitle.setForeground(new Color(214, 234, 255));
        outputTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        outputPanel.add(outputTitle, BorderLayout.NORTH);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setBackground(new Color(10, 16, 28));
        resultArea.setForeground(new Color(226, 232, 255));
        resultArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(96, 165, 250, 170), 1, true),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(new Color(12, 18, 31));
        outputPanel.add(scrollPane, BorderLayout.CENTER);

        add(outputPanel, BorderLayout.CENTER);

        updateResults(8.0, 9.0, 2);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            double lambda = Double.parseDouble(lambdaField.getText().trim());
            double mu = Double.parseDouble(muField.getText().trim());
            int n = Integer.parseInt(customersField.getText().trim());
            if (lambda <= 0 || mu <= 0) {
                showError("Arrival and service rates must be positive numbers.");
                return;
            }
            if (lambda >= mu) {
                showError("For a stable infinite queue, the arrival rate must be less than the service rate.");
                return;
            }
            if (n < 0) {
                showError("Customer count must be a non-negative integer.");
                return;
            }
            updateResults(lambda, mu, n);
        } catch (NumberFormatException ex) {
            showError("Please enter valid numeric values for lambda, mu, and customer count.");
        }
    }

    private void styleInputField(JTextField field) {
        field.setBackground(new Color(14, 23, 39));
        field.setForeground(new Color(226, 232, 255));
        field.setCaretColor(new Color(56, 189, 248));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(94, 234, 255, 170), 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private void updateResults(double lambda, double mu, int n) {
        double rho = lambda / mu;
        double p0 = 1.0 - rho;
        double p1 = rho * p0;
        double pAtLeast2 = 1.0 - (p0 + p1);
        double pn = Math.pow(rho, n) * p0;
        double pnOrMore = Math.pow(rho, n);
        double ls = rho / (1.0 - rho);
        double lq = (rho * rho) / (1.0 - rho);
        double ws = 1.0 / (mu - lambda);
        double wq = rho / (mu - lambda);

        StringBuilder builder = new StringBuilder();
        builder.append("--- M/M/1 Infinite Queue Results ---\n\n");
        builder.append(String.format("Arrival rate (lambda): %.4f customers/hour\n", lambda));
        builder.append(String.format("Service rate (mu): %.4f customers/hour\n", mu));
        builder.append(String.format("Utilization (rho): %.4f\n\n", rho));
        builder.append(String.format("1. Probability system is empty (P0): %.4f\n", p0));
        builder.append(String.format("2. Probability exactly one customer present (P1): %.4f\n", p1));
        builder.append(String.format("3. Probability two or more customers present: %.4f\n\n", pAtLeast2));
        builder.append(String.format("4. Probability exactly %d customers present (P%d): %.6f\n", n, n, pn));
        builder.append(String.format("5. Probability at least %d customers present: %.6f\n\n", n, pnOrMore));
        builder.append(String.format("6. Expected number in system (Ls): %.4f customers\n", ls));
        builder.append(String.format("7. Expected number in queue (Lq): %.4f customers\n\n", lq));
        builder.append(String.format("8. Expected waiting time in system (Ws): %.4f hours\n", ws));
        builder.append(String.format("9. Expected waiting time in queue (Wq): %.4f hours\n", wq));
        builder.append("\nTip: If lambda is too close to mu, queue length and delays grow quickly.");

        resultArea.setText(builder.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            InfiniteQueue gui = new InfiniteQueue();
            gui.setVisible(true);
        });
    }
}
