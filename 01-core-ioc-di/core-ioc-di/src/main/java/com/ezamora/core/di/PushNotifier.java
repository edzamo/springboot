package com.ezamora.core.di;

import org.springframework.stereotype.Component;

@Component
public class PushNotifier implements Notifier {
    public String send(String message) { return "push:" + message; }
}
