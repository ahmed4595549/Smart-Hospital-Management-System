package com.hospital.persistence;

import com.hospital.exception.PersistenceException;
import java.util.List;

public interface DataStore {
    List<String> readAll(String collection) throws PersistenceException;
    void writeAll(String collection, List<String> lines) throws PersistenceException;
    StoreSnapshot snapshot() throws PersistenceException;
    void restore(StoreSnapshot snapshot) throws PersistenceException;
}
