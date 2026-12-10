package com.ezamora.core.clientes;

/** Entidad de dominio: lo que guarda el repositorio. No sale de la capa de servicio. */
public record Cliente(long id, String nombre, String email) { }
