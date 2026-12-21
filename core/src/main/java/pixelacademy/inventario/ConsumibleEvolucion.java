package pixelacademy.inventario;

import pixelacademy.personajes.TipoAtributo;
import pixelacademy.personajes.Personaje;

/**
 * Consumible de evolución: incrementa el máximo del atributo (rfuo9). Personajes
 * valida el tope (200 salud, 50 maná) y rechaza si ya se alcanzó (RN-06).
 * Hereda el apilamiento de Consumible (Anexo C.1).
 */
public class ConsumibleEvolucion extends Consumible {

    ConsumibleEvolucion(String id, String nombre, String descripcion,
                        TipoAtributo atributo, int cantidad) {
        super(id, nombre, descripcion, atributo, cantidad);
    }

    @Override
    public boolean aplicarA(Personaje personaje) {
        return personaje.aplicarEvolucion(atributo(), cantidadEfecto());
    }

    @Override
    String nombreTipo() {
        return "Consumible de evolución";
    }
}
