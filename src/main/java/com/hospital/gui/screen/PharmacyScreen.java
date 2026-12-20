package com.hospital.gui.screen;
import com.hospital.gui.table.InventoryTableModel;
import com.hospital.service.InventoryService;
import javax.swing.*;
import java.awt.*;
public class PharmacyScreen extends ModulePanel {
    private final InventoryService service;
    private final InventoryTableModel model=new InventoryTableModel();
    public PharmacyScreen(InventoryService service){
        super("Pharmacy and Inventory","Review stock levels and reorder items at or below their threshold.");
        this.service=service;
        JTable table=new JTable(model);
        add(new JScrollPane(table),BorderLayout.SOUTH);
        JButton refresh=new JButton("Refresh inventory");
        refresh.addActionListener(e->model.setRows(service.getAllStock()));
        add(refresh,BorderLayout.EAST);model.setRows(service.getAllStock());
    }
}
