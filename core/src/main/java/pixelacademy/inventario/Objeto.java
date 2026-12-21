package pixelacademy.inventario;

/**
 * Objeto del inventario (Anexo C.2). Solo el catálogo crea objetos, por eso el
 * constructor es de paquete: el resto de módulos recibe objetos, no los fabrica.
 *
 * Regla por defecto: una unidad por espacio (Anexo C.1). Los consumibles
 * sobrescriben el apilamiento (principio abierto/cerrado).
 */
public abstract class Objeto {
    private final String id;
    private final String nombre;
    private final String descripcion;
    private final boolean esencial;

    Objeto(String id, String nombre, String descripcion, boolean esencial) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.esencial = esencial;
    }

    /** Armas, herramientas, llaves y objetos especiales: una unidad por espacio (Anexo C.1). */
    public boolean verificarApilamiento(Objeto otro, int cantidadActual) {
        return false;
    }

    /** Los objetos esenciales para el progreso no se descartan (RN-38). */
    public boolean verificarDescarte() {
        return !esencial;
    }

    // ---- Ayudas internas del módulo (visibilidad de paquete) ----

    boolean tieneMismoIdQue(Objeto otro) {
        return otro != null && id.equals(otro.id);
    }

    /** Identificador del Anexo C.2, usado como idReferencia de OBJETO_OBTENIDO. */
    public String obtenerId() {
        return id;
    }

    /** Nombre del tipo que se muestra al jugador (rfgi3). */
    abstract String nombreTipo();

    /** rfgi1: el objeto se dibuja a sí mismo en un espacio de la barra. */
    void mostrarEnEspacio(VistaInventario vista, int indice, int cantidad,
                          boolean seleccionado, boolean equipado) {
        vista.mostrarEspacio(indice, id, nombre, cantidad, seleccionado, equipado);
    }

    /** rfgi3: nombre, tipo y función del objeto seleccionado. */
    void describirEn(VistaInventario vista) {
        vista.mostrarDetalle(nombre, nombreTipo(), descripcion);
    }
}
