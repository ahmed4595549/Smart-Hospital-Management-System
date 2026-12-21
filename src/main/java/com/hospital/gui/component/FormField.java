// TEMP CONTRACT STUB (owned by Member 1). If Member 1 already pushed this file, delete this one and keep theirs.
package com.hospital.gui.component;

import com.hospital.gui.Theme;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** A label above an input, with a small red error line below. The label is linked to the input (accessibility). */
public class FormField extends JPanel {
    private final JComponent input;
    private final JLabel error = new JLabel(" ");

    public FormField(String labelText, JComponent input) {
        this.input = input;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.fontSmall());
        label.setForeground(Theme.MUTED);
        label.setLabelFor(input);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.getAccessibleContext().setAccessibleName(labelText);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(30, input.getPreferredSize().height)));
        error.setFont(Theme.fontSmall());
        error.setForeground(Theme.DANGER);
        error.setAlignmentX(Component.LEFT_ALIGNMENT);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 0));
        add(label);
        add(input);
        add(error);
    }

    public JComponent getInput() { return input; }
    public void setError(String message) { error.setText(message == null || message.isEmpty() ? " " : message); }
    public void clearError() { error.setText(" "); }
}
