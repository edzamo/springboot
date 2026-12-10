package com.ezamora.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ezamora.data.catalog.Product;
import com.ezamora.data.catalog.ProductRepository;
import com.ezamora.data.customer.Address;
import com.ezamora.data.customer.Customer;
import com.ezamora.data.customer.CustomerRepository;
import com.ezamora.data.order.OrderRepository;
import com.ezamora.data.order.OrderService;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * SIN @Transactional en la prueba: cada llamada a un repositorio confirma (commit) de verdad,
 * así se ve el rollback real del servicio. (@DataJpaTest, en cambio, envuelve cada prueba en una
 * transacción que se deshace al final y escondería el comportamiento.)
 */
@SpringBootTest
class OrderServiceRollbackTests {

    @Autowired OrderService service;
    @Autowired OrderRepository orders;
    @Autowired ProductRepository products;
    @Autowired CustomerRepository customers;

    @AfterEach
    void clean() {
        orders.deleteAll();
        products.deleteAll();
        customers.deleteAll();
    }

    @Test
    void failureOnSecondProduct_rollsBackOrderAndFirstStock() {
        var customer = customers.save(new Customer("Ana", new Address("Calle 1", "Quito", "170101", "EC")));
        var apple = products.save(new Product("Manzana", new BigDecimal("0.50"), 10));
        var pear = products.save(new Product("Pera", new BigDecimal("0.80"), 1));

        assertThatThrownBy(() -> service.place(customer.getId(), Map.of(apple.getId(), 2, pear.getId(), 5)))
            .isInstanceOf(IllegalStateException.class);

        assertThat(orders.count()).isZero();                                          // no quedó pedido
        assertThat(products.findById(apple.getId()).orElseThrow().getStock()).isEqualTo(10);   // la manzana NO se descontó
    }

    @Test
    void success_commitsOrderAndStock() {
        var customer = customers.save(new Customer("Ana", new Address("Calle 1", "Quito", "170101", "EC")));
        var apple = products.save(new Product("Manzana", new BigDecimal("0.50"), 10));

        service.place(customer.getId(), Map.of(apple.getId(), 3));

        assertThat(orders.count()).isEqualTo(1);
        assertThat(products.findById(apple.getId()).orElseThrow().getStock()).isEqualTo(7);
    }
}
