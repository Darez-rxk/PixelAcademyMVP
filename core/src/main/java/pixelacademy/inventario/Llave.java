package pixelacademy.inventario;

/**
 * Llave de puerta o de nivel (rfuo11, Anexo C.4). El catálogo decide si se
 * consume al abrir (RN-37). Las llaves de nivel no se consumen y son esenciales,
 * así que no se pueden descartar (RN-38, RN-42).
 */
public class Llave extends Objeto implements UtilizableEnEscenario {
    private final String idPuerta;
    private final boolean seConsume;

    Llave(String id, String nombre, String descripcion,
          String idPuerta, boolean seConsume, boolean esencial) {
        super(id, nombre, descripcion, esencial);
        this.idPuerta = idPuerta;
        this.seConsume = seConsume;
    }

    @Override
    public boolean verificarCompatibilidad(String idElemento) {
        return idPuerta.equals(idElemento);
    }

    @Override
    public boolean verificarConsumo() {
        return seConsume;
    }

    @Override
    String nombreTipo() {
        return seConsume ? "Llave" : "Llave de nivel";
    }
}
