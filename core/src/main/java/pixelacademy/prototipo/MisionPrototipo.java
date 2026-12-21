package pixelacademy.prototipo;

import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

/** Misión de ejemplo con un objetivo. Temporal: la reemplaza misiones.Mision. */
public final class MisionPrototipo {
    private final String titulo;
    private final TipoEvento tipo;
    private final String idReferencia;
    private final int meta;
    private int progreso;

    MisionPrototipo(String titulo, TipoEvento tipo, String idReferencia, int meta) {
        this.titulo = titulo;
        this.tipo = tipo;
        this.idReferencia = idReferencia;
        this.meta = meta;
    }

    /** @return true si este evento la completó. */
    boolean registrarEvento(EventoJuego evento) {
        if (estaCompleta() || !evento.verificarCoincidencia(tipo, idReferencia)) {
            return false;
        }
        progreso++;
        return estaCompleta();
    }

    public boolean estaCompleta() {
        return progreso >= meta;
    }

    /** Ej.: "Derrota 2 estudiantes rivales  1/2". */
    public String texto() {
        return titulo + "  " + progreso + "/" + meta;
    }
}
