package com.smartguardian;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class ViewSubscriptionsDialog extends JDialog {
    private JTextArea textArea;

    public ViewSubscriptionsDialog(JFrame parent) {
        super(parent, "View Subscriptions", true);
        setLayout(new BorderLayout(10, 10));

        textArea = new JTextArea(15, 40);
        textArea.setEditable(false);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(textArea);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton editButton = new JButton("Edit Subscription");
        JButton deleteButton = new JButton("Delete Subscription");
        JButton closeButton = new JButton("Close");


        editButton.setBackground(new Color(52, 152, 219));
        editButton.setForeground(Color.WHITE);
        editButton.setFocusPainted(false);

        deleteButton.setBackground(new Color(231, 76, 60));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);

        closeButton.setBackground(new Color(100, 100, 100));
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);

        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshText();


        editButton.addActionListener(e -> {
            String nameToEdit = JOptionPane.showInputDialog(this, "Enter the subscription name to edit:");
            if (nameToEdit == null || nameToEdit.trim().isEmpty()) return;

            Subscription target = null;
            for (Subscription s : Main.subscriptions) {
                if (s.name.equalsIgnoreCase(nameToEdit.trim())) {
                    target = s;
                    break;
                }
            }

            if (target == null) {
                JOptionPane.showMessageDialog(this, "Subscription not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                String newName = JOptionPane.showInputDialog(this, "Edit Name:", target.name);
                if (newName == null || newName.trim().isEmpty()) return;

                String newCostStr = JOptionPane.showInputDialog(this, "Edit Cost (₹):", target.cost);
                if (newCostStr == null || newCostStr.trim().isEmpty()) return;
                double newCost = Double.parseDouble(newCostStr.trim());

                String newDateStr = JOptionPane.showInputDialog(this, "Edit Next Billing Date (YYYY-MM-DD):", target.nextBillingDate);
                if (newDateStr == null || newDateStr.trim().isEmpty()) return;
                LocalDate newDate = LocalDate.parse(newDateStr.trim());

                String[] categories = {"Entertainment", "Software", "Retail", "Education", "Others"};
                String newCategory = (String) JOptionPane.showInputDialog(this, "Select Category:", "Edit Category",
                        JOptionPane.PLAIN_MESSAGE, null, categories, target.category);

                if (newCategory == null) return;


                target.name = newName;
                target.cost = newCost;
                target.nextBillingDate = newDate;
                target.category = newCategory;


                try (Connection conn = DBConnection.connect()) {
                    if (conn != null) {
                        String updateQuery = "UPDATE subscriptions SET name=?, cost=?, next_billing_date=?, category=? WHERE name=?";
                        PreparedStatement ps = conn.prepareStatement(updateQuery);
                        ps.setString(1, newName);
                        ps.setDouble(2, newCost);
                        ps.setDate(3, Date.valueOf(newDate));
                        ps.setString(4, newCategory);
                        ps.setString(5, nameToEdit.trim());
                        ps.executeUpdate();
                    }
                }

                JOptionPane.showMessageDialog(this, " Subscription updated successfully!");
                refreshText();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });


        deleteButton.addActionListener(e -> {
            String nameToDelete = JOptionPane.showInputDialog(this, "Enter the subscription name to delete:");
            if (nameToDelete == null || nameToDelete.trim().isEmpty()) return;

            Subscription target = null;
            for (Subscription s : Main.subscriptions) {
                if (s.name.equalsIgnoreCase(nameToDelete.trim())) {
                    target = s;
                    break;
                }
            }

            if (target == null) {
                JOptionPane.showMessageDialog(this, "Subscription not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete \"" + target.name + "\"?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Main.subscriptions.remove(target);


                try (Connection conn = DBConnection.connect()) {
                    if (conn != null) {
                        String deleteQuery = "DELETE FROM subscriptions WHERE name=?";
                        PreparedStatement ps = conn.prepareStatement(deleteQuery);
                        ps.setString(1, nameToDelete.trim());
                        ps.executeUpdate();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }

                JOptionPane.showMessageDialog(this, "🗑️ Subscription deleted successfully!");
                refreshText();
            }
        });


        closeButton.addActionListener(e -> dispose());


        setPreferredSize(new Dimension(600, 400));
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }

    private void refreshText() {
        textArea.setText("");
        StringBuilder sb = new StringBuilder();

        try (Connection conn = DBConnection.connect()) {
            if (conn != null) {

                String query = "SELECT name, cost, next_billing_date, category FROM subscriptions ORDER BY next_billing_date ASC";
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery();

                if (!rs.isBeforeFirst()) {
                    textArea.setText("No subscriptions found.");
                    return;
                }

                Main.subscriptions.clear();
                while (rs.next()) {
                    String name = rs.getString("name");
                    double cost = rs.getDouble("cost");
                    LocalDate date = rs.getDate("next_billing_date").toLocalDate();
                    String category = rs.getString("category");

                    Subscription s = new Subscription(name, cost, date, category);
                    Main.subscriptions.add(s);

                    sb.append("Name: ").append(name)
                            .append("\nCost: ₹").append(cost)
                            .append("\nNext Billing Date: ").append(date)
                            .append("\nCategory: ").append(category)
                            .append("\n---------------------------------\n");
                }
                textArea.setText(sb.toString());
            } else {
                textArea.setText("No database connection available.");
            }
        } catch (Exception e) {
            textArea.setText("Error loading subscriptions: " + e.getMessage());
        }
    }
}
