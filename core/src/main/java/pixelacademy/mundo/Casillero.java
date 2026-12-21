package pixelacademy.mundo;

import java.util.List;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.personajes.Personaje;

/**
 * Casillero (Anexo B.2, rfeic17, RN-12). Entrega sus objetos una sola vez.
 * Si el Inventario los rechaza por falta de capacidad (RN-13), sigue cerrado para que el
 * jugador pueda volver a intentarlo. El idEntrega es único por casillero ("entrega_" + id),
 * así Inventario lo registra una sola vez (RN-14).
 */
public class Casillero extends ELEMENTOInteractivo {
    static final String ABIERTO = "Casillero abierto";
    static final String YA_ABIERTO = "El casillero ya está abierto";

    /** Diagrama: -objetos: List&lt;Objeto&gt;. Se guardan los ids del Anexo C.2 (ej.: "herramienta_laboratorio"),
     *  porque Inventario crea los Objeto a partir de su catálogo (Personaje.recibirEntrega). */
    private final List<String> objetos;
    private boolean abierto;

    public Casillero(String id, Vector2 posicion, float ancho, float alto, List<String> objetos) {
        super(id, posicion, ancho, alto);
        this.objetos = objetos == null ? List.of() : List.copyOf(objetos);
    }

    @Override
    public void interactuar(Personaje personaje) {
        if (abierto) {
            mostrarMensaje(YA_ABIERTO);
            return;
        }
        if (entregarObjetos(personaje)) {
            abierto = true;
            mostrarMensaje(ABIERTO);
            registrarCambioEstado();
        }
    }

    /** Diagrama: +entregarObjetos(). true si el personaje recibió el contenido (o estaba vacío). */
    public boolean entregarObjetos(Personaje personaje) {
        if (abierto) {
            return false;
        }
        if (objetos.isEmpty()) {
            return true;
        }
        return personaje != null && personaje.recibirEntrega(idEntrega(), objetos);
    }

    public boolean estaAbierto() {
        return abierto;
    }

    String idEntrega() {
        return "entrega_" + getId();
    }

    @Override
    String describirEstado() {
        return abierto ? "abierto" : "cerrado";
    }

    @Override
    void restablecerEstado() {
        abierto = false;
    }
}
