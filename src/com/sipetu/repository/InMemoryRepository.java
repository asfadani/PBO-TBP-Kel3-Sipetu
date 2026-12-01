package com.sipetu.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Implementasi generik Repository berbasis memori menggunakan LinkedHashMap
 * untuk menjaga urutan pemasukan data sekaligus pencarian O(1) berdasarkan ID.
 */
public class InMemoryRepository<T, ID> implements Repository<T, ID> {
    private final Map<ID, T> storage = new LinkedHashMap<>();
    private final Function<T, ID> idExtractor;

    public InMemoryRepository(Function<T, ID> idExtractor) {
        this.idExtractor = Objects.requireNonNull(idExtractor, "idExtractor tidak boleh null");
    }

    @Override
    public synchronized T save(T entity) {
        Objects.requireNonNull(entity, "Entitas tidak boleh null");
        ID id = Objects.requireNonNull(idExtractor.apply(entity), "ID entitas tidak boleh null");
        storage.put(id, entity);
        return entity;
    }

    @Override
    public synchronized Optional<T> findById(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public synchronized List<T> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public synchronized boolean deleteById(ID id) {
        if (id == null) {
            return false;
        }
        return storage.remove(id) != null;
    }

    public synchronized int count() {
        return storage.size();
    }
}
