package com.ezamora.core;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.SpringApplication;

/** @SpringBootApplication = @Configuration + @ComponentScan + @EnableAutoConfiguration. */
@SpringBootApplication
public class CoreApplication {
    public static void main(String[] args) {
        SpringApplication.run(CoreApplication.class, args);
    }
}
