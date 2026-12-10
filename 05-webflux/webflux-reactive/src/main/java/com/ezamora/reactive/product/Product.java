package com.ezamora.reactive.product;

import java.math.BigDecimal;
import org.springframework.data.annotation.Id;

public record Product(@Id Long id, String name, BigDecimal price) { }
