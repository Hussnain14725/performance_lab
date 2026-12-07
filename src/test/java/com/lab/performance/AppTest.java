package com.lab.performance;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AppTest {
    @Test
    public void testCalculateTotal() {
        long result = App.calculateTotal(Arrays.asList(10, 20, 30));
        assertEquals(60L, result);
    }

    @Test
    public void testEmptyOrders() {
        long result = App.calculateTotal(Collections.emptyList());
        assertEquals(0L, result);
    }

    @Test
    public void testDuplicateOrders() {
        long result = App.calculateTotal(Arrays.asList(10, 10, 20));
        assertEquals(40L, result);
    }

    @Test
    public void testLargeTotalDoesNotOverflow() {
        List<Integer> orders = new ArrayList<>();
        for (int i = 1; i <= 100_000; i++) {
            orders.add(i);
        }

        assertEquals(5_000_050_000L, App.calculateTotal(orders));
    }
}
