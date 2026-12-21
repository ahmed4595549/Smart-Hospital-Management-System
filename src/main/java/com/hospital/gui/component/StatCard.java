package com.hospital.gui.component;

import com.hospital.gui.Theme;
import javax.swing.*;
import java.awt.BorderLayout;

public class StatCard extends JPanel {
    private final JLabel valueLabel;

    public StatCard(String title, String value) {
        setLayout(new BorderLayout(0, Theme.SPACING));
        setBackground(Theme.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(Theme.SPACING, Theme.SPACING, Theme.SPACING, Theme.SPACING)));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.fontBody());
        titleLabel.setForeground(Theme.MUTED);
        valueLabel = new JLabel(value);
        valueLabel.setFont(Theme.fontTitle());
        valueLabel.setForeground(Theme.NAVY);
        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public String getValue() {
        return valueLabel.getText();
    }
}
