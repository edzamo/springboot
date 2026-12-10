package com.ezamora.data.order;

import com.ezamora.data.catalog.Product;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import java.math.BigDecimal;

@Entity
public class OrderItem {
    @EmbeddedId
    private OrderItemId id = new OrderItemId(null, null);

    @ManyToOne(fetch = FetchType.LAZY) @MapsId("orderId")
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY) @MapsId("productId")
    private Product product;

    private int quantity;
    private BigDecimal unitPrice;       // precio al momento de la compra

    protected OrderItem() { }
    OrderItem(Order order, Product product, int quantity) {
        this.order = order; this.product = product; this.quantity = quantity; this.unitPrice = product.getPrice();
    }

    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public Product getProduct() { return product; }
}
