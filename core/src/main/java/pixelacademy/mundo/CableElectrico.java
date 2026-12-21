package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;

/** Obstáculo peligroso del Anexo B.3 (RN-08): quita el 10 % de la salud máxima. */
public class CableElectrico extends ELEMENTOPeligroso {
    static final int PORCENTAJE_DANIO = 10;

    public CableElectrico(String id, Vector2 posicion, float ancho, float alto) {
        super(id, "cable_electrico_expuesto", PORCENTAJE_DANIO, posicion, ancho, alto);
    }
}
