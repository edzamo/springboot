package com.ezamora.core.clientes;

import java.util.Optional;
import org.springframework.stereotype.Service;

/** El servicio RECIBE su repositorio por constructor: no hace new de nada. Recibe y devuelve DTOs. */
@Service
public class ClienteService {
    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) { this.repository = repository; }

    public ClienteDto registrar(ClienteDto dto) {
        return ClienteDto.desde(repository.save(dto.aEntidad()));
    }

    public Optional<ClienteDto> buscar(long id) {
        return repository.findById(id).map(ClienteDto::desde);
    }
}
