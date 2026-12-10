package com.ezamora.data.customer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    // Consulta derivada del nombre del método, navegando por el @Embeddable
    List<Customer> findByAddressCity(String city);
}
