package com.ezamora.shop.orders;

import java.util.UUID;

/** Evento público del módulo orders: es su "contrato" con el resto. */
public record OrderPlaced(UUID orderId, String sku, int quantity) { }
