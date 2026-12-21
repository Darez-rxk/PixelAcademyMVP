package pixelacademy.combate;

import java.util.List;
import java.util.Map;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.nucleo.BusEventos;

/**
 * PROPUESTA para el punto de integración 3 (pendiente de aprobación de M0):
 * fábrica que crea enemigos y jefes del Anexo D.1 a partir de su id_entidad.
 * Mundo la usaría al cargar un escenario (rfen1) y Juego para los jefes.
 *
 * Decisiones de diseño:
 * - Fábrica (patrón Factory): Mundo no necesita saber la salud ni el ataque de
 *   cada enemigo, solo su id y su punto de aparición.
 * - Por ahora los datos están en el código para el MVP; rfen1 pide leerlos de
 *   enemigos.json, y esa carga reemplazará la tabla sin cambiar la firma.
 *
 * Valores marcados PROVISIONAL no están en el ERS (velocidad, alcance,
 * multiplicador y algunas recargas): están en el reporte como preguntas.
 */
public final class CatalogoEnemigos {
    // PROVISIONAL: el ERS no da velocidad ni alcance de cada enemigo.
    private static final float VELOCIDAD_COMUN = 70f;
    private static final float VELOCIDAD_JEFE = 55f;
    private static final float ALCANCE_CUERPO_A_CUERPO = 40f;
    private static final float ALCANCE_DISTANCIA_MEDIA = 140f;
    private static final float ALCANCE_LARGO = 200f;
    // PROVISIONAL: el ERS da el rango 1,0 a 1,8 pero no el valor de cada habilidad.
    private static final float MULT_ESPECIAL = 1.0f;
    private static final float MULT_DEFINITIVA = 1.5f;
    // PROVISIONAL: el ERS no da la recarga de la fase 1 de los jefes.
    private static final float RECARGA_FASE_1_JEFE = 3.0f;

    private record DatosEnemigo(String nombre, int salud, int ataque, int defensa,
                                String habilidad, float alcance, float recarga,
                                String botin, float probabilidad) { }

    private record DatosJefe(String nombre, int salud, int ataque, int defensa,
                             String especial, String definitiva, float recargaDefinitiva,
                             float alcance, List<String> botin) { }

    /** Anexo D.1, enemigos comunes. */
    private static final Map<String, DatosEnemigo> ENEMIGOS = Map.of(
            "estudiante_rival", new DatosEnemigo("Estudiante rival", 40, 8, 2,
                    "Empujón apresurado", ALCANCE_CUERPO_A_CUERPO, 1.5f, "bebida_energetica", 0.40f),
            "ayudante_catedra", new DatosEnemigo("Ayudante de cátedra", 55, 11, 4,
                    "Lanzamiento de apuntes", ALCANCE_DISTANCIA_MEDIA, 2.5f, "cafe_politico", 0.50f),
            "tecnico_taller", new DatosEnemigo("Técnico de taller", 70, 14, 6,
                    "Golpe de llave inglesa", ALCANCE_CUERPO_A_CUERPO, 2.0f, "kit_reparacion_rapida", 0.45f),
            "profesor_estricto", new DatosEnemigo("Profesor estricto", 85, 17, 8,
                    "Reprobación instantánea", ALCANCE_CUERPO_A_CUERPO, 3.0f, "guia_termodinamica", 0.50f),
            "guardia_campus", new DatosEnemigo("Guardia del campus", 100, 20, 10,
                    "Bloqueo de acceso", ALCANCE_CUERPO_A_CUERPO, 2.2f, "botiquin_campus", 0.50f),
            "asistente_administrativo", new DatosEnemigo("Asistente administrativo", 90, 23, 8,
                    "Trámite burocrático", ALCANCE_DISTANCIA_MEDIA, 3.2f, "elixir_concentracion", 0.50f));

    /** Anexo D.1, jefes finales. */
    private static final Map<String, DatosJefe> JEFES = Map.of(
            "profesor_programacion", new DatosJefe("Profesor de programación", 180, 16, 6,
                    "Error de sintaxis", "Bucle infinito", 4.0f, ALCANCE_DISTANCIA_MEDIA,
                    List.of("llave_mecanica", "manual_algoritmos")),
            "ingeniero_experto", new DatosJefe("Ingeniero experto", 260, 22, 10,
                    "Torreta automatizada", "Sobrecarga electromagnética", 4.5f, ALCANCE_DISTANCIA_MEDIA,
                    List.of("llave_administrativa", "herramienta_laser")),
            "director_universidad", new DatosJefe("Director de la universidad", 380, 28, 14,
                    "Resolución rectoral", "Auditoría total", 3.5f, ALCANCE_LARGO,
                    List.of("sello_excelencia_epn")));

    private CatalogoEnemigos() { }

    public static boolean existe(String idEntidad) {
        return ENEMIGOS.containsKey(idEntidad) || JEFES.containsKey(idEntidad);
    }

    /** Crea un enemigo común del Anexo D.1 en su punto de aparición. */
    public static Enemigo crearEnemigo(String idEntidad, Vector2 posicion, BusEventos bus) {
        DatosEnemigo d = ENEMIGOS.get(idEntidad);
        if (d == null) throw new IllegalArgumentException("enemigo común desconocido: " + idEntidad);
        HabilidadEnemigo especial = new HabilidadEnemigo(d.habilidad(), MULT_ESPECIAL, d.alcance(), d.recarga());
        return new Enemigo(idEntidad, d.nombre(), d.salud(), d.ataque(), d.defensa(), VELOCIDAD_COMUN,
                posicion, List.of(d.botin()), d.probabilidad(), especial, bus);
    }

    /** Crea un jefe del Anexo D.1. requiereHabilitacion: si espera HABILITAR_JEFE (RN-31). */
    public static Jefe crearJefe(String idEntidad, Vector2 posicion, boolean requiereHabilitacion, BusEventos bus) {
        DatosJefe d = JEFES.get(idEntidad);
        if (d == null) throw new IllegalArgumentException("jefe desconocido: " + idEntidad);
        HabilidadEnemigo especial = new HabilidadEnemigo(d.especial(), MULT_ESPECIAL, d.alcance(), RECARGA_FASE_1_JEFE);
        // La definitiva solo existe en FASE_2, así que usa tal cual la recarga del Anexo D.1.
        HabilidadEnemigo definitiva = new HabilidadEnemigo(d.definitiva(), MULT_DEFINITIVA, d.alcance(),
                d.recargaDefinitiva());
        return new Jefe(idEntidad, d.nombre(), d.salud(), d.ataque(), d.defensa(), VELOCIDAD_JEFE,
                posicion, d.botin(), especial, definitiva, requiereHabilitacion, bus);
    }
}
