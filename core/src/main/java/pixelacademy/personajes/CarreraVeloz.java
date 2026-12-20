package pixelacademy.personajes;

/**
 * Carrera veloz (Anexo A.3): +50 % de velocidad durante 3 s y 0,25 s de
 * invulnerabilidad al esquivar (RN-29). Costo 6 de maná, recarga 5 s.
 */
public class CarreraVeloz extends Habilidad {
    public static final String ID = "carrera_veloz";
    static final float MULTIPLICADOR_VELOCIDAD = 1.5f;
    static final float INVULNERABILIDAD = 0.25f;

    public CarreraVeloz() {
        super(ID, 6, 3f, 5f);
    }

    @Override
    protected void aplicarEfecto(Personaje personaje) {
        personaje.acelerar(MULTIPLICADOR_VELOCIDAD, duracionEfecto(), INVULNERABILIDAD);
    }
}
