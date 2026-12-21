package com.hospital.validation;

import com.hospital.model.person.Patient;
import java.time.LocalDate;
import java.util.regex.Pattern;

/** Form-level checks for a patient. Business rules (duplicates) are checked by PatientService. */
public class PatientValidator implements Validator<Patient> {
    public static final String PHONE_MESSAGE = "The phone number must contain 11 digits and start with 01.";
    private static final Pattern PHONE = Pattern.compile("^01\\d{9}$");
    private static final LocalDate OLDEST_BIRTH_DATE = LocalDate.of(1900, 1, 1);

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE.matcher(phone).matches();
    }

    @Override
    public ValidationResult validate(Patient patient) {
        ValidationResult result = new ValidationResult();
        if (patient == null) {
            result.addError("Patient data is required.");
            return result;
        }
        if (isBlank(patient.getFullName())) {
            result.addError("The full name is required.");
        } else if (patient.getFullName().trim().length() > 100) {
            result.addError("The full name must not be longer than 100 characters.");
        }
        if (!isValidPhone(patient.getPhone())) {
            result.addError(PHONE_MESSAGE);
        }
        if (isBlank(patient.getAddress())) {
            result.addError("The address is required.");
        }
        LocalDate dob = patient.getDateOfBirth();
        if (dob == null) {
            result.addError("The date of birth is required.");
        } else if (dob.isAfter(LocalDate.now()) || dob.isBefore(OLDEST_BIRTH_DATE)) {
            result.addError("The date of birth is not valid.");
        }
        if (isBlank(patient.getEmergencyContactName())) {
            result.addError("The emergency contact name is required.");
        }
        if (!isValidPhone(patient.getEmergencyContactPhone())) {
            result.addError("The emergency contact phone must contain 11 digits and start with 01.");
        }
        return result;
    }

    private static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}