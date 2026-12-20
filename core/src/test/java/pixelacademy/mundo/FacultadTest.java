package pixelacademy.mundo;

import static org.junit.jupiter.api.Assertions.*;
import static pixelacademy.mundo.Dobles.v;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.misiones.Recompensa;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.mundo.Dobles.BusEventosDoble;
import pixelacademy.mundo.Dobles.EnemigoDoble;
import pixelacademy.mundo.Dobles.JefeDoble;
import pixelacademy.mundo.Dobles.ObjetoDoble;
import pixelacademy.mundo.Dobles.PersonajeDoble;

/** Facultad (= nivel) y ControladorNivel con AccesoNivel, Registro, ReinicioNivel y GestorPosicionJugador. */
class FacultadTest {
    private BusEventosDoble bus;
    private PersonajeDoble personaje;
    private JefeDoble jefe;
    private EnemigoDoble comun;
    private Escenarios lab;
    private ControladorNivel controlador;

    @BeforeEach
    void preparar() {
        bus = new BusEventosDoble();
        personaje = new PersonajeDoble();
        jefe = new JefeDoble();
        comun = new EnemigoDoble();
        lab = new Escenarios("lab", "Lab", new Mapa(400, 300), true, List.of(comun, jefe));
        controlador = new ControladorNivel(bus);
    }

    private Facultad facultad(boolean desbloqueada, Vector2 inicio, Escenarios... escenarios) {
        List<Escenarios> lista = escenarios.length == 0 ? List.of(lab) : List.of(escenarios);
        Facultad f = new Facultad(1, "Sistemas", inicio, lista, jefe, desbloqueada, controlador, bus);
        f.crear();
        return f;
    }

    @Test
    void nivelBloqueadoNoSePuedeIngresar_rfmn3() {
        Facultad f = facultad(false, v(10, 10));
        assertInstanceOf(NIVELBloqueado.class, controlador.getAcceso(f));
        assertFalse(f.verificarIngreso());
        assertFalse(controlador.ingresarNivel(f));
        assertEquals("Nivel bloqueado", controlador.getNotificador().getUltimoMensaje());
        controlador.desbloquear(f);
        assertInstanceOf(NIVELDesbloqueado.class, controlador.getAcceso(f));
        assertTrue(controlador.ingresarNivel(f));
        assertSame(f, controlador.getNivelEnCurso());
        assertEquals(ControladorNivel.EN_CURSO, controlador.getEstadoPartida());
    }

    @Test
    void victoriaSoloConElJefeFinalDerrotado_rfmn5_RN31() {
        Facultad f = facultad(true, v(10, 10));
        controlador.ingresarNivel(f);
        assertFalse(controlador.verificarVictoria());
        controlador.completarNivel();
        assertFalse(f.verificarCompletado());
        jefe.derrotado = true;
        assertTrue(f.evaluarVictoria());
        controlador.completarNivel();
        controlador.completarNivel();
        assertTrue(controlador.getRegistro().verificarCompletado(f));
        assertEquals(List.of("Nivel 1 · Sistemas: completado"), controlador.getRegistro().listarEstadoNiveles());
        assertEquals("COMPLETADO", controlador.consultarEstado(f));
    }

    @Test
    void desbloquearNoBorraElCompletado_RN42() {
        Facultad f = facultad(true, v(10, 10));
        controlador.ingresarNivel(f);
        jefe.derrotado = true;
        controlador.completarNivel();
        controlador.desbloquear(f);
        assertEquals("COMPLETADO", controlador.consultarEstado(f));
    }

    @Test
    void reubicarTrasDerrotaReapareceYReiniciaComunes_rfmn4_rfmn10_RN41() {
        Facultad f = facultad(true, v(64, 240));
        controlador.ingresarNivel(f);
        jefe.derrotado = true;
        personaje.derrotado = true;
        controlador.reubicarJugador(personaje);
        assertEquals(List.of(v(64, 240)), personaje.reapariciones);
        assertTrue(personaje.ubicaciones.isEmpty());
        assertEquals(1, comun.reinicios);
        assertEquals(0, jefe.reinicios);
        assertEquals(v(64, 240), controlador.getGestorPosicion().getPosicionActual());
    }

    @Test
    void alIngresarUbicaSinRestablecerAtributos_rfmn4_RN05() {
        Facultad f = facultad(true, v(64, 240));
        controlador.ingresarNivel(f);
        controlador.reubicarJugador(personaje);
        assertEquals(List.of(v(64, 240)), personaje.ubicaciones);
        assertTrue(personaje.reapariciones.isEmpty());
    }

    @Test
    void sinPuntoDeInicioAvisa() {
        Facultad f = facultad(true, null);
        controlador.ingresarNivel(f);
        controlador.reubicarJugador(personaje);
        assertTrue(personaje.ubicaciones.isEmpty());
        assertEquals("Punto de inicio no definido", controlador.getNotificador().getUltimoMensaje());
    }

    @Test
    void reinicioManualRestableceElementosYJefe_rfmn11_RN33() {
        Barricada barricada = new Barricada("barricada", v(10, 10), 20, 20, bus);
        lab.agregar(barricada);
        Facultad f = facultad(true, v(64, 240));
        controlador.ingresarNivel(f);
        barricada.recibirObjeto(new ObjetoDoble("barricada"));
        jefe.derrotado = true;
        controlador.reiniciarNivel();
        assertEquals(1, jefe.reiniciosCompletos);
        assertFalse(f.evaluarVictoria());
        assertFalse(barricada.estaRota());
        assertEquals("", f.getControladorEscenarios().getEstadoElemento().consultarEstado("barricada"));
        assertTrue(f.verificarIngreso());   // el reinicio no cambia el acceso
    }

    @Test
    void escenarioActualVuelveAlInicialAlReubicarYReiniciar() {
        Escenarios aula = new Escenarios("aula", "Aula", new Mapa(100, 100), true, List.of());
        Facultad f = facultad(true, v(1, 1), lab, aula);
        ControladorEscenarios ce = f.getControladorEscenarios();
        ce.agregarPuntoConexion(new Permitido(lab, v(5, 5), aula, v(50, 50)));
        controlador.ingresarNivel(f);
        assertSame(lab, f.getEscenarioActual());
        assertTrue(ce.usarPuntoConexion(ce.buscarPuntoConexionCercano(v(5, 5)), personaje));
        assertSame(aula, f.getEscenarioActual());
        controlador.reubicarJugador(personaje);
        assertSame(lab, f.getEscenarioActual());
        ce.usarPuntoConexion(ce.buscarPuntoConexionCercano(v(5, 5)), personaje);
        controlador.reiniciarNivel();
        assertSame(lab, f.getEscenarioActual());
    }

    @Test
    void recompensaDesbloqueoZonaDesbloqueaElEscenario_punto9_rfef15() {
        Escenarios oficina = new Escenarios("nivel3_oficina_direccion", "Oficina", new Mapa(10, 10), false, List.of());
        Facultad f = facultad(true, v(1, 1), lab, oficina);
        assertFalse(f.recibirRecompensa(new Recompensa("r1", TipoRecompensa.OBJETO, "nivel3_oficina_direccion", 1)));
        assertFalse(f.recibirRecompensa(new Recompensa("r2", TipoRecompensa.DESBLOQUEO_ZONA, "otro_lugar", 1)));
        assertFalse(oficina.verificarDesbloqueado());
        assertTrue(f.recibirRecompensa(new Recompensa("r3", TipoRecompensa.DESBLOQUEO_ZONA, "nivel3_oficina_direccion", 1)));
        assertTrue(oficina.verificarDesbloqueado());
        assertFalse(f.recibirRecompensa(null));
    }

    @Test
    void eliminarSacaElNivelDelControlador() {
        Facultad f = facultad(true, v(1, 1));
        controlador.ingresarNivel(f);
        f.eliminar();
        assertNull(controlador.getAcceso(f));
        assertNull(controlador.getNivelEnCurso());
        assertFalse(f.verificarIngreso());
    }

    @Test
    void notificadorReenviaAlBus() {
        Notificador n = controlador.getNotificador();
        n.publicarEvento(new pixelacademy.nucleo.EventoJuego(pixelacademy.nucleo.TipoEvento.ZONA_INGRESADA, "lab"));
        assertEquals(1, bus.publicados.size());
        assertEquals(1, n.getEventos().size());
    }
}
