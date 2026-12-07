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
        performCPUTask();
        performMemoryTask();
        performOptimizedMemoryTask();
    }

    public static long calculateTotal(List<Integer> orders) {
        long total = 0;
        for (Integer order : orders) {
            total += order;
        }
        return total;
    }

    public static void performCPUTask() {
        long startTime = System.nanoTime();
        long result = 0;
        for (int i = 0; i < 100_000_000; i++) {
            result += i * 2L;
        }
        long elapsedTime = System.nanoTime() - startTime;

        System.out.println("Result: " + result);
        System.out.println("CPU Execution Time: " + elapsedTime / 1_000_000.0 + " ms");
    }

    public static void performMemoryTask() {
        List<String> records = new ArrayList<>();
        for (int i = 0; i < 1_000_000; i++) {
            records.add("Customer Record " + i + " - Order Processing Information");
        }
        System.out.println("Total Records: " + records.size());
    }

    public static void performOptimizedMemoryTask() {
        int totalRecords = 1_000_000;
        for (int i = 0; i < totalRecords; i++) {
            String record = "Customer Record " + i;
        }
        System.out.println("Processed Records: " + totalRecords);
    }
}
