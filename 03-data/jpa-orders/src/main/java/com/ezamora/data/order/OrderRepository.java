package com.ezamora.data.order;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {

    /** Consulta derivada. Ojo: el cliente es LAZY -> al leer order.getCustomer().getName() hay N consultas extra (N+1). */
    List<Order> findByStatus(OrderStatus status);

    /** Arreglo 1: EntityGraph carga el cliente en la MISMA consulta (JOIN). */
    @EntityGraph(attributePaths = "customer")
    List<Order> findWithCustomerByStatus(OrderStatus status);

    /** Arreglo 2: JOIN FETCH explícito en JPQL. */
    @Query("select o from Order o join fetch o.customer where o.status = :status")
    List<Order> fetchJoinByStatus(@Param("status") OrderStatus status);

    /** Arreglo 3 (el mejor para listados): proyección directa a un record, sin entidades. */
    @Query("""
           select new com.ezamora.data.order.OrderSummary(o.id, c.name, o.status, count(i))
           from Order o join o.customer c left join o.items i
           where o.status = :status
           group by o.id, c.name, o.status
           order by o.id
           """)
    List<OrderSummary> summaries(@Param("status") OrderStatus status);

    /** Paginación por offset (Page = datos + total). Cómoda, pero lenta en páginas muy profundas. */
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    /** Paginación por keyset (cursor): "los siguientes 3 después del último id visto". Estable y rápida. */
    List<Order> findTop3ByIdGreaterThanOrderByIdAsc(Long lastSeenId);
}
