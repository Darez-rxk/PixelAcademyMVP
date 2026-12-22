package pixelacademy.misiones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

/** Flujo completo con el catálogo de ejemplo del MVP y dobles para los cinco receptores. */
class GestorMisionesTest {
    /** Gradle corre las pruebas desde core/, así que el catálogo está en ../assets/datos/ (contrato v4). */
    static final String CATALOGO = Path.of("..", "assets", "datos", "catalogo_misiones.json").toString();

    private GestorMisiones gestor;
    private final Map<TipoRecompensa, ReceptorFalso> receptores = new EnumMap<>(TipoRecompensa.class);

    @BeforeEach
    void preparar() {
        gestor = new GestorMisiones();
        gestor.cargarCatalogo(CATALOGO);
        for (TipoRecompensa tipo : TipoRecompensa.values()) {
            ReceptorFalso receptor = new ReceptorFalso();
            receptores.put(tipo, receptor);
            gestor.registrarReceptor(tipo, receptor);
        }
        gestor.tomarNotificaciones();
    }

    private void derrotar(String id, int veces) {
        for (int i = 0; i < veces; i++) {
            gestor.recibirEvento(new EventoJuego(TipoEvento.ENEMIGO_DERROTADO, id));
        }
    }

    @Test
    void cargaElCatalogoConEstadosIniciales() {
        assertEquals(3, gestor.misiones().size());
        assertEquals(2, gestor.logros().size());
        assertEquals(EstadoMision.DISPONIBLE, gestor.buscar("MIS-001").estado());
        assertEquals(EstadoMision.BLOQUEADA, gestor.buscar("MIS-002").estado());
        assertTrue(gestor.registroInterno().contains("Catálogo de misiones cargado correctamente"));
    }

    @Test
    void activarMisionDisponibleLaMuestraEnElHud() {
        assertEquals(List.of(GestorMisiones.MSG_SIN_ACTIVAS), gestor.describirMisionesActivas());
        assertTrue(gestor.activarMision("MIS-001"));
        assertEquals(List.of("Nueva misión activa: Primer día en la facultad de sistemas"), gestor.tomarNotificaciones());
        assertEquals(List.of("Primer día en la facultad de sistemas", "  Derrota a estudiantes rivales: 0/3"),
                gestor.describirMisionesActivas());
    }

    @Test
    void activarMisionBloqueadaSeRechaza() {
        assertFalse(gestor.activarMision("MIS-002"));
        assertEquals(List.of(GestorMisiones.MSG_BLOQUEADA), gestor.tomarNotificaciones());
        assertFalse(gestor.activarMision("MIS-999"));
    }

    @Test
    void completarMisionEntregaRecompensasYDesbloqueaLaSiguiente() {
        gestor.activarMision("MIS-001");
        derrotar("estudiante_rival", 3);

        Mision mision = gestor.buscar("MIS-001");
        assertEquals(EstadoMision.RECLAMADA, mision.estado());
        assertEquals(1, receptores.get(TipoRecompensa.EXPERIENCIA).recibidas.size());
        assertEquals(50, receptores.get(TipoRecompensa.EXPERIENCIA).recibidas.get(0).getCantidad());
        assertEquals("tonico_vitalidad", receptores.get(TipoRecompensa.OBJETO).recibidas.get(0).getIdReferencia());
        assertEquals(EstadoMision.DISPONIBLE, gestor.buscar("MIS-002").estado());
        assertTrue(gestor.tomarNotificaciones().contains("¡Misión completada: Primer día en la facultad de sistemas!"));
    }

    @Test
    void inventarioLlenoDejaLaMisionCompletadaYPermiteReintentar() {
        receptores.get(TipoRecompensa.OBJETO).acepta = false;
        gestor.activarMision("MIS-001");
        derrotar("estudiante_rival", 3);

        Mision mision = gestor.buscar("MIS-001");
        assertEquals(EstadoMision.COMPLETADA, mision.estado(), "RN-18");
        assertTrue(gestor.tomarNotificaciones().contains(GestorMisiones.MSG_INVENTARIO_LLENO));
        assertTrue(receptores.get(TipoRecompensa.EXPERIENCIA).recibidas.isEmpty(), "se consulta primero al Inventario");

        receptores.get(TipoRecompensa.OBJETO).acepta = true;
        assertTrue(gestor.reclamarRecompensas(mision));
        assertEquals(EstadoMision.RECLAMADA, mision.estado());
        assertEquals(1, receptores.get(TipoRecompensa.OBJETO).recibidas.size());
        assertEquals(1, receptores.get(TipoRecompensa.EXPERIENCIA).recibidas.size());
    }

    @Test
    void noSeReclamaDosVeces() {
        gestor.activarMision("MIS-001");
        derrotar("estudiante_rival", 3);
        assertFalse(gestor.reclamarRecompensas(gestor.buscar("MIS-001")));
        assertTrue(gestor.registroInterno().contains(GestorMisiones.MSG_YA_RECLAMADA));
        assertEquals(1, receptores.get(TipoRecompensa.EXPERIENCIA).recibidas.size());
    }

    @Test
    void noSeReclamaUnaMisionSinCompletar() {
        assertFalse(gestor.reclamarRecompensas(gestor.buscar("MIS-001")));
        assertFalse(gestor.reclamarRecompensas(null));
    }

    @Test
    void sinReceptorRegistradoLaMisionQuedaCompletada() {
        GestorMisiones sinReceptores = new GestorMisiones();
        sinReceptores.cargarCatalogo(CATALOGO);
        sinReceptores.activarMision("MIS-001");
        for (int i = 0; i < 3; i++) {
            sinReceptores.recibirEvento(Fabrica.rivalDerrotado());
        }
        assertEquals(EstadoMision.COMPLETADA, sinReceptores.buscar("MIS-001").estado());
    }

    @Test
    void cadenaCompletaHastaElJefe() {
        gestor.activarMision("MIS-001");
        derrotar("estudiante_rival", 3);
        assertTrue(gestor.activarMision("MIS-002"));
        derrotar("ayudante_catedra", 2);
        gestor.recibirEvento(new EventoJuego(TipoEvento.OBJETO_OBTENIDO, "bebida_energetica"));
        assertEquals(EstadoMision.RECLAMADA, gestor.buscar("MIS-002").estado());
        assertEquals("doble_salto", receptores.get(TipoRecompensa.PODER).recibidas.get(0).getIdReferencia());
        assertEquals("profesor_programacion",
                receptores.get(TipoRecompensa.HABILITAR_JEFE).recibidas.get(0).getIdReferencia());

        assertTrue(gestor.activarMision("MIS-003"));
        gestor.recibirEvento(new EventoJuego(TipoEvento.JEFE_DERROTADO, "profesor_programacion"));
        assertEquals(EstadoMision.RECLAMADA, gestor.buscar("MIS-003").estado());
        assertTrue(gestor.buscarLogro("LOG-002").estaDesbloqueado());
    }

    @Test
    void logroConPremioSeEntregaUnaVez() {
        derrotar("estudiante_rival", 7);
        List<String> avisos = gestor.tomarNotificaciones();
        assertEquals(1, avisos.stream().filter(a -> a.equals("¡Logro desbloqueado: Cazador de rivales!")).count());
        assertEquals(1, receptores.get(TipoRecompensa.OBJETO).recibidas.size());
        assertEquals("log_001_1", receptores.get(TipoRecompensa.OBJETO).recibidas.get(0).getId());
    }

    @Test
    void calcularProgresoUsaLasMisionesDelGestor() {
        gestor.activarMision("MIS-001");
        derrotar("estudiante_rival", 3);
        Progreso progreso = new Progreso();
        gestor.calcularProgreso(progreso, List.of(new NivelFalso(true, false)));
        assertEquals(23.3f, progreso.getPorcentajeNivel());   // 0,7 × 1/3 × 100
    }

    @Test
    void registrarReceptorOtraVezReemplazaAlAnterior() {
        ReceptorFalso nuevo = new ReceptorFalso();
        gestor.registrarReceptor(TipoRecompensa.EXPERIENCIA, nuevo);
        gestor.activarMision("MIS-001");
        derrotar("estudiante_rival", 3);
        assertEquals(1, nuevo.recibidas.size());
        assertTrue(receptores.get(TipoRecompensa.EXPERIENCIA).recibidas.isEmpty());
    }

    @Test
    void idsDeRecompensaCumplenElFormatoDeEntidad() {
        gestor.activarMision("MIS-001");
        derrotar("estudiante_rival", 3);
        for (Recompensa r : receptores.get(TipoRecompensa.OBJETO).recibidas) {
            assertTrue(ValidadorIdentificadores.esEntidadValida(r.getId()), r.getId());
        }
        assertEquals("mis_001_2", receptores.get(TipoRecompensa.OBJETO).recibidas.get(0).getId());
    }

    @Test
    void eventoNuloSeIgnora() {
        gestor.recibirEvento(null);
        assertTrue(gestor.registroInterno().contains("Error: evento de juego no válido"));
        assertTrue(gestor.tomarNotificaciones().isEmpty());
    }
}
