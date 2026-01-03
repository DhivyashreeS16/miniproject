package com.smartguardian;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ExpenseDialog extends JDialog {

    private JTextField yearField, monthField;
    private JButton showButton, cancelButton;

    public ExpenseDialog(JFrame parent) {
        super(parent, "Show Monthly / Yearly Expenses", true);
        setLayout(new BorderLayout(15, 15));
        setPreferredSize(parent.getSize());


        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(220, 235, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);


        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel yearLabel = new JLabel("Year (YYYY):");
        yearLabel.setFont(labelFont);
        formPanel.add(yearLabel, gbc);

        gbc.gridx = 1;
        yearField = new JTextField();
        yearField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(yearField, gbc);


        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel monthLabel = new JLabel("Month (1–12) — Optional:");
        monthLabel.setFont(labelFont);
        formPanel.add(monthLabel, gbc);

        gbc.gridx = 1;
        monthField = new JTextField();
        monthField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(monthField, gbc);


        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15));
        buttonPanel.setBackground(new Color(220, 235, 255));

        showButton = new JButton("Show");
        cancelButton = new JButton("Cancel");

        styleButton(showButton, new Color(46, 204, 113));  // Green
        styleButton(cancelButton, new Color(231, 76, 60)); // Red

        buttonPanel.add(showButton);
        buttonPanel.add(cancelButton);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);


        showButton.addActionListener(e -> {
            try {
                String yearText = yearField.getText().trim();
                String monthText = monthField.getText().trim();

                if (yearText.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter a year.", "Missing Input", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int year = Integer.parseInt(yearText);
                Integer month = null;
                if (!monthText.isEmpty()) {
                    month = Integer.parseInt(monthText);
                    if (month < 1 || month > 12)
                        throw new IllegalArgumentException("Month must be between 1 and 12.");
                }

                double subTotal = 0, warTotal = 0;
                StringBuilder sb = new StringBuilder();

                if (month == null)
                    sb.append("💰 Expenses for the year ").append(year).append("\n\n");
                else
                    sb.append("💰 Expenses for ").append(year).append("-").append(String.format("%02d", month)).append("\n\n");


                for (Subscription s : Main.subscriptions) {
                    boolean match = (month == null)
                            ? s.nextBillingDate.getYear() == year
                            : (s.nextBillingDate.getYear() == year && s.nextBillingDate.getMonthValue() == month);

                    if (match) {
                        sb.append("Subscription: ").append(s.name)
                                .append(" — ₹").append(s.cost).append("\n");
                        subTotal += s.cost;
                    }
                }

                for (Warranty w : Main.warranties) {
                    boolean match = (month == null)
                            ? w.expiryDate.getYear() == year
                            : (w.expiryDate.getYear() == year && w.expiryDate.getMonthValue() == month);

                    if (match) {
                        sb.append("Warranty: ").append(w.productName)
                                .append(" — ₹").append(w.price).append("\n");
                        warTotal += w.price;
                    }
                }


                try (Connection conn = DBConnection.connect()) {
                    if (conn != null) {
                        // ✅ Use correct DB column: next_billing_date
                        String subQuery = (month == null)
                                ? "SELECT name, cost FROM subscriptions WHERE YEAR(next_billing_date)=?"
                                : "SELECT name, cost FROM subscriptions WHERE YEAR(next_billing_date)=? AND MONTH(next_billing_date)=?";
                        PreparedStatement psSub = conn.prepareStatement(subQuery);
                        psSub.setInt(1, year);
                        if (month != null) psSub.setInt(2, month);
                        ResultSet rsSub = psSub.executeQuery();
                        while (rsSub.next()) {
                            sb.append("DB Subscription: ").append(rsSub.getString("name"))
                                    .append(" — ₹").append(rsSub.getDouble("cost")).append("\n");
                            subTotal += rsSub.getDouble("cost");
                        }


                        String warQuery = (month == null)
                                ? "SELECT product_name, price FROM warranties WHERE YEAR(expiry_date)=?"
                                : "SELECT product_name, price FROM warranties WHERE YEAR(expiry_date)=? AND MONTH(expiry_date)=?";
                        PreparedStatement psWar = conn.prepareStatement(warQuery);
                        psWar.setInt(1, year);
                        if (month != null) psWar.setInt(2, month);
                        ResultSet rsWar = psWar.executeQuery();
                        while (rsWar.next()) {
                            sb.append("DB Warranty: ").append(rsWar.getString("product_name"))
                                    .append(" — ₹").append(rsWar.getDouble("price")).append("\n");
                            warTotal += rsWar.getDouble("price");
                        }
                    }
                }

                if (subTotal == 0 && warTotal == 0)
                    sb.append("\nNo expenses found for this ").append(month == null ? "year." : "month.");

                sb.append("\n\nTotal Subscriptions: ₹").append(String.format("%.2f", subTotal))
                        .append("\nTotal Warranties: ₹").append(String.format("%.2f", warTotal))
                        .append("\nGrand Total: ₹").append(String.format("%.2f", subTotal + warTotal));

                JOptionPane.showMessageDialog(this, sb.toString(),
                        (month == null ? "Yearly Expenses" : "Monthly Expenses"),
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input! " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dispose());


        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }


    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
