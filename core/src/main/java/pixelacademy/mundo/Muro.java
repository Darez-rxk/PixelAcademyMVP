package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;

/** Muro del Anexo B.3 (paredes, mesas, estantes y mobiliario): siempre bloquea el paso (rfmn2). */
public class Muro extends ELEMENTOColision {
    /** Qué representa: "pared", "mesa", "estante", "barra"... (solo informativo para la pantalla). */
    private final String tipo;

    public Muro(String id, String tipo, Vector2 posicion, float ancho, float alto) {
        super(id, posicion, ancho, alto, true);
        this.tipo = tipo == null ? "pared" : tipo;
    }

    public Muro(String id, Vector2 posicion, float ancho, float alto) {
        this(id, "pared", posicion, ancho, alto);
    }

    public String getTipo() {
        return tipo;
    }
}
