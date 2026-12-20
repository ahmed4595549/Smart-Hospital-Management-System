package com.hospital.gui.component;

import com.hospital.gui.Theme;
import java.awt.Color;
import javax.swing.*;

public class StatusBadge extends JLabel {
    public StatusBadge(String status) {
        this(status, Theme.NAVY);
    }

    public StatusBadge(String status, Color color) {
        setOpaque(true);
        setFont(Theme.fontBody());
        setHorizontalAlignment(SwingConstants.CENTER);
        setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        setStatus(status, color);
    }

    public void setStatus(String status, Color color) {
        setText(status);
        setForeground(Theme.WHITE);
        setBackground(color);
    }
}
