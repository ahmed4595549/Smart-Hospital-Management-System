package com.hospital.gui;

public interface Notifier {
    void showSuccess(String message);
    void showWarning(String message);
    void showError(String message);
    boolean confirm(String message);
}
