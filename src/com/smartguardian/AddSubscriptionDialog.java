package com.smartguardian;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class AddSubscriptionDialog extends JDialog {

    private JComboBox<String> categoryDropdown;
    private JComboBox<String> subscriptionDropdown;
    private JTextField customNameField, costField, dateField;
    private JButton addButton, cancelButton;

    public AddSubscriptionDialog(JFrame parent) {
        super(parent, "Add Subscription", true);
        setLayout(new BorderLayout(15, 15));
        setPreferredSize(parent.getSize());

        String[] categories = {"Entertainment", "Software", "Retail", "Education", "Others"};
        categoryDropdown = new JComboBox<>(categories);


        String[] entertainmentSubs = {"Netflix", "Amazon Prime", "Disney+", "Spotify", "YouTube Premium"};
        String[] softwareSubs = {"Microsoft 365", "Adobe Creative Cloud", "GitHub Pro", "JetBrains IDE"};
        String[] retailSubs = {"Amazon Prime Shopping", "Flipkart Plus", "BigBasket Smart", "Swiggy One"};
        String[] educationSubs = {"Coursera", "Udemy", "LinkedIn Learning", "Skillshare"};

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
        JLabel subNameLabel = new JLabel("Subscription Name:");
        subNameLabel.setFont(labelFont);
        formPanel.add(subNameLabel, gbc);

        gbc.gridx = 1;
        subscriptionDropdown = new JComboBox<>(entertainmentSubs);
        subscriptionDropdown.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(subscriptionDropdown, gbc);


        customNameField = new JTextField();
        customNameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        customNameField.setVisible(false);
        formPanel.add(customNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel costLabel = new JLabel("Cost (₹):");
        costLabel.setFont(labelFont);
        formPanel.add(costLabel, gbc);

        gbc.gridx = 1;
        costField = new JTextField();
        costField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(costField, gbc);


        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel dateLabel = new JLabel("Next Billing Date (YYYY-MM-DD):");
        dateLabel.setFont(labelFont);
        formPanel.add(dateLabel, gbc);

        gbc.gridx = 1;
        dateField = new JTextField();
        dateField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(dateField, gbc);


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

                subscriptionDropdown.setVisible(false);
                customNameField.setVisible(true);
                customNameField.setText("");
            } else {

                subscriptionDropdown.setVisible(true);
                customNameField.setVisible(false);

                switch (selectedCategory) {
                    case "Entertainment":
                        subscriptionDropdown.setModel(new DefaultComboBoxModel<>(entertainmentSubs));
                        break;
                    case "Software":
                        subscriptionDropdown.setModel(new DefaultComboBoxModel<>(softwareSubs));
                        break;
                    case "Retail":
                        subscriptionDropdown.setModel(new DefaultComboBoxModel<>(retailSubs));
                        break;
                    case "Education":
                        subscriptionDropdown.setModel(new DefaultComboBoxModel<>(educationSubs));
                        break;
                }
            }

            formPanel.revalidate();
            formPanel.repaint();
        });


        addButton.addActionListener(e -> {
            try {
                String category = (String) categoryDropdown.getSelectedItem();
                String name;

                if ("Others".equals(category)) {
                    name = customNameField.getText().trim();
                    if (name.isEmpty())
                        throw new IllegalArgumentException("Please enter a subscription name.");
                } else {
                    name = (String) subscriptionDropdown.getSelectedItem();
                }

                double cost = Double.parseDouble(costField.getText().trim());
                if (cost <= 0) throw new IllegalArgumentException("Cost must be positive!");

                LocalDate nextDate = LocalDate.parse(dateField.getText().trim());
                if (nextDate.isBefore(LocalDate.now()))
                    throw new IllegalArgumentException("Date cannot be in the past!");

                Subscription s = new Subscription(name, cost, nextDate, category);
                Main.subscriptions.add(s);


                DBConnection.addSubscription(s);

                JOptionPane.showMessageDialog(this,
                        "Subscription added successfully!\n(Saved to database)",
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
