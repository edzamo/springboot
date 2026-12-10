package com.ezamora.data.order;

/** Proyección: solo lo que la pantalla necesita, sin cargar entidades completas. */
public record OrderSummary(Long id, String customerName, OrderStatus status, long itemCount) { }
