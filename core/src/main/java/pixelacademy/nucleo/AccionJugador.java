package pixelacademy.nucleo;

import pixelacademy.personajes.Direccion;

/**
 * Acciones que el jugador puede pedir con el teclado (ERS 3.1.4, tabla de
 * controles). Clase nueva del núcleo, no es compartida congelada.
 *
 * <p>Decisión de diseño: Jugador traduce teclas en acciones y Juego ejecuta
 * acciones. Así Juego no sabe nada de teclas (SRP) y cambiar un control solo
 * toca MapaControles.</p>
 */
public enum AccionJugador {
    MOVER_ARRIBA(Direccion.ARRIBA),
    MOVER_ABAJO(Direccion.ABAJO),
    MOVER_IZQUIERDA(Direccion.IZQUIERDA),
    MOVER_DERECHA(Direccion.DERECHA),
    SALTAR,
    INTERACTUAR,
    USAR_OBJETO,
    DESCARTAR_OBJETO,
    ATACAR,
    HABILIDAD_1,
    HABILIDAD_2,
    HABILIDAD_3,
    PLEGAR_MISIONES,
    ABRIR_AYUDA,
    ABRIR_HISTORIAL,
    PAUSAR;

    private final Direccion direccion;

    AccionJugador() {
        this(null);
    }

    AccionJugador(Direccion direccion) {
        this.direccion = direccion;
    }

    public boolean esMovimiento() {
        return direccion != null;
    }

    /** Solo tiene sentido si {@link #esMovimiento()} es true. */
    public Direccion direccion() {
        return direccion;
    }

    /** Ranura 1, 2 o 3 si es una habilidad; 0 si no lo es. */
    public int ranuraHabilidad() {
        return switch (this) {
            case HABILIDAD_1 -> 1;
            case HABILIDAD_2 -> 2;
            case HABILIDAD_3 -> 3;
            default -> 0;
        };
    }
}
