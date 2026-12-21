package pixelacademy.misiones;

import java.util.Objects;
import pixelacademy.nucleo.ReceptorRecompensa;

/**
 * Beneficio que se entrega una única vez (RN-14, rfmp8).
 * La recompensa se entrega a sí misma al receptor y recuerda si ya fue entregada,
 * así un reintento (por ejemplo, tras inventario lleno) nunca la duplica.
 */
public class Recompensa {
    private final String id;
    private final TipoRecompensa tipo;
    private final String idReferencia;
    private final int cantidad;
    private boolean entregada;

    /**
     * Pública para que los otros módulos puedan crear recompensas en sus pruebas.
     * El id (formato E.1.2, p. ej. mis_001_2) sirve también como idEntrega único para el Inventario (punto 6).
     */
    public Recompensa(String id, TipoRecompensa tipo, String idReferencia, int cantidad) {
        this.id = Objects.requireNonNull(id, "id");
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.idReferencia = Objects.requireNonNull(idReferencia, "idReferencia");
        this.cantidad = cantidad;
    }

    /**
     * Pide al receptor que reciba esta recompensa.
     * @return true solo si el receptor la aceptó en esta llamada; false si ya se había
     *         entregado antes (no se reenvía) o si el receptor no pudo recibirla.
     */
    public boolean entregarA(ReceptorRecompensa receptor) {
        if (entregada || receptor == null) {
            return false;
        }
        if (receptor.recibirRecompensa(this)) {
            entregada = true;
            return true;
        }
        return false;
    }

    // --- Lecturas para los receptores (Evolucion, GestorHabilidades, Inventario,
    //     Nivel, SistemaCombate). Pendientes de aprobación del chat de integración. ---

    public String getId() {
        return id;
    }

    public TipoRecompensa getTipo() {
        return tipo;
    }

    public String getIdReferencia() {
        return idReferencia;
    }

    public int getCantidad() {
        return cantidad;
    }

    // --- Uso interno del paquete ---

    boolean esDeTipo(TipoRecompensa otroTipo) {
        return tipo == otroTipo;
    }

    boolean estaEntregada() {
        return entregada;
    }

    void restaurarEntrega(boolean entregadaGuardada) {
        this.entregada = entregadaGuardada;
    }

    String describir() {
        return switch (tipo) {
            case EXPERIENCIA -> cantidad + " puntos de experiencia";
            case PODER -> "poder " + idReferencia;
            case OBJETO -> cantidad + " x " + idReferencia;
            case DESBLOQUEO_ZONA -> "zona desbloqueada " + idReferencia;
            case HABILITAR_JEFE -> "jefe habilitado " + idReferencia;
        };
    }
}
