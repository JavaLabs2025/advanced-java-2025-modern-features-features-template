package org.lab.repository;

import org.lab.model.Entity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

public interface Repository<T extends Entity> {
    
    T save(T entity);
    
    Optional<T> findById(UUID id);
    
    List<T> findAll();
    
    List<T> findBy(Predicate<T> predicate);
    
    boolean deleteById(UUID id);
    
    boolean existsById(UUID id);
    
    long count();
}
