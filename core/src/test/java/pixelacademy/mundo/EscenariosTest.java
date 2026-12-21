package pixelacademy.mundo;

import static org.junit.jupiter.api.Assertions.*;
import static pixelacademy.mundo.Dobles.v;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pixelacademy.combate.Enemigo;
import pixelacademy.mundo.Dobles.BusEventosDoble;
import pixelacademy.mundo.Dobles.EnemigoDoble;
import pixelacademy.mundo.Dobles.JefeDoble;
import pixelacademy.mundo.Dobles.ObjetoDoble;
import pixelacademy.mundo.Dobles.PersonajeDoble;

/** Escenarios y ControladorEscenarios (validarDesplazamiento, EstadoElemento). */
class EscenariosTest {
    private BusEventosDoble bus;
    private PersonajeDoble personaje;
    private ControladorEscenarios controlador;

    @BeforeEach
    void preparar() {
        bus = new BusEventosDoble();
        personaje = new PersonajeDoble();
        controlador = new ControladorEscenarios(bus);
    }

    private Escenarios escenario() {
        return new Escenarios("lugar", "Lugar", new Mapa(400, 300), true, List.of());
    }

    /** Pone el escenario como actual del controlador. */
    private Escenarios enJuego(Escenarios escenario) {
        controlador.vincular(List.of(escenario));
        return escenario;
    }

    @Test
    void limitesDelMapa_rfmn1() {
        Escenarios e = escenario();
        assertTrue(e.verificarDentroDeLimites(v(0, 0)));
        assertTrue(e.verificarDentroDeLimites(v(400, 300)));
        assertFalse(e.verificarDentroDeLimites(v(-1, 10)));
        assertFalse(e.verificarDentroDeLimites(v(10, 301)));
        assertEquals(400, e.cargarMapa().getAncho());
    }

    @Test
    void obstaculosSolidos_rfmn2() {
        Escenarios e = escenario()
                .agregar(new Muro("muro", v(100, 100), 50, 50))
                .agregar(new Trampa("trampa", v(300, 100), 20, 20))
                .agregar(new NPC("npc", v(200, 200), 20, 20, "A", "hola"));
        assertTrue(e.verificarObstaculoSolido(v(120, 120)));
        assertTrue(e.verificarObstaculoSolido(v(205, 205)));
        assertFalse(e.verificarObstaculoSolido(v(305, 105)));   // lo peligroso se pisa
        assertFalse(e.verificarObstaculoSolido(v(10, 10)));
    }

    @Test
    void obtenerElementoDevuelveElMasCercanoConElQueSePuedeActuar() {
        NPC npc = new NPC("npc", v(100, 100), 20, 20, "A", "hola");
        Casillero casillero = new Casillero("casillero", v(140, 100), 20, 20, List.of());
        Barricada barricada = new Barricada("barricada", v(300, 100), 20, 20, bus);
        Escenarios e = escenario().agregar(npc).agregar(casillero).agregar(barricada)
                .agregar(new Muro("muro", v(330, 100), 20, 20));
        assertSame(casillero, e.obtenerElemento(v(135, 110)));
        assertSame(barricada, e.obtenerElemento(v(325, 110)));   // el muro no se "usa"
        assertNull(e.obtenerElemento(v(380, 280)));
    }

    @Test
    void validarDesplazamientoGuardaLaPosicionSiguiente() {
        enJuego(escenario().agregar(new Muro("muro", v(100, 100), 50, 50)));
        assertTrue(controlador.validarDesplazamiento(v(10, 10)));
        assertEquals(v(10, 10), controlador.getPosicionSiguiente());
        assertFalse(controlador.validarDesplazamiento(v(120, 120)));
        assertFalse(controlador.validarDesplazamiento(v(500, 10)));
        assertEquals(v(10, 10), controlador.getPosicionSiguiente());
    }

    @Test
    void pisarUnElementoPeligrosoAplicaDanio_rfeic20() {
        enJuego(escenario().agregar(new Trampa("trampa", v(100, 100), 20, 20)));
        assertTrue(controlador.validarDesplazamiento(personaje, v(90, 110), v(105, 110)));
        assertEquals(List.of(0.07f), personaje.danioPorcentual);
    }

    @Test
    void empujaUnObjetoDesplazableYElJugadorAvanza_rfeic19() {
        ObjetoDesplazable caja = new ObjetoDesplazable("caja", v(100, 100), 20, 20);
        enJuego(escenario().agregar(caja));
        assertTrue(controlador.validarDesplazamiento(personaje, v(95, 110), v(101, 110)));
        assertEquals(v(106, 100), caja.getPosicion());
        assertEquals("x=106.0,y=100.0", controlador.getEstadoElemento().consultarEstado("caja"));
    }

    @Test
    void noEmpujaContraUnMuroNiFueraDelMapa() {
        ObjetoDesplazable caja = new ObjetoDesplazable("caja", v(100, 100), 20, 20);
        enJuego(escenario().agregar(caja).agregar(new Muro("muro", v(121, 100), 20, 20)));
        assertFalse(controlador.validarDesplazamiento(personaje, v(95, 110), v(101, 110)));
        assertEquals(v(100, 100), caja.getPosicion());
        assertEquals("No se puede mover el objeto", caja.getUltimoMensaje());

        ObjetoDesplazable borde = new ObjetoDesplazable("borde", v(378, 100), 20, 20);
        Escenarios otro = new Escenarios("otro", "Otro", new Mapa(400, 300), true, List.of()).agregar(borde);
        assertFalse(borde.desplazar(v(9, 0)));
        assertEquals(v(378, 100), borde.getPosicion());
        assertNotNull(otro);
    }

    @Test
    void losCambiosDeLosElementosQuedanEnEstadoElemento_rfef12() {
        Puerta puerta = new Puerta("puerta", v(0, 0), 40, 10);
        Barricada barricada = new Barricada("barricada", v(100, 0), 20, 20, bus);
        enJuego(escenario().agregar(puerta).agregar(barricada));
        puerta.interactuar(personaje);
        barricada.recibirObjeto(new ObjetoDoble("barricada"));
        EstadoElemento estado = controlador.getEstadoElemento();
        assertEquals("abierta", estado.consultarEstado("puerta"));
        assertEquals("rota", estado.consultarEstado("barricada"));
        controlador.reiniciar();
        assertEquals("", estado.consultarEstado("puerta"));
    }

    @Test
    void reiniciarEnemigosRespetaJefesDerrotados_RN33() {
        EnemigoDoble comun = new EnemigoDoble();
        JefeDoble jefe = new JefeDoble();
        jefe.derrotado = true;
        Escenarios e = new Escenarios("lab", "Lab", new Mapa(400, 300), true, List.of(comun, jefe));
        e.reiniciarEnemigos();
        assertEquals(1, comun.reinicios);
        assertEquals(0, jefe.reinicios);
    }

    @Test
    void restablecerElementosVuelveAlEstadoInicial_rfmn11() {
        Barricada barricada = new Barricada("barricada_a", v(10, 10), 20, 20, bus);
        barricada.recibirObjeto(new ObjetoDoble("barricada_a"));
        Escenarios e = escenario().agregar(barricada);
        assertFalse(e.verificarObstaculoSolido(v(15, 15)));
        e.restablecerElementos();
        assertTrue(e.verificarObstaculoSolido(v(15, 15)));
    }

    @Test
    void admiteComoMaximoOchoComunesYUnJefe_RN27() {
        List<Enemigo> nueve = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            nueve.add(new EnemigoDoble());
        }
        assertThrows(IllegalArgumentException.class,
                () -> new Escenarios("a", "A", new Mapa(10, 10), true, nueve));
        List<Enemigo> dosJefes = List.of(new JefeDoble(), new JefeDoble());
        assertThrows(IllegalArgumentException.class,
                () -> new Escenarios("a", "A", new Mapa(10, 10), true, dosJefes));
    }

    @Test
    void buscaEnemigosVivosDentroDelAlcance_punto4() {
        EnemigoDoble cerca = new EnemigoDoble(v(100, 100));
        EnemigoDoble lejos = new EnemigoDoble(v(300, 100));
        EnemigoDoble derrotado = new EnemigoDoble(v(110, 100));
        derrotado.derrotado = true;
        Escenarios e = new Escenarios("a", "A", new Mapa(400, 300), true, List.of(cerca, lejos, derrotado));
        assertEquals(List.of(cerca), e.buscarEnemigosEnRango(v(130, 100), 48));
        assertTrue(e.buscarEnemigosEnRango(v(0, 300), 48).isEmpty());
        assertNotNull(e.buscarEnemigosEnRango(null, 48));
    }
}
