package com.ezamora.core.di;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/** @Primary: gana cuando hay varias implementaciones y nadie dice cuál. */
@Component
@Primary
public class EmailNotifier implements Notifier {
    public String send(String message) { return "email:" + message; }
}
