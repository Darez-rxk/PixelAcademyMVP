package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;

/**
 * Paso de un escenario a otro (rfef13). Diagrama: -origen, -destino, +verificarAcceso().
 * Permitido siempre deja pasar (si el destino está desbloqueado, rfef15); Restringido
 * además exige su condición de acceso (rfef14).
 */
public abstract class PuntosConexion {
    private final Escenarios origen;
    private final Escenarios destino;
    private final Vector2 posicion;
    private final Vector2 posicionLlegada;

    /**
     * @param posicion        dónde está el punto dentro del origen
     * @param posicionLlegada dónde aparece el jugador dentro del destino
     */
    protected PuntosConexion(Escenarios origen, Vector2 posicion, Escenarios destino, Vector2 posicionLlegada) {
        if (origen == null || destino == null || posicion == null || posicionLlegada == null) {
            throw new IllegalArgumentException("Punto de conexión incompleto");
        }
        this.origen = origen;
        this.destino = destino;
        this.posicion = new Vector2(posicion);
        this.posicionLlegada = new Vector2(posicionLlegada);
    }

    /** Diagrama: +verificarAcceso(): boolean. */
    public abstract boolean verificarAcceso();

    boolean verificarCercania(Vector2 punto) {
        return punto != null && punto.dst(posicion) <= Mapa.RADIO_INTERACCION;
    }

    public Escenarios getOrigen() {
        return origen;
    }

    public Escenarios getDestino() {
        return destino;
    }

    public Vector2 getPosicion() {
        return new Vector2(posicion);
    }

    public Vector2 getPosicionLlegada() {
        return new Vector2(posicionLlegada);
    }
}
