package pixelacademy.mundo;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Estado de los elementos que cambian durante la partida (rfef12): puertas abiertas,
 * casilleros abiertos, barricadas rotas y objetos movidos. Diagrama:
 * -estados: Map&lt;idElemento, estado&gt;. Lo alimenta ControladorEscenarios y se limpia al
 * reiniciar el nivel (rfmn11). Sirve para consultar o guardar el avance de un escenario.
 */
public class EstadoElemento {
    private final Map<String, String> estados = new LinkedHashMap<>();

    /** Diagrama: +guardarEstado(elemento). */
    public void guardarEstado(String idElemento, String estado) {
        if (idElemento != null && estado != null && !estado.isEmpty()) {
            estados.put(idElemento, estado);
        }
    }

    /** Diagrama: +consultarEstado(elemento). "" si el elemento nunca cambió. */
    public String consultarEstado(String idElemento) {
        return estados.getOrDefault(idElemento, "");
    }

    public Map<String, String> getEstados() {
        return Map.copyOf(estados);
    }

    void limpiar() {
        estados.clear();
    }
}
