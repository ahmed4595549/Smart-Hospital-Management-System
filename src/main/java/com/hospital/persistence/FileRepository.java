package com.hospital.persistence;

import com.hospital.exception.*;
import com.hospital.persistence.serializer.EntitySerializer;
import com.hospital.repository.Repository;
import java.util.*;

public abstract class FileRepository<T, ID> implements Repository<T, ID> {
    private final DataStore store;
    private final EntitySerializer<T> serializer;
    private final Map<ID, T> cache = new LinkedHashMap<>();

    protected FileRepository(DataStore store, EntitySerializer<T> serializer) {
        this.store = store;
        this.serializer = serializer;
    }

    protected abstract String collectionName();
    protected abstract String header();
    protected abstract ID getId(T entity);

    private void load() throws PersistenceException {
        cache.clear();
        List<String> lines = store.readAll(collectionName());
        if (lines.isEmpty()) return;
        if (!header().equals(lines.get(0))) throw new DataCorruptionException("Invalid header");
        for (int i = 1; i < lines.size(); i++) {
            T entity = serializer.deserialize(lines.get(i));
            ID id = getId(entity);
            if (cache.containsKey(id)) throw new DataCorruptionException("Duplicate ID");
            cache.put(id, entity);
        }
    }

    private void persist() throws PersistenceException {
        List<String> lines = new ArrayList<>();
        lines.add(header());
        for (T entity : cache.values()) lines.add(serializer.serialize(entity));
        store.writeAll(collectionName(), lines);
    }

    public void save(T entity) throws PersistenceException {
        load();
        cache.put(getId(entity), entity);
        persist();
    }

    public Optional<T> findById(ID id) throws PersistenceException {
        load();
        return Optional.ofNullable(cache.get(id));
    }

    public List<T> findAll() throws PersistenceException {
        load();
        return new ArrayList<>(cache.values());
    }

    public void delete(ID id) throws PersistenceException {
        load();
        cache.remove(id);
        persist();
    }

    public boolean exists(ID id) throws PersistenceException {
        return findById(id).isPresent();
    }
}
