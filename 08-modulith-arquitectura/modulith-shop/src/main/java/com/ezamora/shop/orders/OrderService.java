package com.ezamora.shop.orders;

import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** API pública del módulo. Publica un evento en la MISMA transacción; no conoce a quién le interesa. */
@Service
public class OrderService {

    private final ApplicationEventPublisher events;
    public OrderService(ApplicationEventPublisher events) { this.events = events; }

    @Transactional
    public UUID place(String sku, int quantity) {
        UUID id = UUID.randomUUID();
        events.publishEvent(new OrderPlaced(id, sku, quantity));     // se guarda en el registro y se entrega al confirmar
        return id;
    }
}
