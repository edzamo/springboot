package com.ezamora.shop.inventory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/** API pública del módulo inventory. */
@Service
public class InventoryService {
    private final Map<String, Integer> stock = new ConcurrentHashMap<>();

    public void receive(String sku, int qty) { stock.merge(sku, qty, Integer::sum); }
    public int stockOf(String sku) { return stock.getOrDefault(sku, 0); }
    void take(String sku, int qty) { stock.merge(sku, -qty, Integer::sum); }       // privado al módulo
}
