package pixelacademy.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

import pixelacademy.aplicacion.PixelAcademyApp;

/** Abre la ventana de escritorio. Es lo único que depende de la plataforma. */
public final class Lwjgl3Launcher {
    private Lwjgl3Launcher() {
    }

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle(PixelAcademyApp.TITULO);
        config.setWindowedMode(1366, 768);   // resolución mínima del ERS (3.1.2)
        config.useVsync(true);
        config.setForegroundFPS(60);
        boolean prototipo = args.length > 0 && args[0].equals("prototipo");
        new Lwjgl3Application(new PixelAcademyApp(prototipo), config);
    }
}
