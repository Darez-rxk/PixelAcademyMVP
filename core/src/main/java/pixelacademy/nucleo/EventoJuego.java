package pixelacademy.nucleo;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Clase compartida congelada (contrato v3, punto 8).
 * Mensaje inmutable que viaja por el BusEventos.
 *
 * <p>El idReferencia sigue el formato de identificador de entidad del
 * ERS, Anexo E.1.2: 1 a 40 caracteres, solo a-z, 0-9 y guion bajo, sin
 * empezar ni terminar en guion bajo y sin dos guiones bajos seguidos
 * (ej.: estudiante_rival, bebida_energetica).</p>
 *
 * <p>Decisión de diseño: el evento se valida al crearse (falla rápido), así
 * un módulo que publique un identificador mal escrito se entera en sus
 * pruebas y no cuando Misiones no cuenta el avance.</p>
 */
public final class EventoJuego {
    private static final Pattern FORMATO_ID = Pattern.compile("^[a-z0-9]+(_[a-z0-9]+)*$");
    private static final int LONGITUD_MAXIMA_ID = 40;

    private final TipoEvento tipo;
    private final String idReferencia;

    public EventoJuego(TipoEvento tipo, String idReferencia) {
        this.tipo = Objects.requireNonNull(tipo, "El tipo de evento es obligatorio");
        if (!esIdentificadorValido(idReferencia)) {
            throw new IllegalArgumentException("idReferencia no cumple el Anexo E.1.2: " + idReferencia);
        }
        this.idReferencia = idReferencia;
    }

    /**
     * Pide una acción en vez de exponer datos: "¿eres este evento?".
     * Contrato v4: idReferencia null coincide con cualquier entidad de ese tipo
     * (SistemaCombate escucha PERSONAJE_DERROTADO; logros acumulativos, rfmp7).
     */
    public boolean verificarCoincidencia(TipoEvento tipo, String idReferencia) {
        return this.tipo == tipo && (idReferencia == null || this.idReferencia.equals(idReferencia));
    }

    /** Anexo E.1.2. Público para que los módulos validen sus catálogos con la misma regla. */
    public static boolean esIdentificadorValido(String id) {
        return id != null && id.length() <= LONGITUD_MAXIMA_ID && FORMATO_ID.matcher(id).matches();
    }

    @Override
    public String toString() {
        return tipo + "(" + idReferencia + ")";
    }
}
