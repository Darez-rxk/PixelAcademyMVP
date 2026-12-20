package pixelacademy.inventario;

/**
 * Herramienta usada sobre un elemento del escenario (rfuo10). Se conserva
 * después de usarse (RN-36). Mundo decide si la acepta preguntando
 * verificarCompatibilidad(idElemento) (punto 5).
 */
public class Herramienta extends Objeto implements UtilizableEnEscenario {
    private final String tipoCompatible;

    Herramienta(String id, String nombre, String descripcion, String tipoCompatible) {
        super(id, nombre, descripcion, false);
        this.tipoCompatible = tipoCompatible;
    }

    /**
     * Compatible si el id del elemento es el tipo o empieza por "tipo_"
     * (p. ej. "barricada" o "barricada_lab_01"). Supuesto pendiente de confirmar con Mundo.
     */
    @Override
    public boolean verificarCompatibilidad(String idElemento) {
        return idElemento != null
                && (idElemento.equals(tipoCompatible) || idElemento.startsWith(tipoCompatible + "_"));
    }

    @Override
    public boolean verificarConsumo() {
        return false;   // RN-36
    }

    @Override
    String nombreTipo() {
        return "Herramienta";
    }
}
