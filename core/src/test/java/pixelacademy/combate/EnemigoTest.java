package pixelacademy.combate;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pixelacademy.combate.Dobles.*;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

class EnemigoTest {
    private BusDoble bus;
    private Enemigo enemigo;
    /** Jugador de prueba: salud 100, defensa 5 (RN-01). */
    private CombatienteDoble jugador;

    @BeforeEach
    void preparar() {
        bus = new BusDoble();
        enemigo = Dobles.estudiante(bus, new Vector2(0, 0), new AzarFijo(0.10f));
        jugador = new CombatienteDoble(100, 10, 5, new Vector2(500, 0), 0.40f);
    }

    private void ubicarJugador(float x) {
        jugador.restablecerEn(new Vector2(x, 0));
    }

    @Test
    void empiezaPatrullando() {
        assertEquals(EstadoEnemigo.PATRULLANDO, enemigo.getEstadoIA());
    }

    @Test
    void detectaA220Pixeles_RN26() {
        ubicarJugador(221);
        enemigo.actualizarComportamiento(0.016f, jugador);
        assertEquals(EstadoEnemigo.PATRULLANDO, enemigo.getEstadoIA());
        ubicarJugador(220);
        enemigo.actualizarComportamiento(0.016f, jugador);
        assertEquals(EstadoEnemigo.PERSIGUIENDO, enemigo.getEstadoIA());
    }

    @Test
    void persigueAcercandoseAlJugador_rfen2() {
        ubicarJugador(200);
        enemigo.actualizarComportamiento(0.016f, jugador); // detecta
        enemigo.actualizarComportamiento(0.5f, jugador);   // 100 px/s × 0,5 s
        assertEquals(new Vector2(50, 0), enemigo.getPosicion());
    }

    @Test
    void retornaSiElJugadorSeAlejaMasDe380YRecuperaSalud_RN26() {
        ubicarJugador(200);
        enemigo.actualizarComportamiento(0.016f, jugador);
        enemigo.actualizarComportamiento(1.0f, jugador);   // avanza 100 px
        enemigo.recibirAtaque(12);                         // 12 - 2 = 10 de daño
        ubicarJugador(481);                                // a 381 px del enemigo
        enemigo.actualizarComportamiento(0.016f, jugador);
        assertEquals(EstadoEnemigo.RETORNANDO, enemigo.getEstadoIA());
        for (int i = 0; i < 200 && enemigo.getEstadoIA() == EstadoEnemigo.RETORNANDO; i++) {
            enemigo.actualizarComportamiento(0.05f, jugador);
        }
        assertEquals(EstadoEnemigo.PATRULLANDO, enemigo.getEstadoIA());
        assertEquals(new Vector2(0, 0), enemigo.getPosicion());
        assertEquals(40, enemigo.getSaludActual());
    }

    @Test
    void atacaEnRangoConDanioNeto_RN23() {
        ubicarJugador(30);
        enemigo.actualizarComportamiento(0.016f, jugador); // detecta
        enemigo.actualizarComportamiento(0.016f, jugador); // ataca: máx(1, 8 × 1,0 - 5) = 3
        assertEquals(97, jugador.getSaludActual());
        enemigo.actualizarComportamiento(1.0f, jugador);   // aún en recarga (1,5 s)
        assertEquals(97, jugador.getSaludActual());
        enemigo.actualizarComportamiento(0.5f, jugador);
        assertEquals(94, jugador.getSaludActual());
    }

    @Test
    void sinObjetivoRetornaYNoAtaca_rfsc8() {
        ubicarJugador(30);
        enemigo.actualizarComportamiento(0.016f, jugador);
        enemigo.actualizarComportamiento(0.016f, null);
        assertEquals(EstadoEnemigo.RETORNANDO, enemigo.getEstadoIA());
        assertEquals(100, jugador.getSaludActual());
    }

    @Test
    void derrotaPublicaUnSoloEvento_rfen3_RN32() {
        enemigo.recibirDanio(100);
        enemigo.recibirDanio(100);
        enemigo.recibirAtaque(100);
        assertFalse(enemigo.verificarVida());
        assertEquals(1, bus.publicados.size());
    }

    @Test
    void elEventoEsEnemigoDerrotadoConElIdDeCatalogo_punto8() {
        enemigo.recibirDanio(100);
        assertTrue(bus.publicados.get(0).verificarCoincidencia(TipoEvento.ENEMIGO_DERROTADO, "estudiante_rival"));
    }

    @Test
    void unDerrotadoNoActua() {
        enemigo.recibirDanio(100);
        ubicarJugador(30);
        enemigo.actualizarComportamiento(0.016f, jugador);
        enemigo.actualizarComportamiento(0.016f, jugador);
        assertEquals(100, jugador.getSaludActual());
        assertFalse(enemigo.usarHabilidadEspecial(jugador));
    }

    @Test
    void sueltaBotinSegunProbabilidad_AnexoD1() {
        Enemigo conSuerte = Dobles.estudiante(bus, new Vector2(), new AzarFijo(0.39f));
        Enemigo sinSuerte = Dobles.estudiante(bus, new Vector2(), new AzarFijo(0.40f));
        conSuerte.recibirDanio(100);
        sinSuerte.recibirDanio(100);
        assertEquals(List.of("bebida_energetica"), conSuerte.botinPendiente());
        assertTrue(sinSuerte.botinPendiente().isEmpty());
    }

    @Test
    void entregaElBotinAlInventario_punto6() {
        InventarioDoble inventario = new InventarioDoble();
        enemigo.recibirDanio(100);
        assertTrue(enemigo.entregarBotin(inventario));
        assertEquals(List.of(List.of("bebida_energetica")), inventario.objetos);
        assertFalse(enemigo.tieneBotinPendiente());
        assertFalse(enemigo.entregarBotin(inventario), "no se entrega dos veces");
        assertEquals(1, inventario.idsEntrega.size());
    }

    @Test
    void siElInventarioEstaLlenoElBotinSigueEnElSuelo_RN32() {
        InventarioDoble inventario = new InventarioDoble();
        inventario.acepta = false;
        enemigo.recibirDanio(100);
        assertFalse(enemigo.entregarBotin(inventario));
        assertTrue(enemigo.tieneBotinPendiente());
        inventario.acepta = true;
        assertTrue(enemigo.entregarBotin(inventario));
        assertEquals(inventario.idsEntrega.get(0), inventario.idsEntrega.get(1),
                "el reintento usa el mismo idEntrega (RN-14)");
    }

    @Test
    void cadaDerrotaTieneUnIdEntregaDistinto_RN14() {
        InventarioDoble inventario = new InventarioDoble();
        enemigo.recibirDanio(100);
        enemigo.entregarBotin(inventario);
        enemigo.reiniciar();
        enemigo.recibirDanio(100);
        enemigo.entregarBotin(inventario);
        assertEquals(2, inventario.idsEntrega.size());
        assertNotEquals(inventario.idsEntrega.get(0), inventario.idsEntrega.get(1));
        assertEquals(2, bus.publicados.size(), "un evento por cada derrota válida");
    }

    @Test
    void reiniciarRestablecePosicionSaludYEstado_rfen4() {
        ubicarJugador(200);
        enemigo.actualizarComportamiento(0.016f, jugador);
        enemigo.actualizarComportamiento(1.0f, jugador);
        enemigo.recibirDanio(100);
        enemigo.reiniciar();
        assertTrue(enemigo.verificarVida());
        assertEquals(40, enemigo.getSaludActual());
        assertEquals(new Vector2(0, 0), enemigo.getPosicion());
        assertEquals(EstadoEnemigo.PATRULLANDO, enemigo.getEstadoIA());
    }

    @Test
    void validaElIdentificador_AnexoE12() {
        assertTrue(Enemigo.esIdentificadorValido("estudiante_rival"));
        assertFalse(Enemigo.esIdentificadorValido("Estudiante"));
        assertFalse(Enemigo.esIdentificadorValido("_rival"));
        assertFalse(Enemigo.esIdentificadorValido("doble__guion"));
        assertFalse(Enemigo.esIdentificadorValido("a".repeat(41)));
        assertThrows(IllegalArgumentException.class, () ->
                new Enemigo("mal id", "x", 10, 1, 1, 1f, new Vector2(), List.of(), 0f,
                        new HabilidadEnemigo("h", 1f, 10f, 1f), bus));
    }
}
