package com.ezamora.core;

import static org.assertj.core.api.Assertions.assertThat;

import com.ezamora.core.di.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DiTests {
    private final NotificationService service;

    DiTests(NotificationService service) { this.service = service; }

    @Test void primaryWinsWhenNobodySaysWhich()   { assertThat(service.viaPrimary("hola")).isEqualTo("email:hola"); }
    @Test void qualifierPicksByName()             { assertThat(service.viaSms("hola")).isEqualTo("sms:hola"); }
    @Test void listInjectsEveryImplementation()   { assertThat(service.channels()).isEqualTo(3); }
    @Test void broadcastReachesEveryChannel()     { assertThat(service.broadcast("hola")).containsExactlyInAnyOrder("email:hola", "sms:hola", "push:hola"); }
}
