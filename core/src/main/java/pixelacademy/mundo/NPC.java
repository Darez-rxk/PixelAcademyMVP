package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;
import pixelacademy.personajes.Personaje;

/** Personaje no jugable (Anexo B.2, rfeic18): al interactuar muestra su diálogo con su nombre. */
public class NPC extends ELEMENTOInteractivo {
    static final String SIN_DIALOGO = "Este personaje no tiene nada que decir";

    private final String nombre;
    private final String dialogo;

    public NPC(String id, Vector2 posicion, float ancho, float alto, String nombre, String dialogo) {
        super(id, posicion, ancho, alto);
        this.nombre = nombre;
        this.dialogo = dialogo == null ? "" : dialogo;
    }

    @Override
    public void interactuar(Personaje personaje) {
        mostrarMensaje(iniciarDialogo());
    }

    /** Diagrama: +iniciarDialogo(). Devuelve el texto que la pantalla muestra. */
    public String iniciarDialogo() {
        return dialogo.isBlank() ? SIN_DIALOGO : nombre + ": " + dialogo;
    }

    public String getNombre() {
        return nombre;
    }
}
