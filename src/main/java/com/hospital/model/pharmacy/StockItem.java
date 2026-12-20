package com.hospital.model.pharmacy;

import com.hospital.exception.InsufficientStockException;

public class StockItem {
    private final Medication medication;
    private int quantity, reorderLevel;

    public StockItem(Medication m, int q, int r) {
        if (q < 0 || r < 0) throw new IllegalArgumentException("Invalid stock");
        medication = m;
        quantity = q;
        reorderLevel = r;
    }

    public Medication getMedication() {
        return medication;
    }

    public synchronized void add(int n) {
        if (n <= 0) throw new IllegalArgumentException("Quantity must be positive");
        quantity += n;
    }

    public synchronized void deduct(int n) {
        if (n <= 0 || n > quantity)
            throw new InsufficientStockException("Only " + quantity + " available, " + n + " requested");
        quantity -= n;
    }

    public synchronized int getQuantity() {
        return quantity;
    }

    public synchronized StockStatus getStockStatus() {
        return quantity == 0 ? StockStatus.OUT_OF_STOCK : quantity <= reorderLevel ? StockStatus.LOW_STOCK : StockStatus.IN_STOCK;
    }

    public void setReorderLevel(int n) {
        if (n < 0) throw new IllegalArgumentException("Invalid reorder level");
        reorderLevel = n;
    }
}
