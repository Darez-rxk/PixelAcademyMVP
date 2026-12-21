package pixelacademy.mundo;

/**
 * Reinicio manual del nivel (rfmn11, CU-MUN-011, RN-33): barricadas, casilleros, puertas,
 * objetos desplazables y todos los enemigos (incluido el jefe) vuelven a su estado inicial.
 * Si el nivel estaba desbloqueado o completado, eso no cambia.
 */
public class ReinicioNivel {
    private final Facultad nivelEnCurso;

    public ReinicioNivel(Facultad nivelEnCurso) {
        this.nivelEnCurso = nivelEnCurso;
    }

    /** Diagrama: +reiniciar(). */
    public void reiniciar() {
        if (nivelEnCurso == null) {
            return;
        }
        restablecerElementos();
        nivelEnCurso.getEscenarios().forEach(Escenarios::restablecerEnemigos);
        if (nivelEnCurso.getJefeFinal() != null) {
            nivelEnCurso.getJefeFinal().reiniciarCompleto();
        }
        nivelEnCurso.getControladorEscenarios().reiniciar();
    }

    /** Diagrama: +restablecerElementos(). */
    public void restablecerElementos() {
        if (nivelEnCurso != null) {
            nivelEnCurso.getEscenarios().forEach(Escenarios::restablecerElementos);
        }
    }

    public Facultad getNivelEnCurso() {
        return nivelEnCurso;
    }
}
