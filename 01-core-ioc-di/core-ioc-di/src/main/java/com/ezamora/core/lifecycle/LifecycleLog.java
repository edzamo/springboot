package com.ezamora.core.lifecycle;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class LifecycleLog {
    private final List<String> events = new CopyOnWriteArrayList<>();
    public void add(String e) { events.add(e); }
    public List<String> events() { return events; }
}
