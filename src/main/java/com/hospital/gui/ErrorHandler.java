// TEMP CONTRACT STUB (owned by Member 1). If Member 1 already pushed this file, delete this one and keep theirs.
package com.hospital.gui;

import com.hospital.exception.HospitalException;
import com.hospital.exception.PersistenceException;
import java.awt.Component;
import java.util.logging.Level;
import java.util.logging.Logger;

/** The single place that turns an exception into a message for the user. No business rules here. */
public class ErrorHandler {
    private static final Logger LOG = Logger.getLogger(ErrorHandler.class.getName());
    private final Notifier notifier;

    public ErrorHandler(Notifier notifier) {
        this.notifier = notifier;
    }

    public void handle(Component parent, Exception exception) {
        if (exception instanceof PersistenceException) {
            LOG.log(Level.SEVERE, "Storage problem", exception);
            notifier.showError(exception.getMessage());
        } else if (exception instanceof HospitalException) {
            notifier.showWarning(exception.getMessage());
        } else {
            LOG.log(Level.SEVERE, "Unexpected error", exception);
            notifier.showError("Something went wrong. Please try again.");
        }
    }
}
