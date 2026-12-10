package com.ezamora.shop.orders;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;

/** Arranca SOLO el módulo orders: se prueba aislado, sin inventario ni notificaciones. */
@ApplicationModuleTest
class OrdersModuleTests {

    @Autowired OrderService orders;

    @Test
    void placingAnOrder_publishesTheEvent(Scenario scenario) {
        scenario.stimulate(() -> orders.place("manzana", 3))
            .andWaitForEventOfType(OrderPlaced.class)
            .matchingMapped(OrderPlaced::sku, "manzana"::equals)
            .toArrive();
    }
}
