package com.hospital.gui.screen;
import javax.swing.*;
import java.awt.*;
abstract class ModulePanel extends JPanel {
    ModulePanel(String title,String subtitle){
        super(new BorderLayout(12,12));
        setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        JLabel heading=new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD,24f));
        add(heading,BorderLayout.NORTH);
        JLabel hint=new JLabel(subtitle);
        hint.setBorder(BorderFactory.createEmptyBorder(12,0,0,0));add(hint,BorderLayout.CENTER);
    }
}