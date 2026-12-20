package com.hospital.persistence;

import com.hospital.exception.HospitalException;

public class TransactionManager {
    private final DataStore store;

    public TransactionManager(DataStore store) {
        this.store = store;
    }

    public <T> T execute(TransactionalAction<T> action) throws HospitalException {
        if (!(store instanceof FileDataStore)) throw new IllegalStateException("Staged file store required");
        FileDataStore files = (FileDataStore) store;
        files.begin();
        try {
            T result = action.execute();
            files.finish();
            return result;
        } catch (HospitalException | RuntimeException e) {
            files.cancel();
            throw e;
        }
    }
}
