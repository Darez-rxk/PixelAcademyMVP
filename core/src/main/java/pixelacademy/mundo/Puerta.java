package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;
import pixelacademy.inventario.UtilizableEnEscenario;
import pixelacademy.personajes.Personaje;

/**
 * Puerta (Anexo B.2, rfeic16). Sin llave requerida se abre al interactuar; con llave
 * requerida solo se abre con ella, que llega desde Inventario por ReceptorDeObjeto.
 * La llave correcta es la que Inventario reconoce como compatible con el id de la puerta.
 * El estado abierto se conserva durante la partida (rfef12) y solo se restablece al
 * reiniciar el nivel.
 */
public class Puerta extends ELEMENTOInteractivo implements ReceptorDeObjeto {
    static final String MENSAJE_BLOQUEADA = "Puerta bloqueada";

    /** Texto que ve el jugador cuando la puerta no se puede abrir (vacío = "Puerta bloqueada"). */
    private final String condicionApertura;
    /** id del objeto que la abre (Anexo C.2); vacío = sin cerradura. */
    private final String llaveRequerida;
    private boolean abierta;

    public Puerta(String id, Vector2 posicion, float ancho, float alto, String llaveRequerida, String condicionApertura) {
        super(id, posicion, ancho, alto);
        this.llaveRequerida = llaveRequerida == null ? "" : llaveRequerida;
        this.condicionApertura = condicionApertura == null ? "" : condicionApertura;
    }

    /** Puerta sin cerradura. */
    public Puerta(String id, Vector2 posicion, float ancho, float alto) {
        this(id, posicion, ancho, alto, "", "");
    }

    @Override
    public void interactuar(Personaje personaje) {
        if (abierta) {
            return;
        }
        if (tieneCerradura()) {
            mostrarMensaje(mensajeBloqueada());
            return;
        }
        abrir();
    }

    /** ReceptorDeObjeto: devuelve true solo si la puerta se abrió con este objeto. */
    @Override
    public boolean recibirObjeto(UtilizableEnEscenario objeto) {
        if (abierta || !tieneCerradura() || objeto == null) {
            return false;
        }
        if (!objeto.verificarCompatibilidad(getId())) {
            mostrarMensaje(mensajeBloqueada());
            return false;
        }
        abrir();
        return true;
    }

    /** Diagrama: +verificarCondicion(). true cuando la condición de apertura ya se cumplió (está abierta). */
    public boolean verificarCondicion() {
        return abierta;
    }

    public boolean tieneCerradura() {
        return !llaveRequerida.isEmpty();
    }

    public String getLlaveRequerida() {
        return llaveRequerida;
    }

    @Override
    public boolean bloqueaPaso(Vector2 posicion) {
        return !abierta && super.bloqueaPaso(posicion);
    }

    @Override
    boolean permitePaso() {
        return abierta;
    }

    @Override
    String describirEstado() {
        return abierta ? "abierta" : "cerrada";
    }

    @Override
    void restablecerEstado() {
        abierta = false;
    }

    private String mensajeBloqueada() {
        return condicionApertura.isEmpty() ? MENSAJE_BLOQUEADA : condicionApertura;
    }

    private void abrir() {
        abierta = true;
        mostrarMensaje("");
        registrarCambioEstado();
    }
}
