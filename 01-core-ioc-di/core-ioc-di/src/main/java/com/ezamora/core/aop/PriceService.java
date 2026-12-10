package com.ezamora.core.aop;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class PriceService {
    private static final BigDecimal RATE = new BigDecimal("1.15");     // dinero: BigDecimal, nunca double

    @Timed
    public BigDecimal withTax(BigDecimal net) { return net.multiply(RATE); }

    /** NO está anotado; llama a otro método de ESTA misma clase. */
    public BigDecimal outer(BigDecimal net) { return inner(net); }

    /** Está anotado, pero llamado desde dentro (this.inner) NO pasa por el proxy: el aspecto no se ejecuta. */
    @Timed
    public BigDecimal inner(BigDecimal net) { return net.multiply(RATE); }
}
