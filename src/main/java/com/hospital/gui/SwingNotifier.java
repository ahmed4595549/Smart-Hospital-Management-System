// TEMP CONTRACT STUB (owned by Member 1). If Member 1 already pushed this file, delete this one and keep theirs.
package com.hospital.gui;

import javax.swing.JOptionPane;

public class SwingNotifier implements Notifier {
    @Override public void showSuccess(String message) {
        JOptionPane.showMessageDialog(null, message, "Done", JOptionPane.INFORMATION_MESSAGE);
    }
    @Override public void showWarning(String message) {
        JOptionPane.showMessageDialog(null, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }
    @Override public void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    @Override public boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(null, message, "Please confirm", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
