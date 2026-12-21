package com.hospital.service;

import com.hospital.exception.HospitalException;
import com.hospital.exception.UnauthorizedException;
import com.hospital.model.person.User;
import com.hospital.repository.UserRepository;
import java.util.Optional;

public class AuthService {
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public AuthService(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    public Session login(String username, String rawPassword) throws HospitalException {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            throw new UnauthorizedException("Invalid username or password.");
        }

        Optional<User> found = userRepository.findByUsername(username.trim());
        if (found.isEmpty()) {
            throw new UnauthorizedException("Invalid username or password.");
        }

        User user = found.get();
        if (!user.isActive() || !passwordHasher.verify(rawPassword, user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid username or password.");
        }

        return new Session(user);
    }
}
