package pixelacademy.inventario;

import pixelacademy.personajes.TipoAtributo;
import pixelacademy.personajes.Personaje;

/**
 * Consumible de recuperación (Anexo C.2). Pide a Personajes que aplique el
 * efecto; Inventario solo descuenta si Personajes confirma (punto 2, RN-15).
 */
public class Consumible extends Objeto implements AplicableAPersonaje {
    private static final int MAXIMO_POR_ESPACIO = 10;   // Anexo C.1, RN-34

    private final TipoAtributo atributo;
    private final int cantidad;   // puntos del efecto, no unidades apiladas

    Consumible(String id, String nombre, String descripcion,
               TipoAtributo atributo, int cantidad) {
        super(id, nombre, descripcion, false);
        this.atributo = atributo;
        this.cantidad = cantidad;
    }

    @Override
    public boolean aplicarA(Personaje personaje) {
        return personaje.recuperar(atributo, cantidad);
    }

    /** Mismo identificador y menos de 10 unidades en el espacio (RN-34). */
    @Override
    public boolean verificarApilamiento(Objeto otro, int cantidadActual) {
        return tieneMismoIdQue(otro) && cantidadActual < MAXIMO_POR_ESPACIO;
    }

    @Override
    String nombreTipo() {
        return "Consumible";
    }

    TipoAtributo atributo() {
        return atributo;
    }

    int cantidadEfecto() {
        return cantidad;
    }
}
