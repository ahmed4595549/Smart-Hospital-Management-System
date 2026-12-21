package com.hospital.repository;

import com.hospital.exception.PersistenceException;
import com.hospital.model.person.User;
import java.util.Optional;

public interface UserRepository extends Repository<User, String> {
    Optional<User> findByUsername(String username) throws PersistenceException;
}
