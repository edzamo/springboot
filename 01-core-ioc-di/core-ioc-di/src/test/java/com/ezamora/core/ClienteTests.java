package com.ezamora.core;

import static org.assertj.core.api.Assertions.assertThat;

import com.ezamora.core.clientes.ClienteDto;
import com.ezamora.core.clientes.ClienteRepository;
import com.ezamora.core.clientes.ClienteService;
import com.ezamora.core.clientes.InMemoryClienteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ClienteTests {
    private final ClienteService service;
    private final ClienteRepository repository;

    ClienteTests(ClienteService service, ClienteRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @Test
    void containerWiresServiceWithRepository() {                      // el contenedor armó la cadena
        assertThat(repository).isInstanceOf(InMemoryClienteRepository.class);
        service.registrar(new ClienteDto(1, "Ana", "ana@example.com"));
        assertThat(service.buscar(1)).contains(new ClienteDto(1, "Ana", "ana@example.com"));
    }

    @Test
    void withoutContainerYouWireItYourself() {                        // ventaja de DI: probar sin Spring
        var service = new ClienteService(new InMemoryClienteRepository());
        assertThat(service.buscar(99)).isEmpty();
    }
}
