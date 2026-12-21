package pixelacademy.inventario;

/**
 * Arma equipable (Anexo C.3). Inventario entrega los datos como acciones
 * (calcularAtaque, verificarAlcance, calcularRecarga); Combate calcula el daño (RN-22).
 */
public class Arma extends Objeto implements Equipable {
    private final int bonoAtaque;
    private final float alcance;        // px
    private final float tiempoRecarga;  // s

    Arma(String id, String nombre, String descripcion,
         int bonoAtaque, float alcance, float tiempoRecarga) {
        super(id, nombre, descripcion, false);
        this.bonoAtaque = bonoAtaque;
        this.alcance = alcance;
        this.tiempoRecarga = tiempoRecarga;
    }

    /** "Incrementa el ataque en N puntos" (Anexo C.2): ataque base + bono. */
    @Override
    public int calcularAtaque(int ataqueBase) {
        return ataqueBase + bonoAtaque;
    }

    @Override
    public boolean verificarAlcance(float distancia) {
        return distancia >= 0f && distancia <= alcance;
    }

    /**
     * El arma define su propio tiempo de recarga (Anexo C.3), que reemplaza al
     * base de 0,40 s del ataque sin arma.
     */
    @Override
    public float calcularRecarga(float recargaBase) {
        return tiempoRecarga;
    }

    @Override
    String nombreTipo() {
        return "Arma";
    }
}
