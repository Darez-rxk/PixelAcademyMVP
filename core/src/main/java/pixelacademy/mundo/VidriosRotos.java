package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;

/** Obstáculo peligroso del Anexo B.3 (RN-08): quita el 8 % de la salud máxima. */
public class VidriosRotos extends ELEMENTOPeligroso {
    static final int PORCENTAJE_DANIO = 8;

    public VidriosRotos(String id, Vector2 posicion, float ancho, float alto) {
        super(id, "vidrios_rotos", PORCENTAJE_DANIO, posicion, ancho, alto);
    }
}
