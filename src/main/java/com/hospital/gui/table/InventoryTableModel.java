package com.hospital.gui.table;
import com.hospital.model.pharmacy.StockItem;
import javax.swing.table.AbstractTableModel;
import java.util.*;
public class InventoryTableModel extends AbstractTableModel {
    private final String[] columns={"Medication ID","Medication","Quantity","Status"};
    private List<StockItem> rows=List.of();
    public void setRows(Collection<StockItem> items){rows=List.copyOf(items);fireTableDataChanged();}
    public int getRowCount(){return rows.size();}
    public int getColumnCount(){return columns.length;}
    public String getColumnName(int c){return columns[c];}
    public Object getValueAt(int r,int c){StockItem s=rows.get(r);return switch(c){case 0->s.getMedication().id();case 1->s.getMedication().name();case 2->s.getQuantity();case 3->s.getStockStatus();default->throw new IndexOutOfBoundsException();};} }
