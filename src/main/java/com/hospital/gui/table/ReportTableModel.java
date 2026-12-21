package com.hospital.gui.table;
import com.hospital.service.report.ReportResult;
import javax.swing.table.AbstractTableModel;
import java.util.*;
public class ReportTableModel extends AbstractTableModel {
    private List<String> columns=List.of();
    private List<List<String>> rows=List.of();
    public void setReport(ReportResult report){columns=report.columns();rows=report.rows();fireTableStructureChanged();}
    public int getRowCount(){return rows.size();}
    public int getColumnCount(){return columns.size();}
    public String getColumnName(int c){return columns.get(c);}
    public Object getValueAt(int r,int c){return rows.get(r).get(c);}}
