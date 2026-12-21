package com.hospital.service;

import com.hospital.exception.UnauthorizedException;
import com.hospital.model.person.Administrator;
import com.hospital.model.person.Permission;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class SessionTest {
    @Test
    void logoutRevokesPermissions() throws Exception {
        Administrator admin = new Administrator("U1", "Admin", "01000000000", "Demo", LocalDate.of(1990, 1, 1), "admin", "hash", true);
        Session session = new Session(admin);
        session.require(Permission.MANAGE_USERS);
        session.invalidate();
        assertFalse(session.isValid());
        assertThrows(UnauthorizedException.class, () -> session.require(Permission.MANAGE_USERS));
    }

    @Test
    void inactiveUserLosesPermissions() {
        Administrator admin = new Administrator("U1", "Admin", "01000000000", "Demo", LocalDate.of(1990, 1, 1), "admin", "hash", true);
        Session session = new Session(admin);
        admin.deactivate();
        assertFalse(session.isValid());
        assertFalse(session.can(Permission.MANAGE_USERS));
    }
}
