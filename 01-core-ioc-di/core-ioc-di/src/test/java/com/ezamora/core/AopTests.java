package com.ezamora.core;

import static org.assertj.core.api.Assertions.assertThat;

import com.ezamora.core.aop.AspectLog;
import com.ezamora.core.aop.PriceService;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AopTests {
    @Autowired PriceService prices;
    @Autowired AspectLog log;

    @BeforeEach void reset() { log.clear(); }

    @Test
    void theBeanIsAProxy() {
        assertThat(AopUtils.isAopProxy(prices)).isTrue();         // lo que inyecta Spring NO es la clase "a pelo"
    }

    @Test
    void annotatedMethodIsIntercepted() {
        assertThat(prices.withTax(new BigDecimal("100"))).isEqualByComparingTo("115.00");
        assertThat(log.calls()).containsExactly("withTax");
    }

    @Test
    void selfInvocationBypassesTheProxy() {
        prices.outer(new BigDecimal("100"));                                       // outer() llama a this.inner()
        assertThat(log.calls()).isEmpty();                       // el aspecto NO corrió: misma trampa que con @Transactional
    }
}
