package com.ezamora.core;

import static org.assertj.core.api.Assertions.assertThat;

import com.ezamora.core.di.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DiTests {
    @Autowired NotificationService service;

    @Test void primaryWinsWhenNobodySaysWhich()   { assertThat(service.viaPrimary("hola")).isEqualTo("email:hola"); }
    @Test void qualifierPicksByName()             { assertThat(service.viaSms("hola")).isEqualTo("sms:hola"); }
    @Test void listInjectsEveryImplementation()   { assertThat(service.channels()).isEqualTo(3); }
}
