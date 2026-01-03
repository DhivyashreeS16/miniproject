package com.smartguardian;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class AddWarrantyDialog extends JDialog {

    private JComboBox<String> categoryDropdown;
    private JComboBox<String> productDropdown;
    private JTextField customProductField, companyField, priceField, expiryField;
    private JButton addButton, cancelButton;

    public AddWarrantyDialog(JFrame parent) {
        super(parent, "Add Warranty", true);
        setLayout(new BorderLayout(15, 15));
        setPreferredSize(parent.getSize());

        String[] categories = {"Home Appliances", "Electronic Device", "Hardware Equipments", "Retail", "Others"};
        categoryDropdown = new JComboBox<>(categories);


        String[] appliances = {"Washing Machine", "Refrigerator", "Microwave Oven", "Air Conditioner"};
        String[] electronics = {"Smartphone", "Laptop", "Television", "Tablet", "Smartwatch"};
        String[] hardware = {"Power Drill", "Screwdriver Set", "Electric Saw", "Welding Machine"};
        String[] retail = {"Coffee Maker", "Toaster", "Mixer Grinder", "Hair Dryer"};


        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(220, 235, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);


        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setFont(labelFont);
        formPanel.add(categoryLabel, gbc);

        gbc.gridx = 1;
        categoryDropdown.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(categoryDropdown, gbc);


        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel productLabel = new JLabel("Product Name:");
        productLabel.setFont(labelFont);
        formPanel.add(productLabel, gbc);

        gbc.gridx = 1;
        productDropdown = new JComboBox<>(appliances);
        productDropdown.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(productDropdown, gbc);


        customProductField = new JTextField();
        customProductField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        customProductField.setVisible(false);
        formPanel.add(customProductField, gbc);


        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel companyLabel = new JLabel("Company:");
        companyLabel.setFont(labelFont);
        formPanel.add(companyLabel, gbc);

        gbc.gridx = 1;
        companyField = new JTextField();
        companyField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(companyField, gbc);


        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel priceLabel = new JLabel("Price (₹):");
        priceLabel.setFont(labelFont);
        formPanel.add(priceLabel, gbc);

        gbc.gridx = 1;
        priceField = new JTextField();
        priceField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(priceField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        JLabel expiryLabel = new JLabel("Expiry Date (YYYY-MM-DD):");
        expiryLabel.setFont(labelFont);
        formPanel.add(expiryLabel, gbc);

        gbc.gridx = 1;
        expiryField = new JTextField();
        expiryField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(expiryField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15));
        buttonPanel.setBackground(new Color(220, 235, 255));

        addButton = new JButton("Add");
        cancelButton = new JButton("Cancel");

        styleButton(addButton, new Color(46, 204, 113));
        styleButton(cancelButton, new Color(231, 76, 60));

        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);


        categoryDropdown.addActionListener(e -> {
            String selectedCategory = (String) categoryDropdown.getSelectedItem();

            if ("Others".equals(selectedCategory)) {
                productDropdown.setVisible(false);
                customProductField.setVisible(true);
                customProductField.setText("");
            } else {
                productDropdown.setVisible(true);
                customProductField.setVisible(false);

                switch (selectedCategory) {
                    case "Home Appliances":
                        productDropdown.setModel(new DefaultComboBoxModel<>(appliances));
                        break;
                    case "Electronic Device":
                        productDropdown.setModel(new DefaultComboBoxModel<>(electronics));
                        break;
                    case "Hardware Equipments":
                        productDropdown.setModel(new DefaultComboBoxModel<>(hardware));
                        break;
                    case "Retail":
                        productDropdown.setModel(new DefaultComboBoxModel<>(retail));
                        break;
                }
            }

            formPanel.revalidate();
            formPanel.repaint();
        });


        addButton.addActionListener(e -> {
            try {
                String category = (String) categoryDropdown.getSelectedItem();
                String product;

                if ("Others".equals(category)) {
                    product = customProductField.getText().trim();
                    if (product.isEmpty())
                        throw new IllegalArgumentException("Please enter a product name.");
                } else {
                    product = (String) productDropdown.getSelectedItem();
                }

                String company = companyField.getText().trim();
                if (company.isEmpty())
                    throw new IllegalArgumentException("Company name cannot be empty!");

                double price = Double.parseDouble(priceField.getText().trim());
                if (price <= 0)
                    throw new IllegalArgumentException("Price must be positive!");

                LocalDate expiry = LocalDate.parse(expiryField.getText().trim());
                if (expiry.isBefore(LocalDate.now()))
                    throw new IllegalArgumentException("Expiry date cannot be in the past!");

                for (Warranty w : Main.warranties) {
                    if (w.productName.equalsIgnoreCase(product))
                        throw new IllegalArgumentException("Warranty for this product already exists!");
                }

                Warranty w = new Warranty(product, company, price, expiry);
                Main.warranties.add(w);


                DBConnection.addWarranty(w);

                JOptionPane.showMessageDialog(this,
                        "Warranty added successfully!\n(Saved to database)",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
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