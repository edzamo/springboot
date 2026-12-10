package com.ezamora.core.clientes;

/** DTO: el dato que viaja entre capas. NO es un bean ni se inyecta; se crea con new en cada petición. */
public record ClienteDto(long id, String nombre, String email) {
    static ClienteDto desde(Cliente c) { return new ClienteDto(c.id(), c.nombre(), c.email()); }
    Cliente aEntidad() { return new Cliente(id, nombre, email); }
}
