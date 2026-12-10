package com.ezamora.core.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Aspecto: lógica transversal (medir, auditar, seguridad, transacciones) fuera del código de negocio.
 * Spring lo aplica con un PROXY alrededor del bean; así funcionan @Transactional, @Cacheable y @PreAuthorize.
 */
@Aspect
@Component
public class TimingAspect {
    private final AspectLog log;
    public TimingAspect(AspectLog log) { this.log = log; }

    @Around("@annotation(com.ezamora.core.aop.Timed)")
    public Object time(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.nanoTime();
        try {
            return pjp.proceed();                          // ejecuta el método real
        } finally {
            log.add(pjp.getSignature().getName());         // en real: métrica o log con (System.nanoTime() - start)
        }
    }
}
