package com.hospital.persistence;

import com.hospital.exception.PersistenceException;

public interface IdGenerator {
    String nextId(String prefix) throws PersistenceException;
}
