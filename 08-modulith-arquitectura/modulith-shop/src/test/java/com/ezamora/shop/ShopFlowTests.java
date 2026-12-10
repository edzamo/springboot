package com.ezamora.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.ezamora.shop.inventory.InventoryService;
import com.ezamora.shop.notifications.NotificationLog;
import com.ezamora.shop.orders.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Toda la aplicación: un pedido mueve el inventario y notifica, sin que orders conozca a nadie. */
@SpringBootTest
class ShopFlowTests {

    @Autowired OrderService orders;
    @Autowired InventoryService inventory;
    @Autowired NotificationLog notifications;

    @Test
    void anOrder_updatesStock_andNotifies_throughEvents() {
        inventory.receive("pera", 10);

        orders.place("pera", 3);

        await().untilAsserted(() -> {
            assertThat(inventory.stockOf("pera")).isEqualTo(7);
            assertThat(notifications.sent()).anyMatch(m -> m.contains("3 x pera"));
        });
    }
}
