package pixelacademy.mundo;

import static org.junit.jupiter.api.Assertions.*;
import static pixelacademy.mundo.Dobles.v;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pixelacademy.mundo.Dobles.BusEventosDoble;
import pixelacademy.mundo.Dobles.PersonajeDoble;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

/** PuntosConexion (Permitido, Restringido), TransicionZona y ControladorEscenarios.usarPuntoConexion. */
class PuntosConexionTest {
    private BusEventosDoble bus;
    private PersonajeDoble personaje;
    private ControladorEscenarios controlador;
    private Escenarios pasillo;
    private Escenarios aula;

    @BeforeEach
    void preparar() {
        bus = new BusEventosDoble();
        personaje = new PersonajeDoble();
        controlador = new ControladorEscenarios(bus);
        pasillo = new Escenarios("pasillo", "Pasillo", new Mapa(400, 300), true, List.of());
        aula = new Escenarios("aula", "Aula", new Mapa(400, 300), true, List.of());
    }

    @Test
    void permitidoSeCruzaYPublicaZonaIngresada_rfef13() {
        Permitido punto = new Permitido(pasillo, v(10, 10), aula, v(50, 50));
        controlador.vincular(List.of(pasillo, aula));
        controlador.agregarPuntoConexion(punto);
        assertTrue(punto.verificarAcceso());
        assertTrue(controlador.usarPuntoConexion(punto, personaje));
        assertSame(aula, controlador.getEscenarioActual());
        assertEquals(List.of(v(50, 50)), personaje.ubicaciones);
        assertTrue(personaje.reapariciones.isEmpty());
        assertEquals(1, bus.publicados.size());
        assertTrue(bus.publicados.get(0).verificarCoincidencia(TipoEvento.ZONA_INGRESADA, "aula"));
    }

    @Test
    void restringidoEsperaQueLaPuertaEsteAbierta_rfef14() {
        Puerta puerta = new Puerta("puerta_aula", v(100, 100), 40, 10);
        pasillo.agregar(puerta);
        Restringido punto = new Restringido(pasillo, v(110, 110), aula, v(50, 50), "puerta_aula");
        controlador.vincular(List.of(pasillo, aula));

        assertFalse(punto.verificarAcceso());
        assertFalse(controlador.usarPuntoConexion(punto, personaje));
        assertTrue(bus.publicados.isEmpty());
        assertTrue(personaje.ubicaciones.isEmpty());

        puerta.interactuar(personaje);
        assertTrue(punto.verificarAcceso());
    }

    @Test
    void restringidoPorBarricadaEsperaQueSeRompa() {
        Barricada barricada = new Barricada("barricada", v(100, 100), 20, 40, bus);
        pasillo.agregar(barricada);
        Restringido punto = new Restringido(pasillo, v(130, 110), aula, v(50, 50), "barricada");
        assertFalse(punto.verificarAcceso());
        barricada.recibirGolpe();
        barricada.recibirGolpe();
        barricada.recibirGolpe();
        assertTrue(punto.verificarAcceso());
    }

    @Test
    void destinoNoDesbloqueadoRestringeElAcceso_rfef15() {
        Escenarios oficina = new Escenarios("oficina", "Oficina", new Mapa(400, 300), false, List.of());
        Permitido punto = new Permitido(pasillo, v(10, 10), oficina, v(50, 50));
        assertFalse(punto.verificarAcceso());
        oficina.desbloquear();
        assertTrue(punto.verificarAcceso());
    }

    @Test
    void soloSeUsanPuntosDelEscenarioActual() {
        Permitido desdeAula = new Permitido(aula, v(10, 10), pasillo, v(50, 50));
        controlador.vincular(List.of(pasillo, aula));
        controlador.agregarPuntoConexion(desdeAula);
        assertNull(controlador.buscarPuntoConexionCercano(v(10, 10)));
        assertFalse(controlador.usarPuntoConexion(desdeAula, personaje));
    }

    @Test
    void encuentraElPuntoCercano() {
        Permitido punto = new Permitido(pasillo, v(390, 150), aula, v(10, 150));
        controlador.vincular(List.of(pasillo, aula));
        controlador.agregarPuntoConexion(punto);
        assertSame(punto, controlador.buscarPuntoConexionCercano(v(380, 150)));
        assertNull(controlador.buscarPuntoConexionCercano(v(100, 150)));
        assertEquals(List.of(punto), controlador.getPuntosConexion());
    }

    @Test
    void transicionZonaTrasladaYPublica() {
        new TransicionZona(pasillo, aula, bus).trasladarPersonaje(personaje, v(5, 5));
        assertEquals(List.of(v(5, 5)), personaje.ubicaciones);
        EventoJuego evento = bus.publicados.get(0);
        assertTrue(evento.verificarCoincidencia(TipoEvento.ZONA_INGRESADA, "aula"));
    }

    @Test
    void restringidoNecesitaCondicion() {
        assertThrows(IllegalArgumentException.class,
                () -> new Restringido(pasillo, v(0, 0), aula, v(0, 0), " "));
    }
}
