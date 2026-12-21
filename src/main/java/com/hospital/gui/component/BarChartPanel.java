package com.hospital.gui.component;

import com.hospital.gui.Theme;
import java.awt.*;
import javax.swing.JPanel;

public class BarChartPanel extends JPanel {
    private String[] labels = new String[0];
    private int[] values = new int[0];

    public BarChartPanel() {
        setBackground(Theme.WHITE);
        setPreferredSize(new Dimension(440, 220));
        setFont(Theme.fontBody());
    }

    public BarChartPanel(String[] labels, int[] values) {
        this();
        setData(labels, values);
    }

    public void setData(String[] labels, int[] values) {
        if (labels == null || values == null || labels.length != values.length) {
            throw new IllegalArgumentException("Labels and values must have the same length.");
        }
        for (int i = 0; i < values.length; i++) {
            if (values[i] < 0 || labels[i] == null) {
                throw new IllegalArgumentException("Chart data is invalid.");
            }
        }
        this.labels = labels.clone();
        this.values = values.clone();
        repaint();
    }

    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setColor(Theme.MUTED);
            if (values.length == 0) {
                g.drawString("No data available", Theme.SPACING, 30);
                return;
            }
            int max = 1;
            for (int value : values) {
                max = Math.max(max, value);
            }
            int left = 24;
            int bottom = getHeight() - 30;
            int height = bottom - 24;
            int width = (getWidth() - 2 * left) / values.length;
            if (height <= 0 || width < 4) {
                return;
            }
            g.drawLine(left, bottom, getWidth() - left, bottom);
            for (int i = 0; i < values.length; i++) {
                int barHeight = (int) ((double) values[i] / max * height);
                int x = left + i * width + width / 4;
                int barWidth = Math.max(1, width / 2);
                g.setColor(Theme.TEAL);
                g.fillRect(x, bottom - barHeight, barWidth, barHeight);
                g.setColor(Theme.NAVY);
                drawCentered(g, String.valueOf(values[i]), x + barWidth / 2, bottom - barHeight - 4);
                drawCentered(g, labels[i], x + barWidth / 2, bottom + 18);
            }
        } finally {
            g.dispose();
        }
    }

    private void drawCentered(Graphics2D g, String text, int x, int y) {
        g.drawString(text, x - g.getFontMetrics().stringWidth(text) / 2, y);
    }
}
