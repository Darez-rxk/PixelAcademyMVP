package pixelacademy.nucleo;

import com.badlogic.gdx.Input.Keys;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Esquema de controles común del ERS 3.1.4, en un solo lugar.
 *
 * <p>Las teclas son las constantes de LibGDX (Input.Keys), que son simples
 * números: esta clase se puede probar sin abrir ninguna ventana.
 * El ERS pide que ninguna tecla haga dos acciones; el mapa lo garantiza
 * porque cada tecla es una clave única.</p>
 *
 * <p>Los controles con mouse (clic izquierdo para atacar, rueda para elegir
 * espacio del inventario) los atiende la pantalla, no este mapa.</p>
 */
public final class MapaControles {
    private static final Map<Integer, AccionJugador> TECLAS = crearTabla();

    private MapaControles() {
    }

    public static Optional<AccionJugador> accionPara(int tecla) {
        return Optional.ofNullable(TECLAS.get(tecla));
    }

    /** Tabla completa, de solo lectura (la usa la ayuda contextual F1). */
    public static Map<Integer, AccionJugador> tabla() {
        return TECLAS;
    }

    private static Map<Integer, AccionJugador> crearTabla() {
        Map<Integer, AccionJugador> t = new HashMap<>();
        t.put(Keys.W, AccionJugador.MOVER_ARRIBA);
        t.put(Keys.UP, AccionJugador.MOVER_ARRIBA);
        t.put(Keys.S, AccionJugador.MOVER_ABAJO);
        t.put(Keys.DOWN, AccionJugador.MOVER_ABAJO);
        t.put(Keys.A, AccionJugador.MOVER_IZQUIERDA);
        t.put(Keys.LEFT, AccionJugador.MOVER_IZQUIERDA);
        t.put(Keys.D, AccionJugador.MOVER_DERECHA);
        t.put(Keys.RIGHT, AccionJugador.MOVER_DERECHA);
        t.put(Keys.SPACE, AccionJugador.SALTAR);
        t.put(Keys.E, AccionJugador.INTERACTUAR);
        t.put(Keys.Q, AccionJugador.USAR_OBJETO);
        t.put(Keys.X, AccionJugador.DESCARTAR_OBJETO);
        t.put(Keys.K, AccionJugador.ATACAR);
        t.put(Keys.NUM_1, AccionJugador.HABILIDAD_1);
        t.put(Keys.NUM_2, AccionJugador.HABILIDAD_2);
        t.put(Keys.NUM_3, AccionJugador.HABILIDAD_3);
        t.put(Keys.M, AccionJugador.PLEGAR_MISIONES);
        t.put(Keys.TAB, AccionJugador.PLEGAR_MISIONES);
        t.put(Keys.F1, AccionJugador.ABRIR_AYUDA);
        t.put(Keys.J, AccionJugador.ABRIR_HISTORIAL);
        t.put(Keys.ESCAPE, AccionJugador.PAUSAR);
        return Collections.unmodifiableMap(t);
    }
}
