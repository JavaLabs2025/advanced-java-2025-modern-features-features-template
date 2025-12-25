package org.lab.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

import org.lab.exception.ProjectManagementException.EntityNotFoundException;
import org.lab.model.Entity;

public abstract class InMemoryRepository<T extends Entity> implements Repository<T> {

    protected final Map<UUID, T> storage = new ConcurrentHashMap<>();

    protected abstract String getEntityName();

    @Override
    public T save(T entity) {
        storage.put(entity.id(), entity);
        return entity;
    }

    @Override
    public Optional<T> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    public T getById(UUID id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(getEntityName(), id.toString()));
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
}
