package pixelacademy.inventario;

/**
 * Un espacio de la barra de inventario: un objeto y su cantidad.
 * La regla de apilamiento la decide el objeto (verificarApilamiento), no el Slot.
 */
public class Slot {
    private int cantidad;
    private Objeto objeto;

    public boolean verificarVacio() {
        return objeto == null;
    }

    public boolean verificarApilamiento(Objeto objeto) {
        return !verificarVacio() && this.objeto.verificarApilamiento(objeto, cantidad);
    }

    public boolean agregar(Objeto objeto) {
        if (objeto == null) {
            return false;
        }
        if (verificarVacio()) {
            this.objeto = objeto;
            this.cantidad = 1;
            return true;
        }
        if (verificarApilamiento(objeto)) {
            cantidad++;
            return true;
        }
        return false;
    }

    /** Descuenta una unidad y libera el espacio al llegar a cero (rfuo12). */
    public void quitarUnidad() {
        if (verificarVacio()) {
            return;
        }
        cantidad--;
        if (cantidad <= 0) {
            vaciar();
        }
    }

    /** Elimina todas las unidades del espacio (descarte, Anexo C.1). */
    public void vaciar() {
        objeto = null;
        cantidad = 0;
    }

    // ---- Ayudas internas del módulo (visibilidad de paquete) ----

    /** Copia para simular una entrega sin tocar el inventario real (rfao6). */
    Slot copia() {
        Slot copia = new Slot();
        copia.objeto = objeto;
        copia.cantidad = cantidad;
        return copia;
    }

    Objeto contenido() {
        return objeto;
    }

    boolean contiene(Object otro) {
        return otro != null && objeto == otro;
    }

    void mostrarEn(VistaInventario vista, int indice, boolean seleccionado, boolean equipado) {
        if (verificarVacio()) {
            vista.mostrarEspacioVacio(indice);
        } else {
            objeto.mostrarEnEspacio(vista, indice, cantidad, seleccionado, equipado);
        }
    }
}
