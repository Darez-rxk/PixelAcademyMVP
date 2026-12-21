package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;
import pixelacademy.personajes.Personaje;

/**
 * Posición del jugador respecto al nivel (rfmn4, rfmn10): lo ubica en el punto de inicio
 * al entrar y lo hace reaparecer ahí tras una derrota.
 */
public class GestorPosicionJugador {
    private Vector2 posicionActual;
    private Vector2 puntoInicio;

    /**
     * Diagrama: +ubicarEnInicio(). Al iniciar o reiniciar el nivel: conserva salud y maná
     * (Personaje.ubicarEn, RN-05).
     */
    public void ubicarEnInicio(Personaje personaje) {
        if (puntoInicio == null || personaje == null) {
            return;
        }
        personaje.ubicarEn(new Vector2(puntoInicio));
        actualizarPosicion(puntoInicio);
    }

    /** Diagrama: +reaparecer(). Tras una derrota: además restablece atributos (rfa9). */
    public void reaparecer(Personaje personaje) {
        if (puntoInicio == null || personaje == null) {
            return;
        }
        personaje.reaparecer(new Vector2(puntoInicio));
        actualizarPosicion(puntoInicio);
    }

    /** Diagrama: +actualizarPosicion(posicion). */
    public void actualizarPosicion(Vector2 posicion) {
        posicionActual = posicion == null ? null : new Vector2(posicion);
    }

    void establecerPuntoInicio(Vector2 puntoInicio) {
        this.puntoInicio = puntoInicio == null ? null : new Vector2(puntoInicio);
    }

    public Vector2 getPosicionActual() {
        return posicionActual == null ? null : new Vector2(posicionActual);
    }

    public Vector2 getPuntoInicio() {
        return puntoInicio == null ? null : new Vector2(puntoInicio);
    }
}
