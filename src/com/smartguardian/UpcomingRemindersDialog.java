package com.smartguardian;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.PriorityQueue;

public class UpcomingRemindersDialog extends JDialog {

    private JTextArea textArea;

    public UpcomingRemindersDialog(JFrame parent) {
        super(parent, "Upcoming Reminders", true);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(200, 220, 255)); // light blue background

        textArea = new JTextArea(15, 40);
        textArea.setEditable(false);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(textArea);
        add(scrollPane, BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        closeButton.setBackground(new Color(52, 73, 94));
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);

        closeButton.addActionListener(e -> dispose());

        loadUpcomingReminders();
        setPreferredSize(new Dimension(600, 400));
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }

    private void loadUpcomingReminders() {
        StringBuilder sb = new StringBuilder();
        LocalDate today = LocalDate.now();

        PriorityQueue<Subscription> subscriptions = DBConnection.loadSubscriptions();
        PriorityQueue<Warranty> warranties = DBConnection.loadWarranties();

        boolean found = false;

        sb.append("🔔 Upcoming Reminders (within 7 days)\n");
        sb.append("====================================\n\n");

        for (Subscription s : subscriptions) {
            long daysLeft = ChronoUnit.DAYS.between(today, s.nextBillingDate);
            if (daysLeft >= 0 && daysLeft <= 7) {
                found = true;
                sb.append("🟦 [Subscription] ").append(s.name)
                        .append("\n→ Due in ").append(daysLeft).append(" day(s)")
                        .append("\nCost: ₹").append(s.cost)
                        .append("\nDate: ").append(s.nextBillingDate)
                        .append("\nCategory: ").append(s.category)
                        .append("\n-----------------------------------\n");
            }
        }


        for (Warranty w : warranties) {
            long daysLeft = ChronoUnit.DAYS.between(today, w.expiryDate);
            if (daysLeft >= 0 && daysLeft <= 7) {
                found = true;
                sb.append("🟨 [Warranty] ").append(w.productName)
                        .append(" (" + w.company + ")")
                        .append("\n→ Expires in ").append(daysLeft).append(" day(s)")
                        .append("\nPrice: ₹").append(w.price)
                        .append("\nExpiry Date: ").append(w.expiryDate)
                        .append("\n-----------------------------------\n");
            }
        }

        if (!found)
            sb.append("✅ No upcoming renewals or expirations this week!");

        textArea.setText(sb.toString());
    }
}

