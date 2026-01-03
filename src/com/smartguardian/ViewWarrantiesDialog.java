package com.smartguardian;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class ViewWarrantiesDialog extends JDialog {
    private JTextArea textArea;

    public ViewWarrantiesDialog(JFrame parent) {
        super(parent, "View Warranties", true);
        setLayout(new BorderLayout(10, 10));

        textArea = new JTextArea(15, 40);
        textArea.setEditable(false);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(textArea);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton editButton = new JButton("Edit Warranty");
        JButton deleteButton = new JButton("Delete Warranty");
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
            String nameToEdit = JOptionPane.showInputDialog(this, "Enter the product name to edit:");
            if (nameToEdit == null || nameToEdit.trim().isEmpty()) return;

            Warranty target = null;
            for (Warranty w : Main.warranties) {
                if (w.productName.equalsIgnoreCase(nameToEdit.trim())) {
                    target = w;
                    break;
                }
            }

            if (target == null) {
                JOptionPane.showMessageDialog(this, "Warranty not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                String newProductName = JOptionPane.showInputDialog(this, "Edit Product Name:", target.productName);
                if (newProductName == null || newProductName.trim().isEmpty()) return;

                String newCompany = JOptionPane.showInputDialog(this, "Edit Company:", target.company);
                if (newCompany == null || newCompany.trim().isEmpty()) return;

                String newPriceStr = JOptionPane.showInputDialog(this, "Edit Price (₹):", target.price);
                if (newPriceStr == null || newPriceStr.trim().isEmpty()) return;
                double newPrice = Double.parseDouble(newPriceStr.trim());

                String newDateStr = JOptionPane.showInputDialog(this, "Edit Expiry Date (YYYY-MM-DD):", target.expiryDate);
                if (newDateStr == null || newDateStr.trim().isEmpty()) return;
                LocalDate newExpiryDate = LocalDate.parse(newDateStr.trim());


                target.productName = newProductName;
                target.company = newCompany;
                target.price = newPrice;
                target.expiryDate = newExpiryDate;


                try (Connection conn = DBConnection.connect()) {
                    if (conn != null) {
                        String updateQuery = "UPDATE warranties SET product_name=?, company=?, price=?, expiry_date=? WHERE product_name=?";
                        PreparedStatement ps = conn.prepareStatement(updateQuery);
                        ps.setString(1, newProductName);
                        ps.setString(2, newCompany);
                        ps.setDouble(3, newPrice);
                        ps.setDate(4, Date.valueOf(newExpiryDate));
                        ps.setString(5, nameToEdit.trim());
                        ps.executeUpdate();
                    }
                }

                JOptionPane.showMessageDialog(this, " Warranty updated successfully!");
                refreshText();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });

        deleteButton.addActionListener(e -> {
            String nameToDelete = JOptionPane.showInputDialog(this, "Enter the product name to delete:");
            if (nameToDelete == null || nameToDelete.trim().isEmpty()) return;

            Warranty target = null;
            for (Warranty w : Main.warranties) {
                if (w.productName.equalsIgnoreCase(nameToDelete.trim())) {
                    target = w;
                    break;
                }
            }

            if (target == null) {
                JOptionPane.showMessageDialog(this, "Warranty not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete \"" + target.productName + "\"?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Main.warranties.remove(target);

                try (Connection conn = DBConnection.connect()) {
                    if (conn != null) {
                        String deleteQuery = "DELETE FROM warranties WHERE product_name=?";
                        PreparedStatement ps = conn.prepareStatement(deleteQuery);
                        ps.setString(1, nameToDelete.trim());
                        ps.executeUpdate();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }

                JOptionPane.showMessageDialog(this, "Warranty deleted successfully!");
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
                String query = "SELECT product_name, company, price, expiry_date FROM warranties ORDER BY expiry_date ASC";
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery();

                if (!rs.isBeforeFirst()) {
                    textArea.setText("No warranties found.");
                    return;
                }

                Main.warranties.clear();
                while (rs.next()) {
                    String product = rs.getString("product_name");
                    String company = rs.getString("company");
                    double price = rs.getDouble("price");
                    LocalDate expiry = rs.getDate("expiry_date").toLocalDate();

                    Warranty w = new Warranty(product, company, price, expiry);
                    Main.warranties.add(w);

                    sb.append("Product Name: ").append(product)
                            .append("\nCompany: ").append(company)
                            .append("\nPrice: ₹").append(price)
                            .append("\nExpiry Date: ").append(expiry)
                            .append("\n---------------------------------\n");
                }
                textArea.setText(sb.toString());
            } else {
                textArea.setText("No database connection available.");
            }
        } catch (Exception e) {
            textArea.setText("Error loading warranties: " + e.getMessage());
        }
    }
}
