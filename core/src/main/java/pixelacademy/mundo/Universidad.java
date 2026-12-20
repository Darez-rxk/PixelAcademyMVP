package pixelacademy.mundo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.CatalogoEnemigos;
import pixelacademy.combate.Enemigo;
import pixelacademy.combate.Jefe;
import pixelacademy.nucleo.BusEventos;

/**
 * Universidad del juego: sus tres facultades (niveles del Anexo B.1) y el ControladorNivel
 * que comparten. crear() arma las facultades con sus escenarios, elementos, puntos de
 * conexión y enemigos (antes lo hacía FabricaNiveles).
 *
 * Los enemigos comunes los crea Combate (CatalogoEnemigos.crearEnemigo) en los escenarios
 * del Anexo D.1; los 3 jefes los crea Juego y llegan en jefesPorNivel. Cantidad (2 por
 * escenario) y posiciones son PROVISIONALES. Distribución de elementos, tamaños, NPC y
 * diálogos también son PROVISIONALES: el ERS no define los mapas. Las facultades 2 y 3
 * tienen sus escenarios vacíos por ahora.
 */
public class Universidad {
    private static final float ANCHO = 800f;
    private static final float ALTO = 480f;
    private static final Vector2 INICIO_NIVEL = new Vector2(64f, 240f);

    private final String nombre;
    private final List<Facultad> facultades = new ArrayList<>();
    private final BusEventos bus;
    private final Map<Integer, Jefe> jefesPorNivel;
    private final Map<String, List<Enemigo>> enemigosExtra;
    private final ControladorNivel controladorNivel;

    /**
     * @param jefesPorNivel jefe final de cada facultad (1, 2 y 3), creado por Juego
     * @param enemigosExtra enemigos adicionales por id de escenario (normalmente Map.of())
     */
    public Universidad(String nombre, BusEventos bus, Map<Integer, Jefe> jefesPorNivel,
                       Map<String, List<Enemigo>> enemigosExtra) {
        if (bus == null) {
            throw new IllegalArgumentException("La universidad necesita el bus de eventos");
        }
        this.nombre = nombre;
        this.bus = bus;
        this.jefesPorNivel = jefesPorNivel == null ? Map.of() : jefesPorNivel;
        this.enemigosExtra = enemigosExtra == null ? Map.of() : enemigosExtra;
        this.controladorNivel = new ControladorNivel(bus);
    }

    /** Diagrama: +crear(). Arma las tres facultades. */
    public void crear() {
        eliminar();
        Map<String, List<Enemigo>> enemigos = poblarEnemigos();
        facultades.add(crearFacultad1(enemigos));
        facultades.add(crearFacultadSinElementos(2, "Facultad de Ingeniería Mecánica", enemigos,
                "nivel2_patio", "Patio", "nivel2_pasillo", "Pasillo", "nivel2_biblioteca", "Biblioteca",
                "nivel2_laboratorio_ingenieria", "Laboratorio de ingeniería"));
        facultades.add(crearFacultadSinElementos(3,
                "Edificio de Aulas y Relación con el Medio Externo / Facultad de Ciencias Administrativas", enemigos,
                "nivel3_pasillo", "Pasillo", "nivel3_aula", "Aula", "nivel3_auditorio", "Auditorio",
                "nivel3_oficinas_administrativas", "Oficinas administrativas",
                "nivel3_oficina_direccion", "Oficina de dirección"));
        facultades.forEach(Facultad::crear);
    }

    /** Diagrama: +eliminar(). */
    public void eliminar() {
        facultades.forEach(Facultad::eliminar);
        facultades.clear();
    }

    public String getNombre() {
        return nombre;
    }

    public List<Facultad> getFacultades() {
        return Collections.unmodifiableList(facultades);
    }

    public ControladorNivel getControladorNivel() {
        return controladorNivel;
    }

    // ---------- Facultad 1 (Facultad de Ingeniería de Sistemas) ----------

    private Facultad crearFacultad1(Map<String, List<Enemigo>> enemigos) {
        Escenarios patio = escenario("nivel1_patio", "Patio", enemigos)
                .agregar(new Muro("muro_patio_banca_1", "banca", v(300, 300), 120, 24))
                .agregar(new Muro("muro_patio_banca_2", "banca", v(300, 140), 120, 24))
                .agregar(new NPC("npc_patio_guia", v(200, 220), 24, 32, "Estudiante guía",
                        "[Provisional] Bienvenido a la Facultad de Ingeniería de Sistemas."))
                .agregar(new Pinchos("pinchos_patio", v(520, 60), 48, 24));

        Escenarios pasillo = escenario("nivel1_pasillo", "Pasillo", enemigos)
                .agregar(new Muro("muro_pasillo_superior", v(0, 400), 800, 80))
                .agregar(new Muro("muro_pasillo_inferior", v(0, 0), 800, 80))
                .agregar(new Puerta("puerta_aula_n1", v(380, 376), 48, 24))
                .agregar(new Barricada("barricada_laboratorio_n1", v(740, 200), 24, 80, bus))
                .agregar(new ObjetoDesplazable("caja_pasillo", v(500, 200), 32, 32))
                .agregar(new CableElectrico("cable_pasillo", v(260, 100), 64, 16));

        Escenarios aula = escenario("nivel1_aula", "Aula", enemigos)
                .agregar(new Muro("muro_aula_escritorio", "escritorio", v(360, 360), 160, 40))
                .agregar(new Casillero("casillero_aula_n1", v(700, 360), 32, 48,
                        List.of("herramienta_laboratorio", "tonico_vitalidad")))
                .agregar(new VidriosRotos("vidrios_aula", v(200, 120), 48, 32));

        Escenarios laboratorio = escenario("nivel1_laboratorio_computacion", "Laboratorio de computación", enemigos)
                .agregar(new Muro("muro_lab_mesa_1", "mesa", v(200, 300), 160, 32))
                .agregar(new Muro("muro_lab_mesa_2", "mesa", v(440, 300), 160, 32))
                .agregar(new DerrameQuimicos("derrame_lab", v(380, 120), 48, 48));

        Escenarios cafeteria = escenario("nivel1_cafeteria", "Cafetería", enemigos)
                .agregar(new Muro("muro_cafeteria_barra", "barra", v(100, 380), 400, 40))
                .agregar(new Casillero("casillero_cafeteria_n1", v(700, 60), 32, 48, List.of("esencia_mana")))
                .agregar(new Trampa("trampa_cafeteria", v(400, 200), 32, 32));

        Facultad facultad = new Facultad(1, "Facultad de Ingeniería de Sistemas", INICIO_NIVEL,
                List.of(patio, pasillo, aula, laboratorio, cafeteria), jefesPorNivel.get(1), true, controladorNivel, bus);
        ControladorEscenarios c = facultad.getControladorEscenarios();
        c.agregarPuntoConexion(new Permitido(patio, v(780, 240), pasillo, v(40, 240)));
        c.agregarPuntoConexion(new Permitido(pasillo, v(20, 240), patio, v(740, 240)));
        c.agregarPuntoConexion(new Restringido(pasillo, v(404, 390), aula, v(400, 40), "puerta_aula_n1"));
        c.agregarPuntoConexion(new Permitido(aula, v(400, 20), pasillo, v(404, 340)));
        c.agregarPuntoConexion(new Restringido(pasillo, v(780, 240), laboratorio, v(40, 240), "barricada_laboratorio_n1"));
        c.agregarPuntoConexion(new Permitido(laboratorio, v(20, 240), pasillo, v(700, 240)));
        c.agregarPuntoConexion(new Permitido(patio, v(400, 20), cafeteria, v(400, 440)));
        c.agregarPuntoConexion(new Permitido(cafeteria, v(400, 460), patio, v(400, 60)));
        return facultad;
    }

    /** Facultades 2 y 3: escenarios del Anexo B.1 en fila, conectados entre sí, sin elementos aún. */
    private Facultad crearFacultadSinElementos(int numero, String nombreFacultad, Map<String, List<Enemigo>> enemigos,
                                               String... idsYNombres) {
        List<Escenarios> escenarios = new ArrayList<>();
        for (int i = 0; i < idsYNombres.length; i += 2) {
            escenarios.add(escenario(idsYNombres[i], idsYNombres[i + 1], enemigos));
        }
        Facultad facultad = new Facultad(numero, nombreFacultad, INICIO_NIVEL, escenarios, jefesPorNivel.get(numero),
                false, controladorNivel, bus);
        ControladorEscenarios c = facultad.getControladorEscenarios();
        for (int i = 0; i + 1 < escenarios.size(); i++) {
            c.agregarPuntoConexion(new Permitido(escenarios.get(i), v(780, 240), escenarios.get(i + 1), v(40, 240)));
            c.agregarPuntoConexion(new Permitido(escenarios.get(i + 1), v(20, 240), escenarios.get(i), v(740, 240)));
        }
        return facultad;
    }

    private Escenarios escenario(String id, String nombreEscenario, Map<String, List<Enemigo>> enemigos) {
        return new Escenarios(id, nombreEscenario, new Mapa(ANCHO, ALTO), true, enemigos.get(id));
    }

    // ---------- Enemigos (Anexo D.1) ----------

    /** Qué enemigo común aparece en cada escenario. */
    private static final Map<String, String> COMUNES_POR_ESCENARIO = Map.ofEntries(
            Map.entry("nivel1_patio", "estudiante_rival"),
            Map.entry("nivel1_pasillo", "estudiante_rival"),
            Map.entry("nivel1_aula", "ayudante_catedra"),
            Map.entry("nivel1_cafeteria", "ayudante_catedra"),
            Map.entry("nivel2_patio", "tecnico_taller"),
            Map.entry("nivel2_pasillo", "tecnico_taller"),
            Map.entry("nivel2_biblioteca", "profesor_estricto"),
            Map.entry("nivel3_pasillo", "guardia_campus"),
            Map.entry("nivel3_oficinas_administrativas", "guardia_campus"),
            Map.entry("nivel3_aula", "asistente_administrativo"),
            Map.entry("nivel3_auditorio", "asistente_administrativo"));
    /** Dónde está el jefe de cada facultad. */
    private static final Map<Integer, String> ESCENARIO_DEL_JEFE = Map.of(
            1, "nivel1_laboratorio_computacion",
            2, "nivel2_laboratorio_ingenieria",
            3, "nivel3_oficina_direccion");
    /** PROVISIONAL: puntos de aparición libres de muros en todos los escenarios. */
    private static final List<Vector2> APARICIONES = List.of(new Vector2(600, 130), new Vector2(600, 350));

    private Map<String, List<Enemigo>> poblarEnemigos() {
        Map<String, List<Enemigo>> resultado = new HashMap<>();
        COMUNES_POR_ESCENARIO.forEach((escenario, idEntidad) -> {
            List<Enemigo> lista = resultado.computeIfAbsent(escenario, k -> new ArrayList<>());
            for (Vector2 aparicion : APARICIONES) {
                lista.add(CatalogoEnemigos.crearEnemigo(idEntidad, new Vector2(aparicion), bus));
            }
        });
        jefesPorNivel.forEach((nivel, jefe) -> {
            String escenario = ESCENARIO_DEL_JEFE.get(nivel);
            if (escenario != null && jefe != null) {
                resultado.computeIfAbsent(escenario, k -> new ArrayList<>()).add(jefe);
            }
        });
        enemigosExtra.forEach((escenario, lista) ->
                resultado.computeIfAbsent(escenario, k -> new ArrayList<>()).addAll(lista));
        return resultado;
    }

    private static Vector2 v(float x, float y) {
        return new Vector2(x, y);
    }
}
