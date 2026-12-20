package com.hospital.persistence;

import com.hospital.exception.HospitalException;

public interface TransactionalAction<T> {
    T execute() throws HospitalException;
}
