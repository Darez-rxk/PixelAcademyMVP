package pixelacademy.mundo;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.personajes.Personaje;

/**
 * Obstáculo peligroso (Anexo B.3, rfeic20, RN-08). No es sólido: el jugador puede pisarlo
 * y recibe un porcentaje de su salud máxima como daño. Cada subclase fija su porcentaje.
 * Mundo no calcula ni declara la derrota: se lo pide a Personaje (recibirDanioPorcentual).
 */
public abstract class ELEMENTOPeligroso {
    private final String id;
    private final String tipo;
    /** Porcentaje de la salud máxima, de 1 a 100 (ej.: 15 = 15 %). */
    private final int porcentajeDanio;
    private final Rectangle area;

    protected ELEMENTOPeligroso(String id, String tipo, int porcentajeDanio, Vector2 posicion, float ancho, float alto) {
        this.area = Mapa.crearArea(id, posicion, ancho, alto);
        if (porcentajeDanio <= 0 || porcentajeDanio > 100) {
            throw new IllegalArgumentException("El porcentaje de daño va de 1 a 100: " + porcentajeDanio);
        }
        this.id = id;
        this.tipo = tipo;
        this.porcentajeDanio = porcentajeDanio;
    }

    /** Diagrama: +causarDanio(personaje). */
    public void causarDanio(Personaje personaje) {
        if (personaje != null) {
            personaje.recibirDanioPorcentual(porcentajeDanio / 100f);
        }
    }

    boolean contiene(Vector2 punto) {
        return punto != null && area.contains(punto.x, punto.y);
    }

    public String getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public int getPorcentajeDanio() {
        return porcentajeDanio;
    }

    public Vector2 getPosicion() {
        return new Vector2(area.x, area.y);
    }

    public float getAncho() {
        return area.width;
    }

    public float getAlto() {
        return area.height;
    }
}
