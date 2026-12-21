package pixelacademy.aplicacion;

import com.badlogic.gdx.Game;

import pixelacademy.nucleo.EnsambladorJuego;
import pixelacademy.nucleo.Juego;
import pixelacademy.nucleo.Jugador;
import pixelacademy.personajes.Apariencia;
import pixelacademy.prototipo.PantallaPrototipo;

/**
 * Punto de entrada de LibGDX (Módulo 0). "Game" es la clase de LibGDX que
 * maneja pantallas: create() se ejecuta una vez al abrir la ventana y luego
 * LibGDX llama al render() de la pantalla activa en cada fotograma.
 *
 * <p>Arma el Juego real con EnsambladorJuego y abre la pantalla de juego en el
 * Nivel 1. Mientras no exista la pantalla de creación de personaje (Módulo 1),
 * se crea un personaje de demostración. Con el argumento "prototipo" abre el
 * prototipo del MVP.</p>
 */
public class PixelAcademyApp extends Game {
    public static final String TITULO = "Pixel Academy";
    private final boolean prototipo;

    public PixelAcademyApp() {
        this(false);
    }

    public PixelAcademyApp(boolean prototipo) {
        this.prototipo = prototipo;
    }

    @Override
    public void create() {
        if (prototipo) {
            setScreen(new PantallaPrototipo());
            return;
        }
        Juego juego = EnsambladorJuego.crear(".");   // el directorio de trabajo es assets/
        juego.iniciarJuego();
        Jugador jugador = new Jugador(juego);
        jugador.solicitarCrearPersonaje("Andres", new Apariencia(null, null, null, null));
        jugador.solicitarSeleccionarPersonaje("Andres");
        jugador.solicitarIniciarNivel(1);
        setScreen(new PantallaJuego(juego, jugador));
    }

    @Override
    public void dispose() {
        if (getScreen() != null) {
            getScreen().dispose();
        }
    }
}
