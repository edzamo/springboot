package com.ezamora.core.lifecycle;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LifecycleConfig {
    @Bean LifecycleLog lifecycleLog() { return new LifecycleLog(); }
    @Bean Connection connection(LifecycleLog log) { return new Connection(log); }
}
