package pixelacademy.nucleo;

import java.util.Objects;

import pixelacademy.personajes.Apariencia;

/**
 * Representa a la persona frente al teclado (actor de los casos de uso).
 * Solo traduce lo que pide el jugador en pedidos a Juego; no tiene reglas
 * del juego (SRP).
 */
public class Jugador {
    private final Juego juego;

    public Jugador(Juego juego) {
        this.juego = Objects.requireNonNull(juego, "Jugador necesita un Juego");
    }

    /** rfcp1: el mensaje de error lo deja Juego en consultarMensaje(). */
    public void solicitarCrearPersonaje(String nombre, Apariencia apariencia) {
        juego.crearPersonaje(nombre, apariencia);
    }

    /** rfcp3. */
    public void solicitarSeleccionarPersonaje(String nombre) {
        juego.seleccionarPersonaje(nombre);
    }

    /** rfmn3, rfmn7. */
    public void solicitarIniciarNivel(int numero) {
        juego.iniciarNivel(numero);
    }

    /** Recibe una tecla de LibGDX (Input.Keys) y la convierte en acción (ERS 3.1.4). */
    public void procesarEntrada(int tecla) {
        MapaControles.accionPara(tecla).ifPresent(juego::ejecutarAccion);
    }
}
