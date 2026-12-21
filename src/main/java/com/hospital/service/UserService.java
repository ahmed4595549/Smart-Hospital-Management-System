
package com.hospital.service;

import com.hospital.exception.BusinessRuleException;
import com.hospital.exception.EntityNotFoundException;
import com.hospital.exception.HospitalException;
import com.hospital.exception.InvalidDataException;
import com.hospital.model.person.Role;
import com.hospital.model.person.User;
import com.hospital.persistence.IdGenerator;
import com.hospital.repository.UserRepository;
import com.hospital.validation.PatientValidator;
import com.hospital.validation.ValidationResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class UserService {
    public static final int MIN_PASSWORD_LENGTH = 6;

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final IdGenerator idGenerator;

    public UserService(UserRepository userRepository, PasswordHasher passwordHasher, IdGenerator idGenerator) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.idGenerator = idGenerator;
    }

    public synchronized void createUser(User user, String rawPassword) throws HospitalException {
        ValidationResult result = validateUser(user);
        validatePassword(rawPassword, result);
        if (!result.isValid()) {
            throw new InvalidDataException(result);
        }
        user.setUsername(user.getUsername().trim());
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new BusinessRuleException("This username is already used.");
        }
        user.setId(idGenerator.nextId(user.getRole() == Role.DOCTOR ? "D" : "U"));
        user.setPasswordHash(passwordHasher.hash(rawPassword));
        userRepository.save(user);
    }

    public synchronized void updateUser(User user) throws HospitalException {
        ValidationResult result = validateUser(user);
        if (!result.isValid()) {
            throw new InvalidDataException(result);
        }
        requireExisting(user);
        userRepository.save(user);
    }

    public synchronized void deactivateUser(User user) throws HospitalException {
        requireExisting(user);
        user.deactivate();
        userRepository.save(user);
    }

    public synchronized void resetPassword(User user, String rawPassword) throws HospitalException {
        ValidationResult result = new ValidationResult();
        validatePassword(rawPassword, result);
        if (!result.isValid()) {
            throw new InvalidDataException(result);
        }
        requireExisting(user);
        user.setPasswordHash(passwordHasher.hash(rawPassword));
        userRepository.save(user);
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>(userRepository.findAll());

        Collections.sort(users, new Comparator<User>() {
            @Override
            public int compare(User a, User b) {
                return String.CASE_INSENSITIVE_ORDER.compare(a.getFullName(), b.getFullName());
            }
        });

        return users;
    }

    private void requireExisting(User user) throws EntityNotFoundException {
        if (user == null || user.getId() == null || !userRepository.exists(user.getId())) {
            throw new EntityNotFoundException("The user was not found.");
        }
    }

    private ValidationResult validateUser(User user) {
        ValidationResult result = new ValidationResult();
        if (user == null) {
            result.addError("User data is required.");
            return result;
        }
        if (user.getFullName() == null || user.getFullName().trim().isEmpty()) {
            result.addError("The full name is required.");
        }
        if (user.getUsername() == null || user.getUsername().trim().length() < 3
                || user.getUsername().contains(" ")) {
            result.addError("The username must have at least 3 characters and no spaces.");
        }
        if (!PatientValidator.isValidPhone(user.getPhone())) {
            result.addError("The phone number must contain 11 digits and start with 01.");
        }
        return result;
    }

    private void validatePassword(String rawPassword, ValidationResult result) {
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD_LENGTH) {
            result.addError("The password must have at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
    }
}
