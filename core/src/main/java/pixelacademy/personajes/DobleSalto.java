package pixelacademy.personajes;

/**
 * Doble salto (Anexo A.3): permite un salto adicional en el aire.
 * Costo 4 de maná, efecto instantáneo, recarga 1 s.
 */
public class DobleSalto extends Habilidad {
    public static final String ID = "doble_salto";

    public DobleSalto() {
        super(ID, 4, 0f, 1f);
    }

    /** Sube los saltos máximos a 2 hasta aterrizar y hace el salto adicional (Anexo A.3). */
    @Override
    protected void aplicarEfecto(Personaje personaje) {
        personaje.saltarEnElAire();
    }
}
