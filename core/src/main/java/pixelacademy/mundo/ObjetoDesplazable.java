package pixelacademy.mundo;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * Objeto desplazable (Anexo B.3, rfeic19). Bloquea el paso; al chocar con él el jugador lo
 * empuja la misma distancia que intentaba avanzar, si el destino está libre de muros,
 * barricadas y otros objetos, y dentro del mapa (CU-MUN-019). Moverlo no implica
 * recogerlo (Anexo G.1).
 */
public class ObjetoDesplazable extends ELEMENTOColision {
    static final String NO_SE_PUEDE_MOVER = "No se puede mover el objeto";

    public ObjetoDesplazable(String id, Vector2 posicion, float ancho, float alto) {
        super(id, posicion, ancho, alto, true);
    }

    /**
     * Diagrama: +desplazar(direccion): boolean. {@code direccion} es el desplazamiento
     * (dirección y distancia) del empuje. Devuelve true si el objeto se movió.
     */
    public boolean desplazar(Vector2 direccion) {
        Escenarios escenario = getEscenario();
        if (escenario == null || direccion == null || direccion.isZero()) {
            return false;
        }
        Vector2 destino = getPosicion().add(direccion);
        Rectangle area = areaEn(destino);
        if (!escenario.puedeOcupar(this, area)) {
            mostrarMensaje(NO_SE_PUEDE_MOVER);
            return false;
        }
        moverA(destino);
        mostrarMensaje("");
        registrarCambioEstado();
        return true;
    }

    @Override
    String describirEstado() {
        Vector2 p = getPosicion();
        return "x=" + p.x + ",y=" + p.y;
    }
}
