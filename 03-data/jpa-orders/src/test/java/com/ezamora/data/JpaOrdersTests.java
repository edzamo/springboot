package com.ezamora.data;

import static org.assertj.core.api.Assertions.assertThat;

import com.ezamora.data.catalog.Product;
import com.ezamora.data.catalog.ProductRepository;
import com.ezamora.data.customer.Address;
import com.ezamora.data.customer.Customer;
import com.ezamora.data.customer.CustomerRepository;
import com.ezamora.data.order.Order;
import com.ezamora.data.order.OrderRepository;
import com.ezamora.data.order.OrderStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.math.BigDecimal;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;

@DataJpaTest
class JpaOrdersTests {

    @Autowired EntityManager em;
    @Autowired EntityManagerFactory emf;
    @Autowired CustomerRepository customers;
    @Autowired ProductRepository products;
    @Autowired OrderRepository orders;

    Statistics stats;
    Product apple;

    @BeforeEach
    void data() {
        apple = products.save(new Product("Manzana", new BigDecimal("0.50"), 100));
        for (int i = 1; i <= 5; i++) {           // 5 clientes distintos, 1 pedido cada uno
            var c = customers.save(new Customer("Cliente " + i, new Address("Calle " + i, i <= 3 ? "Quito" : "Cuenca", "1700" + i, "EC")));
            var o = new Order(c);
            o.addItem(apple, i);
            orders.save(o);
        }
        em.flush();
        em.clear();                                          // vacía la caché de sesión: forzar lecturas reales
        stats = emf.unwrap(SessionFactory.class).getStatistics();
        stats.clear();
    }

    @Test
    void nPlusOne_lazyCustomerCostsOneQueryPerOrder() {
        orders.findByStatus(OrderStatus.NEW).forEach(o -> o.getCustomer().getName());
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1 + 5);     // 1 lista + 5 clientes
    }

    @Test
    void entityGraph_fixesNPlusOne() {
        orders.findWithCustomerByStatus(OrderStatus.NEW).forEach(o -> o.getCustomer().getName());
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void joinFetch_fixesNPlusOne() {
        orders.fetchJoinByStatus(OrderStatus.NEW).forEach(o -> o.getCustomer().getName());
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void projection_isOneQueryAndNoEntities() {
        var list = orders.summaries(OrderStatus.NEW);
        assertThat(list).hasSize(5);
        assertThat(list.get(0).itemCount()).isEqualTo(1);
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void embeddable_isQueryableByNestedField() {
        assertThat(customers.findByAddressCity("Quito")).hasSize(3);
    }

    @Test
    void auditing_fillsCreatedAt() {
        assertThat(orders.findAll()).allSatisfy(o -> assertThat(o.getCreatedAt()).isNotNull());
    }

    @Test
    void pagination_offsetGivesTotalsAndKeysetGivesNext() {
        var page = orders.findByStatus(OrderStatus.NEW, PageRequest.of(0, 2));
        assertThat(page.getTotalElements()).isEqualTo(5);
        assertThat(page.getTotalPages()).isEqualTo(3);

        Long lastSeen = orders.findAll().get(1).getId();                  // ya vimos los 2 primeros
        assertThat(orders.findTop3ByIdGreaterThanOrderByIdAsc(lastSeen)).hasSize(3);
    }
}
