package com.ezamora.resilience;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class TraceController {
    private static final Logger log = LoggerFactory.getLogger(TraceController.class);

    /** (4) El traceId viaja en el MDC: cada log de esta petición lo lleva, y se propaga a los servicios que llame. */
    @GetMapping("/trace")
    Map<String, String> trace() {
        log.info("atendiendo /trace");                    // esta línea sale con [traceId,spanId]
        return Map.of("traceId", String.valueOf(MDC.get("traceId")));
    }
}
