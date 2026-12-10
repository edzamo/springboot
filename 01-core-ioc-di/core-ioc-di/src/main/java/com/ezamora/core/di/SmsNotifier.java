package com.ezamora.core.di;

import org.springframework.stereotype.Component;

@Component("sms")                      // nombre explícito para @Qualifier
public class SmsNotifier implements Notifier {
    public String send(String message) { return "sms:" + message; }
}
