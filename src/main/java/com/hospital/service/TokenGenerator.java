package com.hospital.service;

import com.hospital.exception.HospitalException;
import com.hospital.persistence.IdGenerator;

//Q-0001
public class TokenGenerator {
    private final IdGenerator idGenerator;

    public TokenGenerator(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    public String nextToken() throws HospitalException {
        return idGenerator.nextId("Q");
    }
}
