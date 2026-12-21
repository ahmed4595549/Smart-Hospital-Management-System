
package com.hospital.model.person;
import java.time.LocalDate;

public class Receptionist extends User {
    public Receptionist(String id, String fullName, String phone, String address, LocalDate dateOfBirth,
                        String username, String passwordHash, boolean active) {
        super(id, fullName, phone, address, dateOfBirth, username, passwordHash, active);
    }

    @Override
    public Role getRole() { return Role.RECEPTIONIST; }
}


