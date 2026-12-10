package com.ezamora.security.web;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

/** Seguridad por método: la regla vive junto a la lógica, no solo en la ruta. */
@Service
class ReportService {

    /** El dueño o un ADMIN. SpEL: #owner es el parámetro; authentication es el usuario actual. */
    @PreAuthorize("#owner == authentication.name or hasRole('ADMIN')")
    String reportOf(String owner) {
        return "Informe de " + owner;
    }
}
