package com.hospital.model.pharmacy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Inventory {
    private final Map<String, StockItem> stock = new HashMap<>();

    public synchronized StockItem addMedication(Medication m, int q, int r) {
        if (stock.containsKey(m.id())) throw new IllegalArgumentException("Medication already exists");
        var s = new StockItem(m, q, r);
        stock.put(m.id(), s);
        return s;
    }

    public synchronized StockItem findStock(Medication m) {
        return stock.get(m.id());
    }

    public synchronized int getAvailableQuantity(Medication m) {
        var s = stock.get(m.id());
        return s == null ? 0 : s.getQuantity();
    }

    public synchronized void addStock(Medication m, int q) {
        Objects.requireNonNull(stock.get(m.id()), "Unknown medication").add(q);
    }

    public synchronized void dispense(Medication m, int q) {
        Objects.requireNonNull(stock.get(m.id()), "Unknown medication").deduct(q);
    }

    public synchronized List<StockItem> getAllStock() {
        return List.copyOf(stock.values());
    }

    public synchronized List<StockItem> getLowStockItems() {
        return stock.values().stream().filter(s -> s.getStockStatus() != StockStatus.IN_STOCK).toList();
    }
}
