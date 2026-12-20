package pixelacademy.mundo;

/**
 * Regla de ingreso a una facultad (rfmn3, rfmn7). Patrón Estado: el nivel cambia de
 * NIVELBloqueado a NIVELDesbloqueado y la respuesta de verificarIngreso cambia con él.
 */
public abstract class AccesoNivel {
    private final Facultad nivel;

    protected AccesoNivel(Facultad nivel) {
        this.nivel = nivel;
    }

    /** Diagrama: +verificarIngreso(): boolean. */
    public abstract boolean verificarIngreso();

    public Facultad getNivel() {
        return nivel;
    }
}
