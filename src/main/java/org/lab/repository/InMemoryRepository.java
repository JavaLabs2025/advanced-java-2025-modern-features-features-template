package org.lab.repository;

import org.lab.model.Entity;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

public class InMemoryRepository<T extends Entity> implements Repository<T> {
    
    protected final Map<UUID, T> storage = new ConcurrentHashMap<>();
    
    @Override
    public T save(T entity) {
        storage.put(entity.id(), entity);
        return entity;
    }
    
    @Override
    public Optional<T> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }
    
    @Override
    public List<T> findAll() {
        return List.copyOf(storage.values());
    }
    
    @Override
    public List<T> findBy(Predicate<T> predicate) {
        return storage.values().stream()
            .filter(predicate)
            .toList();
    }
    
    @Override
    public boolean deleteById(UUID id) {
        return storage.remove(id) != null;
    }
    
    @Override
    public boolean existsById(UUID id) {
        return storage.containsKey(id);
    }
    
    @Override
    public long count() {
        return storage.size();
    }
    
    public Optional<T> update(UUID id, Function<T, T> updater) {
        return findById(id)
            .map(entity -> {
                T updated = updater.apply(entity);
                storage.put(id, updated);
                return updated;
            });
    }
    
    public void clear() {
        storage.clear();
    }
}
