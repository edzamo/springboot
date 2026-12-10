package com.ezamora.security.web;

import java.util.List;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class ApiController {

    private final ReportService reports;

    ApiController(ReportService reports) {
        this.reports = reports;
    }

    @GetMapping("/public/ping")
    Map<String, String> ping() {
        return Map.of("status", "ok");
    }

    /** @AuthenticationPrincipal entrega el JWT ya validado. */
    @GetMapping("/me")
    Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("user", jwt.getSubject(), "roles", jwt.getClaimAsStringList("roles"));
    }

    @GetMapping("/admin/stats")
    Map<String, Object> adminStats() {
        return Map.of("users", List.of("ana", "root"));
    }

    @GetMapping("/reports/{owner}")
    Map<String, String> report(@PathVariable String owner) {
        return Map.of("report", reports.reportOf(owner));
    }
}
