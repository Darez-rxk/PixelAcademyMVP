package pixelacademy.mundo;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * Tipo del atributo {@code Escenarios.mapa} del diagrama: el área jugable de un escenario
 * (rfmn1). También guarda las medidas compartidas por todos los elementos (radio de
 * interacción y distancia a un área), para no repetirlas en cada clase.
 */
public final class Mapa {
    /** Distancia máxima, en píxeles, para interactuar con algo (supuesto: el ERS no la fija). */
    static final float RADIO_INTERACCION = 32f;

    private final float ancho;
    private final float alto;

    public Mapa(float ancho, float alto) {
        if (ancho <= 0 || alto <= 0) {
            throw new IllegalArgumentException("El mapa necesita ancho y alto positivos");
        }
        this.ancho = ancho;
        this.alto = alto;
    }

    /** rfmn1: el jugador no sale de los límites jugables. */
    public boolean verificarDentroDeLimites(Vector2 posicion) {
        return posicion != null
                && posicion.x >= 0 && posicion.x <= ancho
                && posicion.y >= 0 && posicion.y <= alto;
    }

    /** Un área de tamaño completo cabe dentro del mapa (para objetos desplazables). */
    boolean contieneArea(Rectangle area) {
        return area.x >= 0 && area.y >= 0 && area.x + area.width <= ancho && area.y + area.height <= alto;
    }

    /** Distancia desde un punto hasta el borde más cercano de un área (0 si está dentro). */
    static float distancia(Rectangle area, Vector2 punto) {
        float dx = Math.max(Math.max(area.x - punto.x, 0f), punto.x - (area.x + area.width));
        float dy = Math.max(Math.max(area.y - punto.y, 0f), punto.y - (area.y + area.height));
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    static Rectangle crearArea(String id, Vector2 posicion, float ancho, float alto) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El elemento necesita un identificador");
        }
        if (posicion == null || ancho <= 0 || alto <= 0) {
            throw new IllegalArgumentException("Posición o tamaño inválidos para " + id);
        }
        return new Rectangle(posicion.x, posicion.y, ancho, alto);
    }

    public float getAncho() {
        return ancho;
    }

    public float getAlto() {
        return alto;
    }
}
