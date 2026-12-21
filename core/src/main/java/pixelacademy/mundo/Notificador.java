package pixelacademy.mundo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;

/**
 * Mensajes del nivel para la pantalla ("Nivel bloqueado"...) y reenvío de eventos al bus
 * («publica» reenvía al bus). Guarda la lista de eventos enviados.
 */
public class Notificador {
    private final List<String> eventos = new ArrayList<>();
    private final BusEventos busEventos;
    private String ultimoMensaje = "";

    public Notificador(BusEventos busEventos) {
        this.busEventos = busEventos;
    }

    /** Diagrama: +publicarEvento(evento). */
    public void publicarEvento(EventoJuego evento) {
        if (evento == null) {
            return;
        }
        eventos.add(String.valueOf(evento));
        if (busEventos != null) {
            busEventos.publicar(evento);
        }
    }

    /** Diagrama: +mostrarMensaje(texto). */
    public void mostrarMensaje(String texto) {
        ultimoMensaje = texto == null ? "" : texto;
    }

    public String getUltimoMensaje() {
        return ultimoMensaje;
    }

    public List<String> getEventos() {
        return Collections.unmodifiableList(eventos);
    }
}
