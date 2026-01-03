package com.smartguardian;
import java.time.LocalDate;

public class Warranty implements Comparable<Warranty> {
    String productName;
    String company;
    double price;
    LocalDate expiryDate;

    public Warranty(String productName, String company, double price, LocalDate expiryDate) {
        this.productName = productName;
        this.company = company;
        this.price = price;
        this.expiryDate = expiryDate;
    }

    @Override
    public int compareTo(Warranty other) {
        return this.expiryDate.compareTo(other.expiryDate);
    }

    @Override
    public String toString() {
        return productName + " (" + company + ") | ₹" + price + " | Expires: " + expiryDate;
    }
}