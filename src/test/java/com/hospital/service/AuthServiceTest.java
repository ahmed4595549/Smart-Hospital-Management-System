package com.hospital.service;

import com.hospital.exception.PersistenceException;
import com.hospital.exception.UnauthorizedException;
import com.hospital.model.person.Permission;
import com.hospital.model.person.Receptionist;
import com.hospital.model.person.Role;
import com.hospital.model.person.User;
import com.hospital.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {
    private User user;
    private AuthService auth;
    private TestRepository repository;

    @BeforeEach
    void setUp() {
        PasswordHasher hasher = new PasswordHasher();
        user = new Receptionist("U1", "Test User", "01000000000", "Test Address",
                LocalDate.of(2000, 1, 1), "reception", hasher.hash("test-password"), true);
        repository = new TestRepository(user);
        auth = new AuthService(repository, hasher);
    }

    @Test
    void validLogin() throws Exception {
        Session session = auth.login("reception", "test-password");
        assertSame(user, session.getUser());
        assertEquals(Role.RECEPTIONIST, session.getRole());
        assertNotNull(session.getLoginTime());
        assertTrue(session.can(Permission.REGISTER_PATIENT));
        session.require(Permission.REGISTER_PATIENT);
    }

    @Test
    void wrongPassword() {
        assertThrows(UnauthorizedException.class, () -> auth.login("reception", "wrong"));
    }

    @Test
    void unknownUser() {
        assertThrows(UnauthorizedException.class, () -> auth.login("unknown", "test-password"));
    }

    @Test
    void inactiveUser() {
        user.deactivate();
        assertThrows(UnauthorizedException.class, () -> auth.login("reception", "test-password"));
    }

    @Test
    void invalidInput() {
        assertThrows(UnauthorizedException.class, () -> auth.login(null, "test-password"));
        assertThrows(UnauthorizedException.class, () -> auth.login("reception", ""));
    }

    @Test
    void forbiddenPermission() throws Exception {
        Session session = auth.login("reception", "test-password");
        assertFalse(session.can(Permission.MANAGE_USERS));
        assertThrows(UnauthorizedException.class, () -> session.require(Permission.MANAGE_USERS));
        user.deactivate();
        assertFalse(session.can(Permission.REGISTER_PATIENT));
    }

    @Test
    void persistenceFailure() {
        repository.fail = true;
        assertThrows(PersistenceException.class, () -> auth.login("reception", "test-password"));
    }

    private static class TestRepository implements UserRepository {
        private User user;
        private boolean fail;

        TestRepository(User user) {
            this.user = user;
        }

        public Optional<User> findByUsername(String username) throws PersistenceException {
            if (fail) {
                throw new PersistenceException("Test storage failure");
            }
            if (user != null && user.getUsername().equals(username)) {
                return Optional.of(user);
            }
            return Optional.empty();
        }

        public void save(User user) { this.user = user; }
        public Optional<User> findById(String id) { return Optional.ofNullable(user); }
        public List<User> findAll() { return user == null ? List.of() : List.of(user); }
        public void delete(String id) { user = null; }
        public boolean exists(String id) { return user != null; }
    }
}
