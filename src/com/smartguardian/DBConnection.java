package com.smartguardian;

import java.sql.*;
import java.util.PriorityQueue;

public class DBConnection {


    private static final String URL = "jdbc:mysql://localhost:3306/smart_expense_manager";
    private static final String USER = "root";
    private static final String PASSWORD = "Dhivya@2007";


    public static Connection connect() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Database connected successfully!");
            return conn;
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            return null;
        }
    }


    public static void addSubscription(Subscription s) {
        String sql = "INSERT INTO subscriptions (name, cost, next_billing_date, category) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.name);
            ps.setDouble(2, s.cost);
            ps.setDate(3, java.sql.Date.valueOf(s.nextBillingDate));
            ps.setString(4, s.category);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error adding subscription: " + e.getMessage());
            e.printStackTrace();
        }
    }


    public static void addWarranty(Warranty w) {
        String sql = "INSERT INTO warranties (product_name, company, price, expiry_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, w.productName);
            ps.setString(2, w.company);
            ps.setDouble(3, w.price);
            ps.setDate(4, java.sql.Date.valueOf(w.expiryDate));
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println(" Error adding warranty: " + e.getMessage());
            e.printStackTrace();
        }
    }


    public static PriorityQueue<Subscription> loadSubscriptions() {
        PriorityQueue<Subscription> queue = new PriorityQueue<>();
        String sql = "SELECT * FROM subscriptions ORDER BY next_billing_date ASC";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                queue.add(new Subscription(
                        rs.getString("name"),
                        rs.getDouble("cost"),
                        rs.getDate("next_billing_date").toLocalDate(),
                        rs.getString("category")
                ));
            }

        } catch (SQLException e) {
            System.err.println(" Error loading subscriptions: " + e.getMessage());
            e.printStackTrace();
        }
        return queue;
    }

    public static PriorityQueue<Warranty> loadWarranties() {
        PriorityQueue<Warranty> queue = new PriorityQueue<>();
        String sql = "SELECT * FROM warranties ORDER BY expiry_date ASC";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                queue.add(new Warranty(
                        rs.getString("product_name"),
                        rs.getString("company"),
                        rs.getDouble("price"),
                        rs.getDate("expiry_date").toLocalDate()
                ));
            }

        } catch (SQLException e) {
            System.err.println(" Error loading warranties: " + e.getMessage());
            e.printStackTrace();
        }
        return queue;
    }

    public static double getMonthlyTotal(String table, int year, int month) {
        double total = 0;
        String dateColumn = table.equals("subscriptions") ? "next_billing_date" : "expiry_date";
        String valueColumn = table.equals("subscriptions") ? "cost" : "price";

        String sql = "SELECT SUM(" + valueColumn + ") AS total FROM " + table +
                " WHERE YEAR(" + dateColumn + ")=? AND MONTH(" + dateColumn + ")=?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, year);
            ps.setInt(2, month);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) total = rs.getDouble("total");

        } catch (SQLException e) {
            System.err.println("Error calculating monthly total: " + e.getMessage());
            e.printStackTrace();
        }

        return total;
    }

    public static void testConnection() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println(" MySQL connection working properly!");
        } catch (SQLException e) {
            System.err.println("MySQL connection test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
