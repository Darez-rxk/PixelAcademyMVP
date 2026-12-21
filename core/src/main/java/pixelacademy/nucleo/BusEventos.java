package pixelacademy.nucleo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Clase compartida congelada (contrato v3, punto 8). Patrón Observador.
 *
 * <p>Decisiones de diseño:</p>
 * <ul>
 *   <li>Quien publica no conoce a quien escucha (bajo acoplamiento, DIP):
 *       Combate publica ENEMIGO_DERROTADO sin saber que Misiones existe.</li>
 *   <li>Un mismo observador se suscribe una sola vez, para que un evento no
 *       cuente doble (RN-32).</li>
 *   <li>Se reparte sobre una copia de la lista: un observador puede suscribir
 *       a otro mientras recibe un evento sin romper el recorrido.</li>
 *   <li>Es síncrono: cuando publicar() termina, todos ya reaccionaron.
 *       Simple de probar y suficiente para un juego local (ERS 3.1.5).</li>
 * </ul>
 */
public class BusEventos {
    private final List<ObservadorEventos> suscriptores = new ArrayList<>();

    public void suscribir(ObservadorEventos observador) {
        Objects.requireNonNull(observador, "El observador es obligatorio");
        if (!suscriptores.contains(observador)) {
            suscriptores.add(observador);
        }
    }

    public void publicar(EventoJuego evento) {
        Objects.requireNonNull(evento, "El evento es obligatorio");
        for (ObservadorEventos observador : List.copyOf(suscriptores)) {
            observador.recibirEvento(evento);
        }
    }
}
