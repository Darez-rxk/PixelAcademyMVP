package pixelacademy.inventario;

import java.util.ArrayList;
import java.util.List;

/** Doble de la pantalla del HUD: anota lo que el inventario pide mostrar. */
class VistaFalsa implements VistaInventario {
    final List<String> espacios = new ArrayList<>();
    final List<String> mensajes = new ArrayList<>();
    String detalle;

    @Override
    public void mostrarEspacio(int indice, String idObjeto, String nombre, int cantidad,
                               boolean seleccionado, boolean equipado) {
        espacios.add(indice + ":" + idObjeto + "x" + cantidad
                + (seleccionado ? ":sel" : "") + (equipado ? ":eq" : ""));
    }

    @Override
    public void mostrarEspacioVacio(int indice) {
        espacios.add(indice + ":vacio");
    }

    @Override
    public void mostrarDetalle(String nombre, String tipo, String funcion) {
        detalle = nombre + "|" + tipo + "|" + funcion;
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        mensajes.add(mensaje);
    }
}
