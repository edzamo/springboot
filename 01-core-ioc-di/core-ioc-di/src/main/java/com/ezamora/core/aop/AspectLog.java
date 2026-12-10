package com.ezamora.core.aop;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public class AspectLog {
    private final List<String> calls = new CopyOnWriteArrayList<>();
    public void add(String call) { calls.add(call); }
    public List<String> calls() { return calls; }
    public void clear() { calls.clear(); }
}
