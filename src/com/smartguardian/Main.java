package com.smartguardian;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.InputMismatchException;
import java.util.PriorityQueue;
import java.util.Scanner;

public class Main {

    static PriorityQueue<Subscription> subscriptions = new PriorityQueue<>();
    static PriorityQueue<Warranty> warranties = new PriorityQueue<>();
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        subscriptions = DBConnection.loadSubscriptions();
        warranties = DBConnection.loadWarranties();

        boolean running = true;

        while (running) {
            System.out.println("\n=== SMART SUBSCRIPTION AND WARRANTY MANAGER ===");
            System.out.println("1. Add Subscription");
            System.out.println("2. View Subscriptions");
            System.out.println("3. Add Warranty");
            System.out.println("4. View Warranties");
            System.out.println("5. Show Expenses for a Particular Month");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1 -> addSubscription();
                    case 2 -> viewSubscriptions();
                    case 3 -> addWarranty();
                    case 4 -> viewWarranties();
                    case 5 -> showExpensesForMonth();
                    case 0 -> {
                        running = false;
                        System.out.println(" Exiting... Goodbye!");
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }

            } catch (InputMismatchException e) {
                System.out.println(" Invalid input! Please enter only numbers for menu options.");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }

        scanner.close();
    }


    private static void addSubscription() {
        try {
            System.out.print("Enter subscription name: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) throw new IllegalArgumentException("Name cannot be empty.");

            // Check for duplicates
            for (Subscription s : subscriptions) {
                if (s.name.equalsIgnoreCase(name)) {
                    System.out.println("Subscription with this name already exists!");
                    return;
                }
            }

            double cost = readPositiveDouble("Enter cost (₹): ");
            LocalDate nextBillingDate = readValidFutureDate("Enter next billing date (YYYY-MM-DD): ");
            System.out.print("Enter category: ");
            String category = scanner.nextLine().trim();
            if (category.isEmpty()) throw new IllegalArgumentException("Category cannot be empty.");

            Subscription s = new Subscription(name, cost, nextBillingDate, category);
            subscriptions.add(s);


            DBConnection.addSubscription(s);

            System.out.println("Subscription added successfully and saved to database!");

        } catch (IllegalArgumentException e) {
            System.out.println(" " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected error while adding subscription: " + e.getMessage());
        }
    }

    private static void viewSubscriptions() {

        subscriptions = DBConnection.loadSubscriptions();

        if (subscriptions.isEmpty()) {
            System.out.println(" No subscriptions found. Add one using option 1!");
            return;
        }

        System.out.println("\n--- Subscriptions ---");
        for (Subscription s : subscriptions) System.out.println(s);
    }
    private static void addWarranty() {
        try {
            System.out.print("Enter product name: ");
            String productName = scanner.nextLine().trim();
            if (productName.isEmpty()) throw new IllegalArgumentException("Product name cannot be empty.");

            for (Warranty w : warranties) {
                if (w.productName.equalsIgnoreCase(productName)) {
                    System.out.println("Warranty for this product already exists!");
                    return;
                }
            }

            System.out.print("Enter company: ");
            String company = scanner.nextLine().trim();
            if (company.isEmpty()) throw new IllegalArgumentException("Company cannot be empty.");

            double price = readPositiveDouble("Enter price (₹): ");
            LocalDate expiryDate = readValidFutureDate("Enter expiry date (YYYY-MM-DD): ");

            Warranty w = new Warranty(productName, company, price, expiryDate);
            warranties.add(w);

            DBConnection.addWarranty(w);

            System.out.println("Warranty added successfully and saved to database!");

        } catch (IllegalArgumentException e) {
            System.out.println(" " + e.getMessage());
        } catch (Exception e) {
            System.out.println(" Unexpected error while adding warranty: " + e.getMessage());
        }
    }

    private static void viewWarranties() {

        warranties = DBConnection.loadWarranties();

        if (warranties.isEmpty()) {
            System.out.println(" No warranties found. Add one using option 3!");
            return;
        }

        System.out.println("\n--- Warranties ---");
        for (Warranty w : warranties) System.out.println(w);
    }


    private static void showExpensesForMonth() {
        try {
            int year = readIntInRange("Enter year (YYYY): ", 2000, 2100);
            int month = readIntInRange("Enter month (1-12): ", 1, 12);
            double subTotal = DBConnection.getMonthlyTotal("subscriptions", year, month);
            double warTotal = DBConnection.getMonthlyTotal("warranties", year, month);

            System.out.println("\nExpenses for " + year + "-" + String.format("%02d", month));

            if (subTotal == 0 && warTotal == 0) {
                System.out.println(" No expenses found for this month.");
                return;
            }

            System.out.println(" Total Subscription Expenses: ₹" + subTotal);
            System.out.println(" Total Warranty Expenses: ₹" + warTotal);
            System.out.println(" Grand Total: ₹" + (subTotal + warTotal));

        } catch (Exception e) {
            System.out.println("Error while calculating expenses: " + e.getMessage());
        }
    }

    private static double readPositiveDouble(String message) {
        while (true) {
            try {
                System.out.print(message);
                double value = scanner.nextDouble();
                scanner.nextLine();
                if (value <= 0) throw new IllegalArgumentException("Value must be positive.");
                return value;
            } catch (InputMismatchException e) {
                System.out.println(" Please enter a valid number.");
                scanner.nextLine();
            } catch (IllegalArgumentException e) {
                System.out.println(" " + e.getMessage());
            }
        }
    }

    private static int readIntInRange(String message, int min, int max) {
        while (true) {
            try {
                System.out.print(message);
                int value = scanner.nextInt();
                scanner.nextLine();
                if (value < min || value > max)
                    throw new IllegalArgumentException("Please enter between " + min + " and " + max);
                return value;
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid integer.");
                scanner.nextLine();
            } catch (IllegalArgumentException e) {
                System.out.println(" " + e.getMessage());
            }
        }
    }

    private static LocalDate readValidFutureDate(String message) {
        while (true) {
            try {
                System.out.print(message);
                LocalDate date = LocalDate.parse(scanner.nextLine());
                if (date.isBefore(LocalDate.now()))
                    throw new IllegalArgumentException("Date cannot be in the past.");
                return date;
            } catch (DateTimeParseException e) {
                System.out.println(" Invalid date format.");
            } catch (IllegalArgumentException e) {
                System.out.println(" " + e.getMessage());
            }
        }
    }
}