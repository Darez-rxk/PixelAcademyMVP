package pixelacademy.mundo;

/** Nivel que aún no puede iniciarse ("Nivel bloqueado", rfmn3). */
public class NIVELBloqueado extends AccesoNivel {

    public NIVELBloqueado(Facultad nivel) {
        super(nivel);
    }

    @Override
    public boolean verificarIngreso() {
        return false;
    }
}
