package com.hospital.persistence.serializer;

import com.hospital.exception.DataCorruptionException;

public interface EntitySerializer<T> {
    String serialize(T entity);
    T deserialize(String line) throws DataCorruptionException;
}
