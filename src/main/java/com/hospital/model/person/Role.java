package com.hospital.model.person;

import java.util.EnumSet;
import java.util.Set;

public enum Role {
    ADMINISTRATOR,
    RECEPTIONIST,
    DOCTOR,
    PHARMACIST,
    ACCOUNTANT;

    public Set<Permission> getPermissions() {
        switch (this) {
            case ADMINISTRATOR:
                return EnumSet.of(Permission.MANAGE_USERS, Permission.MANAGE_DEPARTMENTS,
                        Permission.MANAGE_DOCTORS, Permission.VIEW_DASHBOARD, Permission.VIEW_REPORTS);
            case RECEPTIONIST:
                return EnumSet.of(Permission.REGISTER_PATIENT, Permission.BOOK_APPOINTMENT,
                        Permission.MANAGE_QUEUE, Permission.VIEW_QUEUE,
                        Permission.VIEW_PATIENTS, Permission.VIEW_SCHEDULES);
            case DOCTOR:
                return EnumSet.of(Permission.VIEW_QUEUE, Permission.MANAGE_QUEUE,
                        Permission.CONSULT_PATIENT, Permission.PRESCRIBE, Permission.VIEW_SCHEDULES);
            case PHARMACIST:
                return EnumSet.of(Permission.DISPENSE_MEDICATION, Permission.MANAGE_INVENTORY);
            case ACCOUNTANT:
                return EnumSet.of(Permission.GENERATE_INVOICE, Permission.RECORD_PAYMENT,
                        Permission.VIEW_REPORTS);
            default:
                return EnumSet.noneOf(Permission.class);
        }
    }
}
