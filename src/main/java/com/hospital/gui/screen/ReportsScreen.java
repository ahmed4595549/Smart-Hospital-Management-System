package com.hospital.gui.screen;
import com.hospital.gui.table.ReportTableModel;
import com.hospital.service.report.*;
import javax.swing.*;
import java.awt.*;
public class ReportsScreen extends ModulePanel {
    private final ReportService service;
    private final ReportTableModel model=new ReportTableModel();
    public ReportsScreen(ReportService service){super("Reports","Choose a report to review current system information.");
        this.service=service;
        add(new JScrollPane(new JTable(model)),BorderLayout.SOUTH);
        JComboBox<String> names=new JComboBox<>(service.getReportNames().toArray(String[]::new));
        JButton run=new JButton("Run report");
        run.addActionListener(e->{try{model.setReport(service.run((String)names.getSelectedItem(),new ReportCriteria(null,null)));}
        catch(RuntimeException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Report error",JOptionPane.ERROR_MESSAGE);}});
        JPanel actions=new JPanel();
        actions.add(names);
        actions.add(run);
        add(actions,BorderLayout.EAST);}}
