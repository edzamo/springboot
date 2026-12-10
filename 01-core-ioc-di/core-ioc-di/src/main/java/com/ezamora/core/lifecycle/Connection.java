package com.ezamora.core.lifecycle;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

/** Ciclo de vida: construir → inyectar → @PostConstruct → usar → @PreDestroy (jakarta.annotation, antes javax). */
public class Connection {
    private final LifecycleLog log;
    public Connection(LifecycleLog log) { this.log = log; log.add("constructor"); }

    @PostConstruct void open()  { log.add("postConstruct"); }
    @PreDestroy   void close()  { log.add("preDestroy"); }
}
