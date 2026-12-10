package com.ezamora.core.clientes;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/** Implementación en memoria; en 03-data sería un repositorio JPA y el servicio no cambiaría. */
@Repository
public class InMemoryClienteRepository implements ClienteRepository {
    private final Map<Long, Cliente> store = new ConcurrentHashMap<>();

    public Cliente save(Cliente cliente) { store.put(cliente.id(), cliente); return cliente; }
    public Optional<Cliente> findById(long id) { return Optional.ofNullable(store.get(id)); }
}
