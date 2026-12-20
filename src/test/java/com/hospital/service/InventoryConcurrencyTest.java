package com.hospital.service;

import com.hospital.exception.InsufficientStockException;
import com.hospital.model.pharmacy.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class InventoryConcurrencyTest {
    @Test void concurrentDispensesNeverMakeStockNegative() throws Exception {
        Inventory inventory = new Inventory();
        Medication medication = new Medication("M1", "Medicine", "General", BigDecimal.ONE);
        inventory.addMedication(medication, 1, 0);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger();
        Callable<Void> task = () -> { start.await(); try { inventory.dispense(medication, 1); successes.incrementAndGet(); } catch (InsufficientStockException expected) { } return null; };
        Future<Void> first = pool.submit(task), second = pool.submit(task);
        start.countDown(); first.get(); second.get(); pool.shutdown();
        assertEquals(1, successes.get());
        assertEquals(0, inventory.getAvailableQuantity(medication));
    }
}
