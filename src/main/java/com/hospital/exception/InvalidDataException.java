package com.hospital.exception;

import com.hospital.validation.ValidationResult;

public class InvalidDataException extends HospitalException {
    private static final long serialVersionUID = 1L;
    private final ValidationResult result;

    public InvalidDataException(String message) {
        super(message);
        this.result = new ValidationResult();
        this.result.addError(message);
    }

    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
        this.result = new ValidationResult();
        this.result.addError(message);
    }

    public InvalidDataException(ValidationResult result) {
        super(String.join("; ", result.getErrors()));
        this.result = new ValidationResult();
        for (String error : result.getErrors()) {
            this.result.addError(error);
        }
    }

    public ValidationResult getResult() {
        ValidationResult copy = new ValidationResult();
        for (String error : result.getErrors()) {
            copy.addError(error);
        }
        return copy;
    }
}
