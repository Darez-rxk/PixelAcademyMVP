package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;

/** Obstáculo peligroso del Anexo B.3 (RN-08): quita el 7 % de la salud máxima. */
public class Trampa extends ELEMENTOPeligroso {
    static final int PORCENTAJE_DANIO = 7;

    public Trampa(String id, Vector2 posicion, float ancho, float alto) {
        super(id, "trampa", PORCENTAJE_DANIO, posicion, ancho, alto);
    }
}
