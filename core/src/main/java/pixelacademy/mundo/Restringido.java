package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;

/**
 * Punto de conexión con condición (rfef14). condicionAcceso es el id de un elemento del
 * escenario de origen que debe dejar pasar: una puerta abierta o una barricada rota.
 */
public class Restringido extends PuntosConexion {
    private final String condicionAcceso;

    public Restringido(Escenarios origen, Vector2 posicion, Escenarios destino, Vector2 posicionLlegada,
                       String condicionAcceso) {
        super(origen, posicion, destino, posicionLlegada);
        if (condicionAcceso == null || condicionAcceso.isBlank()) {
            throw new IllegalArgumentException("Un punto restringido necesita su condición de acceso");
        }
        this.condicionAcceso = condicionAcceso;
    }

    @Override
    public boolean verificarAcceso() {
        return getDestino().verificarDesbloqueado() && getOrigen().elementoPermitePaso(condicionAcceso);
    }

    public String getCondicionAcceso() {
        return condicionAcceso;
    }
}
