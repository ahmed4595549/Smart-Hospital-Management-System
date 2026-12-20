package com.hospital.gui.table;
import com.hospital.model.billing.*;
import javax.swing.table.AbstractTableModel;
import java.util.*;
public class InvoiceTableModel extends AbstractTableModel {
    private final String[] columns={"Invoice ID","Subtotal","Discount","Total","Paid","Balance","Status"};
    private List<Invoice> rows=List.of();
    public void setRows(Collection<Invoice> data){rows=List.copyOf(data);fireTableDataChanged();}
    public int getRowCount(){return rows.size();}
    public int getColumnCount(){return columns.length;}
    public String getColumnName(int c){return columns[c];}
    public Object getValueAt(int r,int c){
        Invoice i=rows.get(r);
        return switch(c){
            case 0->i.getId();
            case 1->i.getSubtotal();
            case 2->i.getDiscountAmount();
            case 3->i.getTotal();
            case 4->i.getPaidAmount();
            case 5->i.getRemainingBalance();
            case 6->i.getStatus();
            default->throw new IndexOutOfBoundsException();
        };
    }
}
