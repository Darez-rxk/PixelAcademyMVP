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

class EscenarioTest {
    private BusEventosDoble bus;
    private PersonajeDoble personaje;

    @BeforeEach
    void preparar() {
        bus = new BusEventosDoble();
        personaje = new PersonajeDoble();
    }

    private Escenario escenarioCon(List<ElementoEscenario> elementos) {
        return new Escenario("lugar", "Lugar", 400, 300, true, elementos, List.of());
    }

    @Test
    void limitesJugables_rfmn1() {
        Escenario escenario = escenarioCon(List.of());
        assertTrue(escenario.verificarDentroDeLimites(v(0, 0)));
        assertTrue(escenario.verificarDentroDeLimites(v(400, 300)));
        assertFalse(escenario.verificarDentroDeLimites(v(-1, 10)));
        assertFalse(escenario.verificarDentroDeLimites(v(10, 301)));
    }

    @Test
    void obstaculosSolidos_rfmn2() {
        Escenario escenario = escenarioCon(List.of(
                new Muro("muro", v(100, 100), 50, 50),
                new ObstaculoPeligroso("trampa", v(300, 100), 20, 20, 0.07f)));
        assertTrue(escenario.verificarObstaculoSolido(v(120, 120)));
        assertFalse(escenario.verificarObstaculoSolido(v(305, 105)));
        assertFalse(escenario.verificarObstaculoSolido(v(10, 10)));
    }

    @Test
    void buscaElElementoMasCercano() {
        NPC npc = new NPC("npc", v(100, 100), 20, 20, "A", List.of("hola"));
        Casillero casillero = new Casillero("casillero", v(140, 100), 20, 20, List.of());
        Escenario escenario = escenarioCon(List.of(npc, casillero));
        assertSame(casillero, escenario.buscarElementoCercano(v(135, 110)));
        assertNull(escenario.buscarElementoCercano(v(380, 280)));
    }

    @Test
    void colisionConObstaculoPeligrosoAplicaDanio() {
        Escenario escenario = escenarioCon(List.of(new ObstaculoPeligroso("trampa", v(100, 100), 20, 20, 0.07f)));
        escenario.aplicarColisiones(personaje, v(90, 110), v(105, 110));
        assertEquals(List.of(0.07f), personaje.danioPorcentual);
    }

    @Test
    void empujaUnObjetoDesplazableSiElDestinoEstaLibre_rfeic19() {
        ObjetoDesplazable caja = new ObjetoDesplazable("caja", v(100, 100), 20, 20);
        Escenario escenario = escenarioCon(List.of(caja));
        escenario.aplicarColisiones(personaje, v(95, 110), v(101, 110));
        assertEquals(v(106, 100), caja.getPosicion());
        assertFalse(escenario.verificarObstaculoSolido(v(101, 110)));
    }

    @Test
    void noEmpujaContraUnMuroNiFueraDelMapa() {
        ObjetoDesplazable caja = new ObjetoDesplazable("caja", v(100, 100), 20, 20);
        Escenario escenario = escenarioCon(List.of(caja, new Muro("muro", v(121, 100), 20, 20)));
        escenario.aplicarColisiones(personaje, v(95, 110), v(101, 110));
        assertEquals(v(100, 100), caja.getPosicion());
        assertEquals("No se puede mover el objeto", caja.getUltimoMensaje());

        ObjetoDesplazable borde = new ObjetoDesplazable("borde", v(378, 100), 20, 20);
        Escenario otro = escenarioCon(List.of(borde));
        otro.aplicarColisiones(personaje, v(370, 110), v(379, 110));
        assertEquals(v(378, 100), borde.getPosicion());
    }

    @Test
    void reiniciarEnemigosRespetaJefesDerrotados_RN33() {
        EnemigoDoble comun = new EnemigoDoble();
        JefeDoble jefe = new JefeDoble();
        jefe.derrotado = true;
        Escenario escenario = new Escenario("lab", "Lab", 400, 300, true, List.of(), List.of(comun, jefe));
        escenario.reiniciarEnemigos();
        assertEquals(1, comun.reinicios);
        assertEquals(0, jefe.reinicios);
    }

    @Test
    void reinicioManualRestableceTodo_rfmn11() {
        EnemigoDoble comun = new EnemigoDoble();
        JefeDoble jefe = new JefeDoble();
        jefe.derrotado = true;
        Barricada barricada = new Barricada("barricada_a", v(10, 10), 20, 20, bus);
        barricada.recibirObjeto(new ObjetoDoble("barricada_a"));
        Escenario escenario = new Escenario("lab", "Lab", 400, 300, true, List.of(barricada), List.of(comun, jefe));
        escenario.restablecerTodo();
        assertEquals(1, jefe.reinicios);
        assertTrue(escenario.verificarObstaculoSolido(v(15, 15)));
    }

    @Test
    void admiteComoMaximoOchoComunesYUnJefe_RN27() {
        List<Enemigo> nueve = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            nueve.add(new EnemigoDoble());
        }
        assertThrows(IllegalArgumentException.class,
                () -> new Escenario("a", "A", 10, 10, true, List.of(), nueve));
        List<Enemigo> dosJefes = List.of(new JefeDoble(), new JefeDoble());
        assertThrows(IllegalArgumentException.class,
                () -> new Escenario("a", "A", 10, 10, true, List.of(), dosJefes));
    }

    @Test
    void buscaEnemigosVivosDentroDelAlcance_punto4() {
        EnemigoDoble cerca = new EnemigoDoble(v(100, 100));
        EnemigoDoble lejos = new EnemigoDoble(v(300, 100));
        EnemigoDoble derrotado = new EnemigoDoble(v(110, 100));
        derrotado.derrotado = true;
        Escenario escenario = new Escenario("a", "A", 400, 300, true, List.of(), List.of(cerca, lejos, derrotado));
        assertEquals(List.of(cerca), escenario.buscarEnemigosEnRango(v(130, 100), 48));
        assertTrue(escenario.buscarEnemigosEnRango(v(0, 300), 48).isEmpty());
        assertNotNull(escenario.buscarEnemigosEnRango(null, 48));
    }
}
