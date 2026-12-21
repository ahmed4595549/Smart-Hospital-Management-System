package com.hospital.repository;

import com.hospital.exception.PersistenceException;
import java.util.List;
import java.util.Optional;

public interface Repository<T, ID> {
    void save(T entity) throws PersistenceException;
    Optional<T> findById(ID id) throws PersistenceException;
    List<T> findAll() throws PersistenceException;
    void delete(ID id) throws PersistenceException;
    boolean exists(ID id) throws PersistenceException;
}
