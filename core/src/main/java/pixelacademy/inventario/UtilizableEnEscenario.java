package pixelacademy.inventario;

/** Contrato para herramientas y llaves que se utilizan sobre elementos del escenario. */
public interface UtilizableEnEscenario {
    boolean verificarCompatibilidad(String idElemento);
    boolean verificarConsumo();
}
