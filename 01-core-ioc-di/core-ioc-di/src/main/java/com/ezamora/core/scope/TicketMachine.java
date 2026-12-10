package com.ezamora.core.scope;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

/**
 * Trampa clásica: inyectar un prototype en un singleton lo "congela" (se inyecta UNA vez).
 * Para obtener uno nuevo cada vez se usa ObjectProvider.
 */
@Service
public class TicketMachine {
    private final ObjectProvider<Ticket> tickets;
    public TicketMachine(ObjectProvider<Ticket> tickets) { this.tickets = tickets; }
    public Ticket next() { return tickets.getObject(); }
}
