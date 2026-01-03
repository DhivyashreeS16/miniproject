package com.smartguardian;

import java.time.LocalDate;

public class Subscription implements Comparable<Subscription> {
    String name;
    double cost;
    LocalDate nextBillingDate;
    String category;

    public Subscription(String name, double cost, LocalDate nextBillingDate, String category) {
        this.name = name;
        this.cost = cost;
        this.nextBillingDate = nextBillingDate;
        this.category = category;
    }

    @Override
    public int compareTo(Subscription other) {
        return this.nextBillingDate.compareTo(other.nextBillingDate);
    }

    @Override
    public String toString() {
        return name + " | ₹" + cost + " | Next Bill: " + nextBillingDate + " | " + category;
    }
}