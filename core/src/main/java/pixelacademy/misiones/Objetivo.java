package pixelacademy.misiones;

import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

/**
 * Meta cuantificable de una misión. Pregunta al evento si coincide con lo que
 * espera (verificarCoincidencia) en vez de leer sus datos: "pedir acciones, no datos".
 */
public class Objetivo {
    /** EventoJuego no trae cantidad en el contrato v3: cada evento cuenta 1 (ver reporte). */
    private static final int AVANCE_POR_EVENTO = 1;

    private final String descripcion;
    private final TipoEvento tipoEvento;
    private final String idReferencia;
    private final int meta;
    private int progreso;

    Objetivo(String descripcion, TipoEvento tipoEvento, String idReferencia, int meta) {
        this.descripcion = descripcion;
        this.tipoEvento = tipoEvento;
        this.idReferencia = idReferencia;
        this.meta = meta;
    }

    /** Anexo E.2: actual = mín(actual + c, meta). */
    public void registrarAvance(EventoJuego evento) {
        if (evento == null || verificarCumplimiento()) {
            return;
        }
        if (evento.verificarCoincidencia(tipoEvento, idReferencia)) {
            progreso = Math.min(progreso + AVANCE_POR_EVENTO, meta);
        }
    }

    public boolean verificarCumplimiento() {
        return progreso == meta;
    }

    // --- Uso interno del paquete (HUD y guardado) ---

    String describirAvance() {
        return descripcion + ": " + progreso + "/" + meta;
    }

    int progresoActual() {
        return progreso;
    }

    void restaurarProgreso(int guardado) {
        progreso = Math.max(0, Math.min(guardado, meta));
    }
}
