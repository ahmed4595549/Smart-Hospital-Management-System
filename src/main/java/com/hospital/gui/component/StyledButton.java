// TEMP CONTRACT STUB (owned by Member 1). If Member 1 already pushed this file, delete this one and keep theirs.
package com.hospital.gui.component;

import com.hospital.gui.Theme;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JButton;

public class StyledButton extends JButton {
    public enum Kind { PRIMARY, SECONDARY, DANGER }

    private final Color normal;
    private final Color text;

    public StyledButton(String label, Kind kind) {
        super(label);
        switch (kind) {
            case PRIMARY: normal = Theme.TEAL; text = Color.WHITE; break;
            case DANGER: normal = Theme.DANGER; text = Color.WHITE; break;
            default: normal = new Color(0xE6ECF2); text = Theme.TEXT; break;
        }
        setFont(Theme.fontBold());
        setFocusPainted(false);
        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setOpaque(true);
        applyColors(true);
        setPreferredSize(new Dimension(getPreferredSize().width, 36));
        getAccessibleContext().setAccessibleName(label);
    }

    public static StyledButton primary(String label) { return new StyledButton(label, Kind.PRIMARY); }
    public static StyledButton secondary(String label) { return new StyledButton(label, Kind.SECONDARY); }
    public static StyledButton danger(String label) { return new StyledButton(label, Kind.DANGER); }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        applyColors(enabled);
    }

    private void applyColors(boolean enabled) {
        if (normal == null) {
            return;
        }
        setBackground(enabled ? normal : new Color(0xE9EDF1));
        setForeground(enabled ? text : new Color(0x9AA5B1));
    }
}
