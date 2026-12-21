package com.hospital.gui.component;

import com.hospital.gui.Theme;
import java.awt.Graphics;
import javax.swing.JTable;
import javax.swing.table.TableModel;

/** A table that paints a message when it has no rows (agreement: every table needs an empty state). */
public class EmptyStateTable extends JTable {
    private String emptyMessage;

    public EmptyStateTable(TableModel model, String emptyMessage) {
        super(model);
        this.emptyMessage = emptyMessage;
    }

    public void setEmptyMessage(String message) {
        this.emptyMessage = message;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getRowCount() == 0) {
            g.setFont(Theme.fontBody());
            g.setColor(Theme.MUTED);
            int w = g.getFontMetrics().stringWidth(emptyMessage);
            g.drawString(emptyMessage, Math.max(10, (getWidth() - w) / 2), 60);
        }
    }
}
