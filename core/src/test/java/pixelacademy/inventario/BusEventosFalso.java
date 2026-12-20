package pixelacademy.inventario;

import java.util.ArrayList;
import java.util.List;

import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;

/** Doble del bus (núcleo): guarda los eventos publicados. */
class BusEventosFalso extends BusEventos {
    final List<EventoJuego> publicados = new ArrayList<>();

    @Override
    public void publicar(EventoJuego evento) {
        publicados.add(evento);
    }
}
