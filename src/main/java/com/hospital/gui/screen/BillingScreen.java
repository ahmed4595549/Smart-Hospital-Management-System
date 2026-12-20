package com.hospital.gui.screen;
import com.hospital.gui.table.InvoiceTableModel;
import com.hospital.service.BillingService;
import javax.swing.*;
import java.awt.*;
public class BillingScreen extends ModulePanel {
    private final BillingService service;
    private final InvoiceTableModel model=new InvoiceTableModel();
    public BillingScreen(BillingService service){
        super("Billing","Review open invoices and current payment balances.");
        this.service=service;
        add(new JScrollPane(new JTable(model)),BorderLayout.SOUTH);
        JButton refresh=new JButton("Refresh invoices");
        refresh.addActionListener(e->model.setRows(service.getUnpaidInvoices()));
        add(refresh,BorderLayout.EAST);model.setRows(service.getUnpaidInvoices());
    }
}
