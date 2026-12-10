package com.ezamora.shop.notifications;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;

@Service
public class NotificationLog {
    private final List<String> sent = new CopyOnWriteArrayList<>();
    void add(String message) { sent.add(message); }
    public List<String> sent() { return List.copyOf(sent); }
}
