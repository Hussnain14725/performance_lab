package com.lab.performance;

import java.util.ArrayList;
import java.util.List;

public class App {
    public static void main(String[] args) {
        List<Integer> orders = new ArrayList<>();
        for (int i = 1; i <= 100_000; i++) {
            orders.add(i);
        }

        long total = calculateTotal(orders);
        System.out.println("Total Orders: " + orders.size());
        System.out.println("Sum of Order IDs: " + total);
    }

    public static long calculateTotal(List<Integer> orders) {
        long total = 0;
        for (Integer order : orders) {
            total += order;
        }
        return total;
    }
}
