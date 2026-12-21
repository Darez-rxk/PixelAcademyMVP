package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;

/** Punto de conexión sin condición: se cruza si el destino está desbloqueado (rfef15). */
public class Permitido extends PuntosConexion {

    public Permitido(Escenarios origen, Vector2 posicion, Escenarios destino, Vector2 posicionLlegada) {
        super(origen, posicion, destino, posicionLlegada);
    }

    @Override
    public boolean verificarAcceso() {
        return getDestino().verificarDesbloqueado();
    }
}
