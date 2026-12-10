package com.ezamora.shop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Monolito MODULAR: un solo despliegue, pero cada subpaquete directo (orders, inventory, notifications)
 * es un módulo con su API pública y su interior privado. Los módulos se hablan por EVENTOS.
 */
@SpringBootApplication
@EnableAsync                 // los @ApplicationModuleListener se ejecutan de forma asíncrona
public class ShopApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShopApplication.class, args);
    }
}
