package pixelacademy.personajes;

/**
 * Rasgos físicos del personaje (rfcp2, CU-PER-002, Anexo A.1).
 * Objeto de valor inmutable: para cambiar la apariencia se crea una nueva y se
 * entrega a Personaje.personalizarApariencia.
 */
public class Apariencia {
    /**
     * Valor que toma un rasgo no seleccionado (rfcp2: "valores de apariencia por defecto").
     * PROVISIONAL: el ERS no define las opciones disponibles ni los valores por defecto.
     */
    static final String POR_DEFECTO = "predeterminado";

    private final String colorCabello;
    private final String colorOjos;
    private final String colorPiel;
    private final String estiloVestimenta;

    public Apariencia(String cabello, String ojos, String piel, String vestimenta) {
        this.colorCabello = valorOPorDefecto(cabello);
        this.colorOjos = valorOPorDefecto(ojos);
        this.colorPiel = valorOPorDefecto(piel);
        this.estiloVestimenta = valorOPorDefecto(vestimenta);
    }

    /**
     * Diagrama final 1.0: crearApariencia(cabello, ojos, piel, vestimenta). En Java el
     * constructor se llama como la clase, así que es un método de fábrica estático.
     */
    public static Apariencia crearApariencia(String cabello, String ojos, String piel, String vestimenta) {
        return new Apariencia(cabello, ojos, piel, vestimenta);
    }

    /** Apariencia con todos los rasgos por defecto (CU-PER-002, escenario alternativo 1). */
    static Apariencia porDefecto() {
        return new Apariencia(null, null, null, null);
    }

    private static String valorOPorDefecto(String rasgo) {
        return (rasgo == null || rasgo.isBlank()) ? POR_DEFECTO : rasgo.trim();
    }

    /** Usado por las pruebas y por la vista previa: compara rasgo por rasgo. */
    boolean tieneRasgos(String cabello, String ojos, String piel, String vestimenta) {
        return colorCabello.equals(cabello) && colorOjos.equals(ojos)
                && colorPiel.equals(piel) && estiloVestimenta.equals(vestimenta);
    }

    public String getColorCabello() {
        return colorCabello;
    }

    public String getColorOjos() {
        return colorOjos;
    }

    public String getColorPiel() {
        return colorPiel;
    }

    public String getEstiloVestimenta() {
        return estiloVestimenta;
    }
}
