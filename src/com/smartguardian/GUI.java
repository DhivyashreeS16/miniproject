package com.smartguardian;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class GUI extends JFrame {
    public GUI() {
        setTitle("Smart Subscription And Warranty Manager");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("SMART SUBSCRIPTION AND WARRANTY MANAGER", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(30, 144, 255));
        add(title, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(4, 2, 20, 20));
        JButton addSubBtn = new JButton("Add Subscription");
        JButton viewSubBtn = new JButton("View Subscriptions");
        JButton addWarBtn = new JButton("Add Warranty");
        JButton viewWarBtn = new JButton("View Warranties");
        JButton remindersBtn = new JButton("Upcoming Reminders");
        JButton showExpBtn = new JButton("Show Monthly Expenses");
        JButton exitBtn = new JButton("Exit");
        buttonPanel.add(addSubBtn);
        buttonPanel.add(viewSubBtn);
        buttonPanel.add(addWarBtn);
        buttonPanel.add(viewWarBtn);
        buttonPanel.add(remindersBtn);
        buttonPanel.add(showExpBtn);
        buttonPanel.add(exitBtn);

        add(buttonPanel, BorderLayout.CENTER);

        Main.subscriptions = DBConnection.loadSubscriptions();
        Main.warranties = DBConnection.loadWarranties();


        checkRemindersOnStartup();


        new UpcomingRemindersDialog(this);


        addSubBtn.addActionListener(e -> new AddSubscriptionDialog(this));
        addWarBtn.addActionListener(e -> new AddWarrantyDialog(this));
        remindersBtn.addActionListener(e -> new UpcomingRemindersDialog(this));

        viewSubBtn.addActionListener(e -> {
            if (Main.subscriptions.isEmpty())
                JOptionPane.showMessageDialog(this, "No subscriptions found!", "Info", JOptionPane.INFORMATION_MESSAGE);
            else {
                new ViewSubscriptionsDialog(this);
            }
        });

        viewWarBtn.addActionListener(e -> {
            if (Main.warranties.isEmpty())
                JOptionPane.showMessageDialog(this, "No warranties found!", "Info", JOptionPane.INFORMATION_MESSAGE);
            else {
                new ViewWarrantiesDialog(this);
            }
        });

        showExpBtn.addActionListener(e -> new ExpenseDialog(this));
        exitBtn.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    private void checkRemindersOnStartup() {
        LocalDate today = LocalDate.now();


        for (Subscription s : Main.subscriptions) {
            long daysLeft = ChronoUnit.DAYS.between(today, s.nextBillingDate);
            if (daysLeft <= 3 && daysLeft >= 0) {
                JOptionPane.showMessageDialog(this,
                        " Reminder: Subscription \"" + s.name + "\" is due in " + daysLeft + " day(s).",
                        "Upcoming Billing Alert",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }

        // Warranties expiring in ≤ 5 days
        for (Warranty w : Main.warranties) {
            long daysLeft = ChronoUnit.DAYS.between(today, w.expiryDate);
            if (daysLeft <= 5 && daysLeft >= 0) {
                JOptionPane.showMessageDialog(this,
                        " Reminder: Warranty \"" + w.productName + "\" expires in " + daysLeft + " day(s)!",
                        "Warranty Expiry Alert",
                        JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(GUI::new);
    }
}


