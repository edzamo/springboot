package com.ezamora.core.di;

import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Inyección por CONSTRUCTOR (la recomendada): dependencias final, obligatorias y fáciles de probar.
 * Con un solo constructor no hace falta @Autowired. Con Lombok sería @RequiredArgsConstructor (comodidad, no obligación).
 */
@Service
public class NotificationService {

    private final Notifier primary;          // el @Primary
    private final Notifier sms;              // elegido por nombre
    private final List<Notifier> all;        // TODAS las implementaciones

    public NotificationService(Notifier primary, @Qualifier("sms") Notifier sms, List<Notifier> all) {
        this.primary = primary;
        this.sms = sms;
        this.all = all;
    }

    public String viaPrimary(String m) { return primary.send(m); }
    public String viaSms(String m) { return sms.send(m); }
    public int channels() { return all.size(); }

    /** Un mensaje por cada canal registrado: el contenedor entrega la lista, un stream la recorre. */
    public List<String> broadcast(String m) { return all.stream().map(n -> n.send(m)).toList(); }
}
