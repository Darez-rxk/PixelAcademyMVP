package pixelacademy.mundo;

import static org.junit.jupiter.api.Assertions.*;
import static pixelacademy.mundo.Dobles.v;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pixelacademy.mundo.Dobles.BusEventosDoble;
import pixelacademy.mundo.Dobles.PersonajeDoble;

class PuntoConexionTest {
    private BusEventosDoble bus;
    private PersonajeDoble personaje;
    private Escenario destino;

    @BeforeEach
    void preparar() {
        bus = new BusEventosDoble();
        personaje = new PersonajeDoble();
        destino = new Escenario("aula", "Aula", 400, 300, true, List.of(), List.of());
    }

    @Test
    void sinCondicionSeCruzaYPublicaZonaIngresada_rfef13() {
        Escenario origen = new Escenario("pasillo", "Pasillo", 400, 300, true, List.of(), List.of());
        PuntoConexion punto = new PuntoConexion(v(10, 10), destino, v(50, 50), "", bus);
        origen.agregarPuntoConexion(punto);
        assertTrue(punto.verificarAcceso(personaje));
        punto.cruzar(personaje);
        assertEquals(1, bus.publicados.size());
        assertEquals(List.of(v(50, 50)), personaje.ubicaciones);
        assertTrue(personaje.reapariciones.isEmpty());
    }

    @Test
    void condicionDeAccesoEsperaQueLaPuertaEsteAbierta_rfef14() {
        Puerta puerta = new Puerta("puerta_aula", v(100, 100), 40, 10, false);
        Escenario origen = new Escenario("pasillo", "Pasillo", 400, 300, true, List.of(puerta), List.of());
        PuntoConexion punto = new PuntoConexion(v(110, 110), destino, v(50, 50), "puerta_aula", bus);
        origen.agregarPuntoConexion(punto);

        assertFalse(punto.verificarAcceso(personaje));
        punto.cruzar(personaje);
        assertTrue(bus.publicados.isEmpty());
        assertTrue(personaje.ubicaciones.isEmpty());

        puerta.interactuar(personaje);
        assertTrue(punto.verificarAcceso(personaje));
    }

    @Test
    void destinoNoDesbloqueadoRestringeElAcceso_rfef15() {
        Escenario bloqueado = new Escenario("oficina", "Oficina", 400, 300, false, List.of(), List.of());
        Escenario origen = new Escenario("pasillo", "Pasillo", 400, 300, true, List.of(), List.of());
        PuntoConexion punto = new PuntoConexion(v(10, 10), bloqueado, v(50, 50), null, bus);
        origen.agregarPuntoConexion(punto);
        assertFalse(punto.verificarAcceso(personaje));
        bloqueado.desbloquear();
        assertTrue(punto.verificarAcceso(personaje));
    }

    @Test
    void escenarioEncuentraElPuntoCercano() {
        Escenario origen = new Escenario("pasillo", "Pasillo", 400, 300, true, List.of(), List.of());
        PuntoConexion punto = new PuntoConexion(v(390, 150), destino, v(10, 150), "", bus);
        origen.agregarPuntoConexion(punto);
        assertSame(punto, origen.buscarPuntoConexionCercano(v(380, 150)));
        assertNull(origen.buscarPuntoConexionCercano(v(100, 150)));
    }
}
