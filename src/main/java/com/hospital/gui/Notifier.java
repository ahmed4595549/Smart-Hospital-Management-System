// TEMP CONTRACT STUB (owned by Member 1). If Member 1 already pushed this file, delete this one and keep theirs.
package com.hospital.gui;

public interface Notifier {
    void showSuccess(String message);
    void showWarning(String message);
    void showError(String message);
    /** Asks a yes/no question. true = yes. */
    boolean confirm(String message);
}
