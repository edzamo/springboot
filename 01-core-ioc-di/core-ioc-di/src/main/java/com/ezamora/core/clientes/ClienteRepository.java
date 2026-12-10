package com.ezamora.core.clientes;

import java.util.Optional;

/** Contrato de persistencia: el servicio depende de esta interfaz, no de una implementación concreta. */
public interface ClienteRepository {
    Cliente save(Cliente cliente);
    Optional<Cliente> findById(long id);
}
