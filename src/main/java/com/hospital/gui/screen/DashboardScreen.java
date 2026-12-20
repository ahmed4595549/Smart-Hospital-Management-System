package com.hospital.gui.screen;
import com.hospital.service.*;
import javax.swing.*;
import java.awt.*;
import java.time.*;
public class DashboardScreen extends ModulePanel {
    private final DashboardService service;
    private final JLabel metrics=new JLabel();
    public DashboardScreen(DashboardService service){
        super("Hospital Dashboard","Live summary of patients and collected revenue.");
        this.service=service;
        metrics.setFont(metrics.getFont().deriveFont(16f));
        add(metrics,BorderLayout.CENTER);
        JButton refresh=new JButton("Refresh");
        refresh.addActionListener(e->refresh());
        add(refresh,BorderLayout.SOUTH);refresh();}
    public void refresh(){
        DashboardSummary s=service.getSummary(LocalDate.now());
        metrics.setText("Patients: "+s.registeredPatients()+"     Revenue today: "+s.revenueToday()+"     Appointments/queue/consultations update when connected to the shared modules.");
    }
}
