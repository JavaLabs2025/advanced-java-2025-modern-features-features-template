package org.lab.repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public abstract class InMemoryRepository<T> {
    protected final Map<Long, T> storage = new ConcurrentHashMap<>();
    protected final AtomicLong idGenerator = new AtomicLong(1);

    public T save(T entity) {
        try {
            var idField = entity.getClass().getDeclaredField("id");
            idField.setAccessible(true);
            Long id = (Long) idField.get(entity);

            if (id == null) {
                id = idGenerator.getAndIncrement();
                idField.set(entity, id);
            }

            storage.put(id, entity);
            return entity;
        } catch (Exception e) {
            throw new RuntimeException("Error saving entity", e);
        }
    }

    public T findById(Long id) {
        return storage.get(id);
    }

    public void deleteById(Long id) {
        storage.remove(id);
    }

    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }

    public Map<Long, T> findAll() {
        return new ConcurrentHashMap<>(storage);
    }
}
