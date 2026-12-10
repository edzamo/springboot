package com.ezamora.data.order;

import jakarta.persistence.Embeddable;
import java.io.Serializable;

/** Clave compuesta (pedido + producto). */
@Embeddable
public record OrderItemId(Long orderId, Long productId) implements Serializable { }
