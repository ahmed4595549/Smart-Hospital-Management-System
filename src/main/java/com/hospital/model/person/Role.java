// TEMP CONTRACT STUB (owned by Member 1). If Member 1 already pushed this file, delete this one and keep theirs.
package com.hospital.model.person;

import static com.hospital.model.person.Permission.*;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public enum Role {
    ADMINISTRATOR(MANAGE_USERS, MANAGE_DEPARTMENTS, MANAGE_DOCTORS, VIEW_PATIENTS, VIEW_SCHEDULES, VIEW_DASHBOARD, VIEW_REPORTS),
    RECEPTIONIST(REGISTER_PATIENT, VIEW_PATIENTS, BOOK_APPOINTMENT, VIEW_SCHEDULES, MANAGE_QUEUE, VIEW_QUEUE, VIEW_DASHBOARD),
    DOCTOR(VIEW_PATIENTS, VIEW_SCHEDULES, VIEW_QUEUE, CONSULT_PATIENT, PRESCRIBE, VIEW_DASHBOARD),
    PHARMACIST(VIEW_PATIENTS, DISPENSE_MEDICATION, MANAGE_INVENTORY, VIEW_DASHBOARD),
    ACCOUNTANT(VIEW_PATIENTS, GENERATE_INVOICE, RECORD_PAYMENT, VIEW_DASHBOARD, VIEW_REPORTS);

    private final Set<Permission> permissions;

    Role(Permission first, Permission... rest) {
        this.permissions = EnumSet.of(first, rest);
    }

    public Set<Permission> getPermissions() {
        return Collections.unmodifiableSet(permissions);
    }
}

