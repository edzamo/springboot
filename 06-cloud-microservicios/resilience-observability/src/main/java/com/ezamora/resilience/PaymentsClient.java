package com.ezamora.resilience;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Cliente HTTP al servicio de pagos. Se construye con el RestClient.Builder QUE INYECTA BOOT:
 * así hereda los timeouts de application.yml y la propagación de trazas. Un "RestClient.create()" propio los ignoraría.
 */
@Component
public class PaymentsClient {

    private final RestClient http;

    public PaymentsClient(RestClient.Builder builder, @Value("${app.payments.url}") String baseUrl) {
        this.http = builder.baseUrl(baseUrl).build();
    }

    public String charge() {
        return http.post().uri("/charge").retrieve().body(String.class);   // 5xx → excepción
    }
}
