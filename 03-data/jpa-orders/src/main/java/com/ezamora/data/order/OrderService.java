package com.ezamora.data.order;

import com.ezamora.data.catalog.ProductRepository;
import com.ezamora.data.customer.CustomerRepository;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final CustomerRepository customers;
    private final ProductRepository products;

    public OrderService(OrderRepository orders, CustomerRepository customers, ProductRepository products) {
        this.orders = orders;
        this.customers = customers;
        this.products = products;
    }

    /**
     * Todo o nada: si falla cualquier producto, se deshace TODO (pedido y stock ya descontado).
     * @Transactional hace rollback ante RuntimeException; una excepción comprobada (checked) NO lo hace por defecto.
     * Trampa: llamar a este método desde OTRO método de la misma clase salta el proxy y la transacción no se abre.
     */
    @Transactional
    public Long place(Long customerId, Map<Long, Integer> quantitiesByProduct) {
        var customer = customers.getReferenceById(customerId);
        var order = new Order(customer);
        quantitiesByProduct.forEach((productId, qty) -> {
            var product = products.findById(productId).orElseThrow();
            product.take(qty);                       // modifica la entidad: se guarda sola al cerrar la transacción
            order.addItem(product, qty);
        });
        return orders.save(order).getId();
    }
}
