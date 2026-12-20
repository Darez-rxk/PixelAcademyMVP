package pixelacademy.personajes;

/**
 * Regeneración de maná (Anexo A.3): recupera 2 de maná por segundo durante 5 s
 * (10 en total) sin superar el maná máximo (rfa10). Costo 2 de maná, recarga 15 s.
 */
public class RegeneracionMana extends Habilidad {
    public static final String ID = "regeneracion_mana";
    static final int MANA_POR_SEGUNDO = 2;

    public RegeneracionMana() {
        super(ID, 2, 5f, 15f);
    }

    @Override
    protected void aplicarEfecto(Personaje personaje) {
        personaje.regenerarMana(MANA_POR_SEGUNDO, duracionEfecto());
    }
}
