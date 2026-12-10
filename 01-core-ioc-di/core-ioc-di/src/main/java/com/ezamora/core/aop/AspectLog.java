package com.ezamora.core.aop;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

/** Bitácora de lo que el aspecto interceptó. En una app real sería una métrica (Micrometer). */
@Component
public class AspectLog {

    /** Valor inmutable: método interceptado y lo que tardó. */
    public record Call(String method, Duration elapsed) { }

    private final List<Call> calls = new CopyOnWriteArrayList<>();

    public void add(Call call) { calls.add(call); }
    public List<Call> calls() { return calls; }
    public List<String> methods() { return calls.stream().map(Call::method).toList(); }
    public void clear() { calls.clear(); }
}
