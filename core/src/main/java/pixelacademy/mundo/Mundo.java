package pixelacademy.mundo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import pixelacademy.combate.Enemigo;
import pixelacademy.combate.Jefe;
import pixelacademy.nucleo.BusEventos;

/**
 * Raíz del módulo Mundo: contiene la(s) universidad(es). Hoy el juego tiene una sola
 * universidad con tres facultades (Anexo B.1). Lo crea EnsambladorJuego.
 */
public class Mundo {
    /** PROVISIONAL: el ERS no da el nombre de la universidad. */
    static final String NOMBRE_UNIVERSIDAD = "Universidad de Pixel Academy";

    private final List<Universidad> universidades = new ArrayList<>();
    private final BusEventos bus;
    private final Map<Integer, Jefe> jefesPorNivel;
    private final Map<String, List<Enemigo>> enemigosExtra;

    public Mundo(BusEventos bus, Map<Integer, Jefe> jefesPorNivel, Map<String, List<Enemigo>> enemigosExtra) {
        this.bus = bus;
        this.jefesPorNivel = jefesPorNivel;
        this.enemigosExtra = enemigosExtra;
    }

    /** Diagrama: +crear(). */
    public void crear() {
        eliminar();
        Universidad universidad = new Universidad(NOMBRE_UNIVERSIDAD, bus, jefesPorNivel, enemigosExtra);
        universidad.crear();
        universidades.add(universidad);
    }

    /** Diagrama: +eliminar(). */
    public void eliminar() {
        universidades.forEach(Universidad::eliminar);
        universidades.clear();
    }

    /** Las facultades (niveles 1, 2 y 3) que recibe Juego. */
    public List<Facultad> obtenerFacultades() {
        List<Facultad> todas = new ArrayList<>();
        universidades.forEach(u -> todas.addAll(u.getFacultades()));
        return Collections.unmodifiableList(todas);
    }

    public List<Universidad> getUniversidades() {
        return Collections.unmodifiableList(universidades);
    }
}
