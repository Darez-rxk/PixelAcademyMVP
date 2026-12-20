package pixelacademy.inventario;

/**
 * Lo que la barra de inventario del HUD necesita mostrar (rfgi1, rfgi3, rfao6).
 * La pantalla (núcleo) implementa esta interfaz y el Inventario la "pinta":
 * se piden acciones en vez de exponer getters (inversión de dependencias:
 * Inventario no conoce LibGDX).
 *
 * Aprobada por el chat de integración (contrato v4).
 */
public interface VistaInventario {
    void mostrarEspacio(int indice, String idObjeto, String nombre, int cantidad,
                        boolean seleccionado, boolean equipado);

    void mostrarEspacioVacio(int indice);

    /** rfgi3: nombre, tipo y función del objeto seleccionado. */
    void mostrarDetalle(String nombre, String tipo, String funcion);

    /** Mensajes de estado, p. ej. «Inventario lleno» (rfao6). */
    void mostrarMensaje(String mensaje);
}
