package pixelacademy.mundo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Niveles (facultades) completados (rfmn9). Un nivel completado no se descompleta (RN-42). */
public class Registro {
    private final Set<Facultad> nivelesCompletados = new LinkedHashSet<>();

    /** Diagrama: +registrarCompletado(nivel). */
    public void registrarCompletado(Facultad nivel) {
        if (nivel != null) {
            nivelesCompletados.add(nivel);
        }
    }

    /** Diagrama: +verificarCompletado(nivel): boolean. */
    public boolean verificarCompletado(Facultad nivel) {
        return nivelesCompletados.contains(nivel);
    }

    /** Diagrama: +listarEstadoNiveles(). Una línea por nivel completado, para la pantalla. */
    public List<String> listarEstadoNiveles() {
        List<String> lineas = new ArrayList<>();
        for (Facultad f : nivelesCompletados) {
            lineas.add("Nivel " + f.getNumero() + " · " + f.getNombre() + ": completado");
        }
        return Collections.unmodifiableList(lineas);
    }
}
