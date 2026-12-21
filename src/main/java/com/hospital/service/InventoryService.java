package com.hospital.service;

import com.hospital.model.pharmacy.*;

import java.math.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class InventoryService {
    private final Inventory inventory;
    private final List<Consumer<InventoryEvent>> observers = new CopyOnWriteArrayList<>();

    public InventoryService(Inventory inventory) {
        this.inventory = Objects.requireNonNull(inventory);
    }

    public Medication addMedication(String id, String name, String category, BigDecimal price, int initialQty, int reorderLevel) {
        Medication m = new Medication(id, name, category, price);
        StockItem s = inventory.addMedication(m, initialQty, reorderLevel);
        publish(new InventoryEvent(InventoryEventType.STOCK_ADDED, s));
        return m;
    }

    public void addStock(Medication m, int q) {
        inventory.addStock(m, q);
        publish(new InventoryEvent(InventoryEventType.STOCK_ADDED, inventory.findStock(m)));
    }

    public void setReorderLevel(Medication m, int level) {
        var s = Objects.requireNonNull(inventory.findStock(m), "Unknown medication");
        s.setReorderLevel(level);
        publishStatus(s);
    }

    public List<StockItem> getAllStock() {
        return inventory.getAllStock();
    }

    public List<StockItem> getLowStockItems() {
        return inventory.getLowStockItems();
    }

    public void addObserver(Consumer<InventoryEvent> observer) {
        observers.add(Objects.requireNonNull(observer));
    }

    private void publishStatus(StockItem s) {
        if (s.getStockStatus() == StockStatus.OUT_OF_STOCK)
            publish(new InventoryEvent(InventoryEventType.OUT_OF_STOCK, s));
        else if (s.getStockStatus() == StockStatus.LOW_STOCK)
            publish(new InventoryEvent(InventoryEventType.LOW_STOCK, s));
    }

    private void publish(InventoryEvent e) {
        observers.forEach(o -> o.accept(e));
    }
}
