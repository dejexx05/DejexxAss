import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FiniteQueue extends JFrame implements ActionListener {
    private final JTextField lambdaField;
    private final JTextField muField;
    private final JTextField capacityField;
    private final JTextArea resultArea;
    private final JButton calculateButton;

    public FiniteQueue() {
        setTitle("M/M/1:N Finite Queue Explorer");
        setSize(780, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(10, 16, 28));
        setLayout(new BorderLayout(16, 16));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(14, 23, 42));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        JLabel titleLabel = new JLabel("Finite Queue Performance Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(226, 232, 255));
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        JLabel subtitle = new JLabel("Visualize M/M/1:N metrics with a modern interactive GUI.", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(148, 163, 184));
        headerPanel.add(subtitle, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(18, 18));
        contentPanel.setOpaque(false);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(new Color(17, 28, 48));
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(56, 166, 255, 170), 1, true),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(11, 11, 11, 11);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel lambdaLabel = new JLabel("Arrival rate (λ) per hour:");
        lambdaLabel.setForeground(new Color(226, 232, 255));
        inputPanel.add(lambdaLabel, gbc);

        gbc.gridx = 1;
        lambdaField = new JTextField("8.0", 12);
        styleInputField(lambdaField);
        inputPanel.add(lambdaField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel muLabel = new JLabel("Service rate (μ) per hour:");
        muLabel.setForeground(new Color(226, 232, 255));
        inputPanel.add(muLabel, gbc);

        gbc.gridx = 1;
        muField = new JTextField("9.0", 12);
        styleInputField(muField);
        inputPanel.add(muField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel capacityLabel = new JLabel("System capacity (N):");
        capacityLabel.setForeground(new Color(226, 232, 255));
        inputPanel.add(capacityLabel, gbc);

        gbc.gridx = 1;
        capacityField = new JTextField("10", 12);
        styleInputField(capacityField);
        inputPanel.add(capacityField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        calculateButton = new JButton("Update Metrics");
        calculateButton.addActionListener(this);
        calculateButton.setBackground(new Color(56, 189, 248));
        calculateButton.setForeground(new Color(8, 15, 25));
        calculateButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        calculateButton.setFocusPainted(false);
        calculateButton.setBorder(BorderFactory.createLineBorder(new Color(56, 189, 248), 1, true));
        calculateButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        calculateButton.setPreferredSize(new Dimension(220, 44));
        inputPanel.add(calculateButton, gbc);

        contentPanel.add(inputPanel, BorderLayout.WEST);

        JPanel outputPanel = new JPanel(new BorderLayout(12, 12));
        outputPanel.setBackground(new Color(12, 17, 29));
        outputPanel.setBorder(BorderFactory.createEmptyBorder(18, 0, 18, 18));

        JLabel outputTitle = new JLabel("Calculated Finite Queue Metrics", SwingConstants.LEFT);
        outputTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        outputTitle.setForeground(new Color(226, 232, 255));
        outputPanel.add(outputTitle, BorderLayout.NORTH);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setBackground(new Color(11, 17, 28));
        resultArea.setForeground(new Color(226, 232, 255));
        resultArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(96, 165, 250, 180), 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(new Color(12, 17, 29));
        outputPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 14, 14));
        summaryPanel.setOpaque(false);
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        summaryPanel.add(createSummaryCard("Stable range",
                "Finite queue remains stable even if λ ≥ μ through capacity limits."));
        summaryPanel.add(createSummaryCard("Capacity cap", "N bounds the maximum number of customers in the system."));
        summaryPanel.add(
                createSummaryCard("Arrival control", "Effective arrival uses Pₙ to account for blocked arrivals."));

        outputPanel.add(summaryPanel, BorderLayout.SOUTH);
        contentPanel.add(outputPanel, BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);

        updateResults(8.0, 9.0, 10);
    }

    private JPanel createSummaryCard(String title, String description) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(18, 27, 46));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(56, 189, 248, 150), 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(236, 250, 255));
        card.add(label, BorderLayout.NORTH);

        JLabel text = new JLabel(
                String.format("<html><body style='width: 190px; color: #cbd5e1;'>%s</body></html>", description));
        text.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        text.setForeground(new Color(203, 213, 225));
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private void styleInputField(JTextField field) {
        field.setBackground(new Color(11, 19, 33));
        field.setForeground(new Color(226, 232, 255));
        field.setCaretColor(new Color(56, 189, 248));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(94, 234, 255, 150), 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            double lambda = Double.parseDouble(lambdaField.getText().trim());
            double mu = Double.parseDouble(muField.getText().trim());
            int capacity = Integer.parseInt(capacityField.getText().trim());

            if (lambda <= 0 || mu <= 0) {
                showError("Arrival and service rates must both be positive.");
                return;
            }
            if (capacity <= 0) {
                showError("Capacity must be a positive integer.");
                return;
            }
            updateResults(lambda, mu, capacity);
        } catch (NumberFormatException ex) {
            showError("Please enter valid numeric values for all fields.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private void updateResults(double lambda, double mu, int N) {
        double rho = lambda / mu;
        double p0;
        double pn;

        if (Math.abs(1.0 - rho) < 1e-9) {
            p0 = 1.0 / (N + 1);
            pn = p0;
        } else {
            double rhoPow = Math.pow(rho, N + 1);
            p0 = (1.0 - rho) / (1.0 - rhoPow);
            pn = Math.pow(rho, N) * p0;
        }

        double joinProb = 1.0 - pn;
        double lambdaEff = lambda * joinProb;
        double ls;
        if (Math.abs(1.0 - rho) < 1e-9) {
            ls = N / 2.0;
        } else {
            double rhoPowN1 = Math.pow(rho, N + 1);
            ls = rho / (1.0 - rho) - ((N + 1) * rhoPowN1) / (1.0 - rhoPowN1);
        }
        double lq = ls - (lambdaEff / mu);
        double ws = lambdaEff > 0 ? ls / lambdaEff : 0.0;
        double wq = lambdaEff > 0 ? lq / lambdaEff : 0.0;

        StringBuilder builder = new StringBuilder();
        builder.append("--- M/M/1:N Finite Queue Results ---\n\n");
        builder.append(String.format("Arrival rate (λ): %.4f customers/hour\n", lambda));
        builder.append(String.format("Service rate (μ): %.4f customers/hour\n", mu));
        builder.append(String.format("Capacity (N): %d customers\n", N));
        builder.append(String.format("Utilization (ρ): %.4f\n\n", rho));
        builder.append(String.format("1. Probability system is empty (P0): %.6f\n", p0));
        builder.append(String.format("2. Probability system is full (P%d): %.6f\n", N, pn));
        builder.append(String.format("3. Probability a customer can join: %.6f\n", joinProb));
        builder.append(String.format("4. Effective arrival rate (λeff): %.4f customers/hour\n\n", lambdaEff));
        builder.append(String.format("5. Expected number in system (Ls): %.4f customers\n", ls));
        builder.append(String.format("6. Expected number in queue (Lq): %.4f customers\n\n", lq));
        builder.append(String.format("7. Expected waiting time in system (Ws): %.4f hours\n", ws));
        builder.append(String.format("8. Expected waiting time in queue (Wq): %.4f hours\n", wq));
        builder.append("\nTip: A smaller capacity reduces arrival throughput but caps queue growth.");

        resultArea.setText(builder.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FiniteQueue gui = new FiniteQueue();
            gui.setVisible(true);
        });
    }
}
