package pixelacademy.mundo;

/** Nivel que ya puede iniciarse (el Nivel 1 desde el comienzo; los demás al completar el anterior). */
public class NIVELDesbloqueado extends AccesoNivel {

    public NIVELDesbloqueado(Facultad nivel) {
        super(nivel);
    }

    @Override
    public boolean verificarIngreso() {
        return true;
    }
}
