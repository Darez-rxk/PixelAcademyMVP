package pixelacademy.mundo;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * Elemento con el que el jugador choca (Anexo B.3): Muro, Barricada y ObjetoDesplazable.
 * Diagrama: -posicion, -bloqueaPaso, +colisionar(posicion): boolean.
 */
public abstract class ELEMENTOColision {
    private final String id;
    private final Rectangle area;
    private final Vector2 posicionInicial;
    private final boolean bloqueaPaso;
    private String ultimoMensaje = "";
    private Escenarios escenario;

    protected ELEMENTOColision(String id, Vector2 posicion, float ancho, float alto, boolean bloqueaPaso) {
        this.area = Mapa.crearArea(id, posicion, ancho, alto);
        this.id = id;
        this.posicionInicial = new Vector2(posicion);
        this.bloqueaPaso = bloqueaPaso;
    }

    /** rfmn2: true si este elemento impide estar en esa posición. */
    public boolean colisionar(Vector2 posicion) {
        return bloqueaPaso && posicion != null && area.contains(posicion.x, posicion.y);
    }

    public boolean verificarCercania(Vector2 posicion) {
        return posicion != null && Mapa.distancia(area, posicion) <= Mapa.RADIO_INTERACCION;
    }

    // ---------- Uso interno del paquete ----------

    boolean contiene(Vector2 punto) {
        return punto != null && area.contains(punto.x, punto.y);
    }

    /** Para condiciones de acceso (rfef14): true si ya no impide avanzar. */
    boolean permitePaso() {
        return !bloqueaPaso;
    }

    /** true si ocupa espacio en este momento (una barricada rota ya no ocupa). */
    boolean ocupaEspacio() {
        return bloqueaPaso && !permitePaso();
    }

    boolean seSuperponeCon(Rectangle otra) {
        return area.overlaps(otra);
    }

    Rectangle areaEn(Vector2 posicion) {
        return new Rectangle(posicion.x, posicion.y, area.width, area.height);
    }

    float distanciaA(Vector2 punto) {
        return Mapa.distancia(area, punto);
    }

    void moverA(Vector2 nuevaPosicion) {
        area.setPosition(nuevaPosicion.x, nuevaPosicion.y);
    }

    String describirEstado() {
        return "";
    }

    void restablecer() {
        area.setPosition(posicionInicial.x, posicionInicial.y);
        ultimoMensaje = "";
        restablecerEstado();
    }

    void restablecerEstado() {
        // Por defecto no hay estado que restablecer.
    }

    void vincularCon(Escenarios escenario) {
        this.escenario = escenario;
    }

    Escenarios getEscenario() {
        return escenario;
    }

    protected void mostrarMensaje(String mensaje) {
        ultimoMensaje = mensaje;
    }

    protected void registrarCambioEstado() {
        if (escenario != null) {
            escenario.registrarCambioEstado(id, describirEstado());
        }
    }

    // ---------- Consultas para la pantalla ----------

    public String getId() {
        return id;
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

    public String getUltimoMensaje() {
        return ultimoMensaje;
    }
}
