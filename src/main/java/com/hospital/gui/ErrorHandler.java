
package com.hospital.gui;

import com.hospital.exception.*;
import java.awt.Component;

public final class ErrorHandler {

    private final Notifier notifier;

    public ErrorHandler(Notifier notifier) {
        this.notifier = notifier;
    }

    public void handle(Exception exception) {
        handleWithNotifier(notifier, exception);
    }

    public static void handle(Component parent, Exception exception) {
        handleWithNotifier(new SwingNotifier(parent), exception);
    }

    public static void handleWithNotifier(Notifier notifier, Exception exception) {

        if (exception instanceof DataCorruptionException) {
            notifier.showError("Stored data is invalid. Please contact the administrator.");

        } else if (exception instanceof SaveFailedException) {
            notifier.showError("The changes could not be saved. Please try again.");

        } else if (exception instanceof PersistenceException) {
            notifier.showError("Stored data could not be accessed. Please contact the administrator.");

        } else if (exception instanceof UnauthorizedException) {
            notifier.showWarning("Your role is not allowed to perform this operation.");

        } else if (exception instanceof BusinessRuleException
                || exception instanceof InvalidDataException
                || exception instanceof EntityNotFoundException) {

            String message = exception.getMessage();

            if (message == null || message.isBlank()) {
                message = "Please check the requested operation and try again.";
            }

            notifier.showWarning(message);

        } else {
            notifier.showError("An unexpected error occurred. Please contact the administrator.");
        }
    }
}
