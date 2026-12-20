package pixelacademy.personajes;

import java.util.ArrayList;
import java.util.List;

import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

/** Doble del bus de eventos (Módulo 0): guarda lo publicado para verificarlo. */
class BusEventosEspia extends BusEventos {
    private final List<EventoJuego> publicados = new ArrayList<>();

    @Override
    public void publicar(EventoJuego evento) {
        publicados.add(evento);
    }

    int vecesPublicado(TipoEvento tipo, String idReferencia) {
        int veces = 0;
        for (EventoJuego evento : publicados) {
            if (evento.verificarCoincidencia(tipo, idReferencia)) {
                veces++;
            }
        }
        return veces;
    }

    int totalPublicados() {
        return publicados.size();
    }
}
