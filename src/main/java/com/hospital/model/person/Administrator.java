package com.hospital.model.person;

import java.time.LocalDate;

public class Administrator extends User {
    public Administrator(String id, String fullName, String phone, String address, LocalDate dateOfBirth,
                         String username, String passwordHash, boolean active) {
        super(id, fullName, phone, address, dateOfBirth, username, passwordHash, active);
    }

    @Override
    public Role getRole() { return Role.ADMINISTRATOR; }
}
