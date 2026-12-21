package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;
import pixelacademy.personajes.Personaje;

/**
 * Cambio de zona (rfef13): lleva al personaje del escenario de origen al de destino y
 * publica ZONA_INGRESADA con el id del destino (lo escuchan Misiones).
 */
public class TransicionZona {
    private final Escenarios zonaOrigen;
    private final Escenarios zonaDestino;
    private final BusEventos busEventos;

    public TransicionZona(Escenarios zonaOrigen, Escenarios zonaDestino, BusEventos busEventos) {
        if (zonaOrigen == null || zonaDestino == null || busEventos == null) {
            throw new IllegalArgumentException("Transición incompleta");
        }
        this.zonaOrigen = zonaOrigen;
        this.zonaDestino = zonaDestino;
        this.busEventos = busEventos;
    }

    /**
     * Diagrama: +trasladarPersonaje(). Ubica al personaje sin restablecer sus atributos
     * (Personaje.ubicarEn, RN-05) y publica ZONA_INGRESADA.
     */
    public void trasladarPersonaje(Personaje personaje, Vector2 posicionLlegada) {
        if (personaje != null) {
            personaje.ubicarEn(new Vector2(posicionLlegada));
        }
        busEventos.publicar(new EventoJuego(TipoEvento.ZONA_INGRESADA, zonaDestino.getId()));
    }

    public Escenarios getZonaOrigen() {
        return zonaOrigen;
    }

    public Escenarios getZonaDestino() {
        return zonaDestino;
    }
}
