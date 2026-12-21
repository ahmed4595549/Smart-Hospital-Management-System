package com.hospital.gui.table;

import com.hospital.gui.Theme;
import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/** Colors the text of a status cell. The text is always shown too, so color is never the only signal. */
public class StatusCellRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                   boolean focus, int row, int column) {
        super.getTableCellRendererComponent(table, value, selected, focus, row, column);
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(Theme.fontBold());
        if (!selected) {
            setForeground(colorFor(String.valueOf(value)));
        }
        return this;
    }

    static Color colorFor(String status) {
        String s = status.toLowerCase();
        if (s.equals("active") || s.equals("completed") || s.equals("done")) return Theme.SUCCESS;
        if (s.equals("booked") || s.equals("waiting")) return Theme.INFO;
        if (s.equals("checked-in") || s.equals("called") || s.equals("in consultation") || s.equals("in-progress")) return Theme.WARNING;
        if (s.equals("cancelled") || s.equals("no-show") || s.equals("no show") || s.equals("inactive")) return Theme.DANGER;
        return Theme.TEXT;
    }
}
