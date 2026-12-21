package pixelacademy.inventario;

/**
 * Objeto especial (p. ej. sello_excelencia_epn). Se usa según su finalidad y no
 * se descarta cuando es esencial para el progreso (Anexo C.4, RN-38).
 */
public class ObjetoEspecial extends Objeto {

    ObjetoEspecial(String id, String nombre, String descripcion, boolean esencial) {
        super(id, nombre, descripcion, esencial);
    }

    @Override
    String nombreTipo() {
        return "Objeto especial";
    }
}
