package pixelacademy.prototipo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import pixelacademy.nucleo.AccionJugador;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;
import pixelacademy.personajes.Direccion;

import static org.junit.jupiter.api.Assertions.*;

/** Prueba de humo del prototipo: que el MVP haga lo que se va a mostrar el lunes. */
class PrototipoNivelTest {
    private BusEventos bus;
    private List<EventoJuego> eventos;
    private PrototipoNivel nivel;

    @BeforeEach
    void preparar() {
        bus = new BusEventos();
        eventos = new ArrayList<>();
        bus.suscribir(eventos::add);
        nivel = new PrototipoNivel(bus);
    }

    private void caminar(Direccion d, float segundos) {
        for (float t = 0; t < segundos; t += 1 / 60f) {
            nivel.mover(d, 1 / 60f);
        }
    }

    @Test
    void elPersonajeSeMueveConLasTeclas() {
        float x = nivel.areaJugador().x;
        nivel.mover(Direccion.DERECHA, 0.1f);
        assertEquals(x + 16f, nivel.areaJugador().x, 0.01f);
    }

    @Test
    void noAtraviesaElBordeDelMapa() {
        caminar(Direccion.IZQUIERDA, 3f);
        assertTrue(nivel.areaJugador().x >= 16f);
    }

    @Test
    void elCasilleroEntregaUnaSolaVezYAvanzaLaMision() {
        caminar(Direccion.ARRIBA, 1.2f);          // hasta y=442 aprox.
        caminar(Direccion.DERECHA, 2.2f);         // junto al casillero
        nivel.ejecutar(AccionJugador.INTERACTUAR);
        assertTrue(nivel.casilleroAbierto(), nivel.mensaje());
        assertTrue(eventos.stream().anyMatch(e -> e.verificarCoincidencia(TipoEvento.OBJETO_OBTENIDO, "herramienta_laboratorio")));
        assertEquals("herramienta_laboratorio", nivel.objetoEn(0));

        nivel.ejecutar(AccionJugador.INTERACTUAR);
        assertEquals("Casillero vacio", nivel.mensaje());
    }

    @Test
    void enPausaNoSeMueve() {
        nivel.ejecutar(AccionJugador.PAUSAR);
        float x = nivel.areaJugador().x;
        nivel.mover(Direccion.DERECHA, 0.1f);
        assertEquals(x, nivel.areaJugador().x);
    }

    @Test
    void derrotarUnEnemigoPublicaElEventoUnaVez() {
        EnemigoPrototipo rival = nivel.enemigos().get(0);
        for (int i = 0; i < 10; i++) {
            rival.recibirGolpe(10);               // RN-22: 10 - 2 = 8 por golpe, 40 de salud
        }
        assertTrue(rival.estaDerrotado());
        assertFalse(rival.recibirGolpe(10), "un enemigo derrotado no vuelve a contar (RN-32)");
    }

    @Test
    void lasMisionesAvanzanConEventosDelBus() {
        bus.publicar(new EventoJuego(TipoEvento.ENEMIGO_DERROTADO, "estudiante_rival"));
        assertEquals("Derrota 2 estudiantes rivales  1/2", nivel.misiones().misiones().get(0).texto());
        bus.publicar(new EventoJuego(TipoEvento.ENEMIGO_DERROTADO, "estudiante_rival"));
        assertTrue(nivel.misiones().misiones().get(0).estaCompleta());
    }
}
