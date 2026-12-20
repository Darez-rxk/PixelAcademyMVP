package pixelacademy.misiones;

import java.time.LocalDateTime;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

/**
 * Hito pasivo y acumulativo (rfmp7). Se desbloquea una sola vez y avisa solo en ese
 * momento (RN-21): evaluar devuelve true únicamente en el evento que lo desbloquea.
 */
public class Logro {
    private static final int AVANCE_POR_EVENTO = 1;

    private final String id;
    private final String nombre;
    private final TipoEvento tipoEvento;
    /** Privado y opcional: null significa "cualquier entidad" del tipo de evento. */
    private final String idReferencia;
    private final int meta;
    private int progreso;
    private boolean desbloqueado;
    private LocalDateTime fechaDesbloqueo;
    private final Recompensa recompensa;   // asociación 0..1

    Logro(String id, String nombre, TipoEvento tipoEvento, String idReferencia, int meta, Recompensa recompensa) {
        this.id = id;
        this.nombre = nombre;
        this.tipoEvento = tipoEvento;
        this.idReferencia = idReferencia;
        this.meta = meta;
        this.recompensa = recompensa;
    }

    /** @return true solo cuando este evento desbloquea el logro. */
    public boolean evaluar(EventoJuego evento) {
        if (desbloqueado || evento == null || !evento.verificarCoincidencia(tipoEvento, idReferencia)) {
            return false;
        }
        progreso = Math.min(progreso + AVANCE_POR_EVENTO, meta);
        if (progreso == meta) {
            desbloqueado = true;
            fechaDesbloqueo = LocalDateTime.now();
            return true;
        }
        return false;
    }

    // --- Uso interno del paquete ---

    String id() {
        return id;
    }

    String nombre() {
        return nombre;
    }

    boolean estaDesbloqueado() {
        return desbloqueado;
    }

    /** Recompensa del logro aún no entregada, o null si no hay nada pendiente. */
    Recompensa recompensaPendiente() {
        if (!desbloqueado || recompensa == null || recompensa.estaEntregada()) {
            return null;
        }
        return recompensa;
    }

    int progresoActual() {
        return progreso;
    }

    LocalDateTime fechaDesbloqueo() {
        return fechaDesbloqueo;
    }

    boolean recompensaEntregada() {
        return recompensa != null && recompensa.estaEntregada();
    }

    void restaurar(int progresoGuardado, boolean desbloqueadoGuardado, LocalDateTime fecha, boolean recompensaEntregada) {
        progreso = Math.max(0, Math.min(progresoGuardado, meta));
        desbloqueado = desbloqueadoGuardado;
        fechaDesbloqueo = fecha;
        if (recompensa != null) {
            recompensa.restaurarEntrega(recompensaEntregada);
        }
    }

    void reiniciar() {
        restaurar(0, false, null, false);
    }
}
