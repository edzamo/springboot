package com.ezamora.data.customer;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Customer {
    @Id @GeneratedValue
    private Long id;
    private String name;
    @Embedded
    private Address address;

    protected Customer() { }                       // JPA lo exige
    public Customer(String name, Address address) { this.name = name; this.address = address; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Address getAddress() { return address; }
}
