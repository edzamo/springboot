package com.ezamora.core;

import static org.assertj.core.api.Assertions.assertThat;

import com.ezamora.core.lifecycle.Connection;
import com.ezamora.core.lifecycle.LifecycleConfig;
import com.ezamora.core.lifecycle.LifecycleLog;
import com.ezamora.core.scope.Ticket;
import com.ezamora.core.scope.TicketMachine;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

@SpringBootTest
class ScopeAndLifecycleTests {
    private final ApplicationContext ctx;
    private final TicketMachine machine;

    ScopeAndLifecycleTests(ApplicationContext ctx, TicketMachine machine) {
        this.ctx = ctx;
        this.machine = machine;
    }

    @Test
    void singletonIsTheSameInstance() {                       // scope por defecto
        assertThat(ctx.getBean(TicketMachine.class)).isSameAs(ctx.getBean(TicketMachine.class));
    }

    @Test
    void prototypeIsANewInstanceEachTime() {
        assertThat(ctx.getBean(Ticket.class)).isNotSameAs(ctx.getBean(Ticket.class));
        assertThat(machine.next()).isNotSameAs(machine.next());   // vía ObjectProvider dentro de un singleton
    }

    @Test
    void lifecycleOrder_constructor_postConstruct_preDestroy() {
        LifecycleLog log;
        try (var context = new AnnotationConfigApplicationContext(LifecycleConfig.class)) {
            context.getBean(Connection.class);
            log = context.getBean(LifecycleLog.class);
            assertThat(log.events()).containsExactly("constructor", "postConstruct");
        }                                                       // close() destruye los beans
        assertThat(log.events()).containsExactly("constructor", "postConstruct", "preDestroy");
    }
}
