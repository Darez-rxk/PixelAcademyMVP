package pixelacademy.combate;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pixelacademy.combate.Dobles.*;
import pixelacademy.misiones.Recompensa;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

class SistemaCombateTest {
    private BusDoble bus;
    private PersonajeDoble personaje;   // queda en (0, 0)
    private EscenarioDoble escenario;
    private SistemaCombate sistema;

    @BeforeEach
    void preparar() {
        bus = new BusDoble();
        personaje = new PersonajeDoble();
        escenario = new EscenarioDoble();
        sistema = new SistemaCombate(List.of());
    }

    private Enemigo enemigoEn(float x) {
        Enemigo e = Dobles.estudiante(bus, new Vector2(x, 0), new AzarFijo(0.9f));
        escenario.enemigos.add(e);
        return e;
    }

    @Test
    void elAtaqueBasicoGolpeaEnemigosA48Pixeles_rfsc5_RN22() {
        Enemigo cerca = enemigoEn(48);
        Enemigo lejos = enemigoEn(49);
        sistema.procesarAtaquePersonaje(personaje, escenario);
        assertEquals(32, cerca.getSaludActual(), "máx(1, 10 - 2) = 8");
        assertEquals(40, lejos.getSaludActual());
    }

    @Test
    void conArmaLaRecargaLaDecidePersonaje_AnexoC3() {
        personaje.recarga = 0.8f; // herramienta_laser
        Enemigo e = enemigoEn(10);
        sistema.procesarAtaquePersonaje(personaje, escenario);
        sistema.actualizar(0.5f, personaje, escenario);
        sistema.procesarAtaquePersonaje(personaje, escenario);
        assertEquals(32, e.getSaludActual(), "a los 0,5 s el láser sigue en recarga");
        sistema.actualizar(0.3f, personaje, escenario);
        sistema.procesarAtaquePersonaje(personaje, escenario);
        assertEquals(24, e.getSaludActual());
    }

    @Test
    void conArmaElAlcanceLoDecidePersonaje_AnexoC3() {
        personaje.alcance = 60f; // manual_algoritmos
        Enemigo a60 = enemigoEn(60);
        Enemigo a61 = enemigoEn(61);
        sistema.procesarAtaquePersonaje(personaje, escenario);
        assertEquals(32, a60.getSaludActual());
        assertEquals(40, a61.getSaludActual());
        assertEquals(SistemaCombate.ALCANCE_MAXIMO_ARMA, escenario.ultimoAlcancePedido);
    }

    @Test
    void elAtaqueUsaElCalculoDelPersonaje_conArma() {
        personaje.ataque = 22; // 10 + bono 12 del manual_algoritmos (lo calcula Personaje/Inventario)
        Enemigo e = enemigoEn(10);
        sistema.procesarAtaquePersonaje(personaje, escenario);
        assertEquals(20, e.getSaludActual());
    }

    @Test
    void elAtaqueRespetaLaRecargaDe040_RN25() {
        Enemigo e = enemigoEn(10);
        sistema.procesarAtaquePersonaje(personaje, escenario);
        sistema.procesarAtaquePersonaje(personaje, escenario);
        assertEquals(32, e.getSaludActual(), "el segundo ataque está en recarga");
        sistema.actualizar(0.40f, personaje, escenario);
        sistema.procesarAtaquePersonaje(personaje, escenario);
        assertEquals(24, e.getSaludActual());
    }

    @Test
    void cadaAtaqueQueTocaUnaBarricadaLeDaUnGolpe_RN28() {
        BarricadaDoble barricada = new BarricadaDoble();
        escenario.elementoCercano = barricada;
        sistema.procesarAtaquePersonaje(personaje, escenario);
        sistema.actualizar(0.40f, personaje, escenario);
        sistema.procesarAtaquePersonaje(personaje, escenario);
        assertEquals(2, barricada.golpes);
    }

    @Test
    void sinAccionesHabilitadasNoHayAtaque_CUCOM005alt2() {
        personaje.puedeActuar = false;
        Enemigo e = enemigoEn(10);
        BarricadaDoble barricada = new BarricadaDoble();
        escenario.elementoCercano = barricada;
        sistema.procesarAtaquePersonaje(personaje, escenario);
        assertEquals(40, e.getSaludActual());
        assertEquals(0, barricada.golpes);
    }

    @Test
    void losEnemigosAtacanAlPersonajeYPersonajesRecibeElDanio_rfsc7() {
        enemigoEn(30);
        sistema.actualizar(0.016f, personaje, escenario); // detecta
        sistema.actualizar(0.016f, personaje, escenario); // ataca
        assertEquals(List.of(3), personaje.daniosRecibidos, "máx(1, 8 - defensa 5 del personaje, RN-01)");
    }

    @Test
    void siElPersonajeNoPuedeActuarSeSuspendeLaHostilidad_rfsc8() {
        Enemigo e = enemigoEn(30);
        sistema.actualizar(0.016f, personaje, escenario); // persigue
        personaje.puedeActuar = false;
        sistema.actualizar(0.016f, personaje, escenario);
        sistema.actualizar(0.016f, personaje, escenario);
        assertTrue(sistema.estaHostilidadSuspendida());
        assertTrue(personaje.daniosRecibidos.isEmpty());
        assertNotEquals(EstadoEnemigo.PERSIGUIENDO, e.getEstadoIA());
    }

    @Test
    void laHostilidadVuelveCuandoPersonajesHabilitaLasAcciones_rfa9() {
        sistema.suspenderHostilidad();
        sistema.suspenderHostilidad(); // idempotente
        sistema.actualizar(0.016f, personaje, escenario);
        assertFalse(sistema.estaHostilidadSuspendida());
    }

    @Test
    void conHostilidadSuspendidaElJugadorNoAtaca() {
        Enemigo e = enemigoEn(10);
        sistema.suspenderHostilidad();
        sistema.procesarAtaquePersonaje(personaje, escenario);
        assertEquals(40, e.getSaludActual());
    }

    @Test
    void losEnemigosNoAtraviesanMuros_rfen2() {
        Enemigo e = enemigoEn(-200);           // persigue hacia x = 0
        escenario.muroEnX = -150f;             // muro entre el enemigo y el personaje
        sistema.actualizar(0.016f, personaje, escenario); // detecta
        sistema.actualizar(1.0f, personaje, escenario);   // querría avanzar 100 px
        assertEquals(new Vector2(-200, 0), e.getPosicion());
        escenario.muroEnX = Float.MAX_VALUE;
        sistema.actualizar(1.0f, personaje, escenario);
        assertEquals(new Vector2(-100, 0), e.getPosicion());
    }

    @Test
    void actualizaATodosLosEnemigosDelEscenario() {
        sistema.actualizar(0.016f, personaje, escenario);
        assertEquals(SistemaCombate.RADIO_TODO_EL_ESCENARIO, escenario.ultimoAlcancePedido);
    }

    @Test
    void habilitaJefePorSuId_rfjf13() {
        Jefe jefe = Dobles.profesor(bus, true);
        SistemaCombate conJefe = new SistemaCombate(List.of(jefe));
        assertFalse(conJefe.habilitarJefe("ingeniero_experto"));
        assertTrue(conJefe.habilitarJefe("profesor_programacion"));
        assertTrue(jefe.estaHabilitado());
    }

    @Test
    void laRecompensaHabilitarJefeHabilitaAlJefeCorrecto_punto9_rfjf13() {
        Jefe jefe = Dobles.profesor(bus, true);
        SistemaCombate conJefe = new SistemaCombate(List.of(jefe));
        assertFalse(conJefe.recibirRecompensa(
                new Recompensa("rec_jefe_n2", TipoRecompensa.HABILITAR_JEFE, "ingeniero_experto", 1)));
        assertFalse(conJefe.recibirRecompensa(
                new Recompensa("rec_xp", TipoRecompensa.EXPERIENCIA, "profesor_programacion", 50)));
        assertFalse(jefe.estaHabilitado());
        assertTrue(conJefe.recibirRecompensa(
                new Recompensa("rec_jefe_n1", TipoRecompensa.HABILITAR_JEFE, "profesor_programacion", 1)));
        assertTrue(jefe.estaHabilitado());
        assertFalse(conJefe.recibirRecompensa(null));
    }

    @Test
    void escuchaPersonajeDerrotadoDeCualquierPersonaje_rfsc8() {
        sistema.recibirEvento(new EventoJuego(TipoEvento.ENEMIGO_DERROTADO, "estudiante_rival"));
        assertFalse(sistema.estaHostilidadSuspendida());
        sistema.recibirEvento(new EventoJuego(TipoEvento.PERSONAJE_DERROTADO, "andres"));
        assertTrue(sistema.estaHostilidadSuspendida());
    }

    @Test
    void comoMaximoTresJefes_RN31() {
        Jefe j = Dobles.profesor(bus, false);
        assertThrows(IllegalArgumentException.class, () -> new SistemaCombate(List.of(j, j, j, j)));
    }

    @Test
    void toleraUnEscenarioSinEnemigos() {
        EscenarioDoble vacio = new EscenarioDoble() {
            @Override public List<Enemigo> buscarEnemigosEnRango(Vector2 p, float a) { return null; }
        };
        assertDoesNotThrow(() -> {
            sistema.actualizar(0.016f, personaje, vacio);
            sistema.procesarAtaquePersonaje(personaje, vacio);
        });
    }
}
