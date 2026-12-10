package com.ezamora.data.customer;

import jakarta.persistence.Embeddable;

/** Value Object (antes: 4 campos sueltos en Customer = data clump). Mismas columnas en la tabla. */
@Embeddable
public record Address(String street, String city, String postalCode, String country) {}
