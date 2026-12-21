package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;

/** Obstáculo peligroso del Anexo B.3 (RN-08): quita el 5 % de la salud máxima. */
public class Pinchos extends ELEMENTOPeligroso {
    static final int PORCENTAJE_DANIO = 5;

    public Pinchos(String id, Vector2 posicion, float ancho, float alto) {
        super(id, "pinchos", PORCENTAJE_DANIO, posicion, ancho, alto);
    }
}
