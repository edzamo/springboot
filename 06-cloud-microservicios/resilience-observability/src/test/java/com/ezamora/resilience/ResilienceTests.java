package com.ezamora.resilience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** Un servidor HTTP falso (JDK) que se porta mal a voluntad: lento, caído o inestable. */
@SpringBootTest
@AutoConfigureMockMvc
class ResilienceTests {

    enum Mode { OK, SLOW, FAIL, FAIL_FIRST_TWO }

    static final AtomicInteger calls = new AtomicInteger();
    static volatile Mode mode = Mode.OK;
    static final HttpServer server;

    static {
        try {
            server = HttpServer.create(new InetSocketAddress(0), 0);
            server.createContext("/charge", ex -> {
                int n = calls.incrementAndGet();
                try {
                    if (mode == Mode.SLOW) Thread.sleep(2000);
                } catch (InterruptedException ignored) { }
                boolean fail = mode == Mode.FAIL || (mode == Mode.FAIL_FIRST_TWO && n <= 2);
                byte[] body = (fail ? "error" : "paid").getBytes();
                ex.sendResponseHeaders(fail ? 500 : 200, body.length);
                try (var os = ex.getResponseBody()) { os.write(body); }
            });
            server.start();
        } catch (IOException e) { throw new IllegalStateException(e); }
    }

    @DynamicPropertySource
    static void url(DynamicPropertyRegistry r) {
        r.add("app.payments.url", () -> "http://localhost:" + server.getAddress().getPort());
    }

    @Autowired PaymentsClient client;
    @Autowired PaymentsService service;
    @Autowired MockMvc mvc;

    @BeforeEach
    void reset() { calls.set(0); mode = Mode.OK; }

    // (1) timeouts
    @Test
    void slowRemote_isCutByTheReadTimeout() {
        mode = Mode.SLOW;
        long t0 = System.nanoTime();
        assertThatThrownBy(client::charge).isInstanceOf(Exception.class);
        assertThat((System.nanoTime() - t0) / 1_000_000).isLessThan(1500);     // no esperó los 2 s del servidor
    }

    // (2) reintentos con backoff
    @Test
    void retry_recoversFromTransientFailures() {
        mode = Mode.FAIL_FIRST_TWO;
        assertThat(service.chargeWithRetry()).isEqualTo("paid");
        assertThat(calls.get()).isEqualTo(3);                                  // 2 fallos + 1 éxito
    }

    @Test
    void retry_givesUpAfterTheLimit_notForever() {
        mode = Mode.FAIL;
        assertThatThrownBy(service::chargeWithRetry).isInstanceOf(Exception.class);
        assertThat(calls.get()).isEqualTo(4);                                  // 1 intento + 3 reintentos, y se rinde
    }

    // (3) circuit breaker
    @Test
    void circuitBreaker_opensAndStopsCallingTheDeadService() {
        mode = Mode.FAIL;
        for (int i = 0; i < 4; i++) assertThat(service.chargeProtected()).startsWith("PENDING (fallo");
        assertThat(service.breakerState().name()).isEqualTo("OPEN");
        int before = calls.get();

        assertThat(service.chargeProtected()).isEqualTo("PENDING (circuito abierto)");
        assertThat(calls.get()).isEqualTo(before);                             // ya NO se llamó al servicio caído
    }

    // (4) trazas
    @Test
    void traceId_isPresentInTheRequest() throws Exception {
        mvc.perform(get("/trace")).andExpect(status().isOk())
            .andExpect(jsonPath("$.traceId").value(org.hamcrest.Matchers.matchesPattern("[0-9a-f]{32}")));
    }

    // (5) probes
    @Test
    void livenessAndReadiness_areSeparateEndpoints() throws Exception {
        mvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
    }
}
