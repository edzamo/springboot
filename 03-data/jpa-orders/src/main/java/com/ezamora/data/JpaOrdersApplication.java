package com.ezamora.data;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing      // rellena @CreatedDate / @LastModifiedDate
public class JpaOrdersApplication {
    public static void main(String[] args) {
        SpringApplication.run(JpaOrdersApplication.class, args);
    }
}
