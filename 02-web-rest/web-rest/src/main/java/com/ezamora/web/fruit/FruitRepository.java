package com.ezamora.web.fruit;

import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

/** En memoria a propósito: el foco aquí es la capa web. La persistencia real está en 03-data. */
@Repository
public class FruitRepository {
    private final ConcurrentHashMap<Long, Fruit> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong();

    public Collection<Fruit> findAll() { return store.values(); }
    public Optional<Fruit> findById(Long id) { return Optional.ofNullable(store.get(id)); }

    public Fruit save(Fruit f) {
        Long id = f.id() != null ? f.id() : seq.incrementAndGet();
        Fruit saved = f.withId(id);
        store.put(id, saved);
        return saved;
    }

    public boolean deleteById(Long id) { return store.remove(id) != null; }
}
