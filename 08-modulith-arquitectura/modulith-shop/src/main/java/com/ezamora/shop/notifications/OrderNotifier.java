package com.ezamora.shop.notifications;

import com.ezamora.shop.orders.OrderPlaced;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class OrderNotifier {
    private final NotificationLog log;
    OrderNotifier(NotificationLog log) { this.log = log; }

    @ApplicationModuleListener
    void on(OrderPlaced event) { log.add("Pedido " + event.orderId() + " confirmado: " + event.quantity() + " x " + event.sku()); }
}
