package com.hospital.gui.screen;
import com.hospital.model.person.*;
import com.hospital.service.ConsultationService;
import javax.swing.*;
import java.awt.*;
public class ConsultationScreen extends ModulePanel {
    private final ConsultationService service;
    private final JTextField patientId=new JTextField(10),
            patientName=new JTextField(12),
            doctorId=new JTextField(10),
            doctorName=new JTextField(12);
    private final JTextArea output=new JTextArea(10,48);
    public ConsultationScreen(ConsultationService service){
        super("Consultation","Start a visit and record its findings through the clinical service.");
        this.service=service;
        JPanel form=new JPanel(new GridLayout(0,2,6,6));
        form.add(new JLabel("Patient ID"));
        form.add(patientId);
        form.add(new JLabel("Patient name"));
        form.add(patientName);
        form.add(new JLabel("Doctor ID"));
        form.add(doctorId);
        form.add(new JLabel("Doctor name"));
        form.add(doctorName);
        JButton start=new JButton("Start consultation");
        start.addActionListener(e->{try{var c=service.startConsultation(new Patient(patientId.getText().trim(),patientName.getText().trim()),new Doctor(doctorId.getText().trim(),doctorName.getText().trim(),java.math.BigDecimal.ZERO));
            output.append("Started consultation "+c.getId()+"\n");}catch(RuntimeException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Could not start",JOptionPane.ERROR_MESSAGE);}});
        form.add(start);add(form,BorderLayout.WEST);
        output.setEditable(false);add(new JScrollPane(output),BorderLayout.SOUTH);}}
