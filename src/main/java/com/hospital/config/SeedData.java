package com.hospital.config;

import com.hospital.exception.HospitalException;
import com.hospital.exception.InvalidDataException;
import com.hospital.model.person.Administrator;
import com.hospital.persistence.IdGenerator;
import com.hospital.persistence.TransactionManager;
import com.hospital.repository.UserRepository;
import com.hospital.service.PasswordHasher;
import java.time.LocalDate;

public class SeedData {
    private final UserRepository users;
    private final IdGenerator ids;
    private final PasswordHasher hasher;
    private final TransactionManager transactions;

    public SeedData(UserRepository users, IdGenerator ids, PasswordHasher hasher,
                    TransactionManager transactions) {
        this.users = users;
        this.ids = ids;
        this.hasher = hasher;
        this.transactions = transactions;
    }

    public void seedIfFirstRun(String password) throws HospitalException {
        if (!users.findAll().isEmpty()) {
            return;
        }
        if (password == null || password.length() < 12 || password.isBlank()) {
            throw new InvalidDataException("Initial administrator password must contain at least 12 characters.");
        }
        transactions.execute(() -> {
            if (users.findAll().isEmpty()) {
                Administrator admin = new Administrator(ids.nextId("U"), "Demo Administrator",
                        "01000000000", "Demo address", LocalDate.of(1990, 1, 1),
                        "admin", hasher.hash(password), true);
                users.save(admin);
            }
            return null;
        });
    }
}
