package com.ezamora.shop.inventory;

import com.ezamora.shop.orders.OrderPlaced;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/** Package-private: nadie fuera del módulo puede usarlo. Reacciona al evento de OTRO módulo. */
@Component
class StockUpdater {
    private final InventoryService inventory;
    StockUpdater(InventoryService inventory) { this.inventory = inventory; }

    @ApplicationModuleListener          // asíncrono + transaccional + tras el commit del publicador
    void on(OrderPlaced event) { inventory.take(event.sku(), event.quantity()); }
}
