package pixelacademy.mundo;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.personajes.Personaje;

/**
 * Elemento con el que el jugador interactúa con la tecla E (Anexo B.2): Casillero, NPC y
 * Puerta. Reemplaza a la interfaz Interactuable del diseño anterior.
 * Por defecto ocupa su área y no deja pasar (la Puerta abierta sí deja pasar).
 */
public abstract class ELEMENTOInteractivo {
    private final String id;
    private final Rectangle area;        // posicion (esquina inferior izquierda) + tamaño
    private String ultimoMensaje = "";
    private Escenarios escenario;

    protected ELEMENTOInteractivo(String id, Vector2 posicion, float ancho, float alto) {
        this.area = Mapa.crearArea(id, posicion, ancho, alto);
        this.id = id;
    }

    /** Diagrama: +interactuar(). Lo llama Personaje.interactuar. */
    public abstract void interactuar(Personaje personaje);

    /** El jugador está lo bastante cerca para interactuar. */
    public boolean verificarCercania(Vector2 posicion) {
        return posicion != null && distanciaA(posicion) <= Mapa.RADIO_INTERACCION;
    }

    /** rfmn2: impide el paso por el área que ocupa. */
    public boolean bloqueaPaso(Vector2 posicion) {
        return posicion != null && area.contains(posicion.x, posicion.y);
    }

    // ---------- Uso interno del paquete ----------

    /** Condición de acceso de un punto Restringido (rfef14): true si ya no impide avanzar. */
    boolean permitePaso() {
        return false;
    }

    /** Estado que se guarda en EstadoElemento ("abierta", "abierto"...). Vacío = sin estado. */
    String describirEstado() {
        return "";
    }

    /** rfmn11: vuelve al estado inicial al reiniciar el nivel. */
    void restablecer() {
        ultimoMensaje = "";
        restablecerEstado();
    }

    void restablecerEstado() {
        // Por defecto no hay estado que restablecer.
    }

    void vincularCon(Escenarios escenario) {
        this.escenario = escenario;
    }

    float distanciaA(Vector2 punto) {
        return Mapa.distancia(area, punto);
    }

    protected void mostrarMensaje(String mensaje) {
        ultimoMensaje = mensaje;
    }

    /** Avisa al ControladorEscenarios (vía Escenarios) para que lo anote en EstadoElemento. */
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

    /** Último mensaje para el jugador ("Puerta bloqueada", "Casillero abierto"...), o vacío. */
    public String getUltimoMensaje() {
        return ultimoMensaje;
    }
}
