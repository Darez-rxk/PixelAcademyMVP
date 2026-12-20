package pixelacademy.nucleo;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BusEventosTest {

    /** Doble: guarda lo que recibe. */
    static class ObservadorEspia implements ObservadorEventos {
        final List<EventoJuego> recibidos = new ArrayList<>();

        @Override
        public void recibirEvento(EventoJuego evento) {
            recibidos.add(evento);
        }
    }

    private final EventoJuego evento = new EventoJuego(TipoEvento.OBJETO_OBTENIDO, "bebida_energetica");

    @Test
    void entregaElEventoATodosLosSuscriptores() {
        BusEventos bus = new BusEventos();
        ObservadorEspia a = new ObservadorEspia();
        ObservadorEspia b = new ObservadorEspia();
        bus.suscribir(a);
        bus.suscribir(b);

        bus.publicar(evento);

        assertEquals(List.of(evento), a.recibidos);
        assertEquals(List.of(evento), b.recibidos);
    }

    @Test
    void suscribirDosVecesNoDuplicaLaEntrega() {
        BusEventos bus = new BusEventos();
        ObservadorEspia a = new ObservadorEspia();
        bus.suscribir(a);
        bus.suscribir(a);

        bus.publicar(evento);

        assertEquals(1, a.recibidos.size());
    }

    @Test
    void publicarSinSuscriptoresNoFalla() {
        assertDoesNotThrow(() -> new BusEventos().publicar(evento));
    }

    @Test
    void unObservadorPuedeSuscribirAOtroMientrasRecibe() {
        BusEventos bus = new BusEventos();
        ObservadorEspia tardio = new ObservadorEspia();
        bus.suscribir(e -> bus.suscribir(tardio));

        bus.publicar(evento);
        assertTrue(tardio.recibidos.isEmpty(), "el nuevo suscriptor recibe desde el siguiente evento");

        bus.publicar(evento);
        assertEquals(1, tardio.recibidos.size());
    }

    @Test
    void rechazaNulos() {
        BusEventos bus = new BusEventos();
        assertThrows(NullPointerException.class, () -> bus.suscribir(null));
        assertThrows(NullPointerException.class, () -> bus.publicar(null));
    }
}
