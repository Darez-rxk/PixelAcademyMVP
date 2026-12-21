package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;

/** Obstáculo peligroso del Anexo B.3 (RN-08): quita el 15 % de la salud máxima. */
public class DerrameQuimicos extends ELEMENTOPeligroso {
    static final int PORCENTAJE_DANIO = 15;

    public DerrameQuimicos(String id, Vector2 posicion, float ancho, float alto) {
        super(id, "derrame_quimicos", PORCENTAJE_DANIO, posicion, ancho, alto);
    }
}
