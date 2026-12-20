package pixelacademy.inventario;

import pixelacademy.personajes.Apariencia;
import pixelacademy.personajes.TipoAtributo;
import pixelacademy.personajes.Personaje;

/** Doble de Personaje (Módulo 1): decide si acepta efectos y si puede actuar. */
class PersonajeFalso extends Personaje {
    boolean puedeActuar = true;
    boolean aceptaEfecto = true;
    String ultimaLlamada;
    TipoAtributo ultimoAtributo;
    int ultimaCantidad;

    PersonajeFalso() {
        super("prueba", new Apariencia("negro", "cafe", "clara", "uniforme"), new pixelacademy.nucleo.BusEventos(), new CatalogoObjetos());
    }

    @Override
    public boolean puedeActuar() {
        return puedeActuar;
    }

    @Override
    public boolean recuperar(TipoAtributo atributo, int cantidad) {
        return registrar("recuperar", atributo, cantidad);
    }

    @Override
    public boolean aplicarEvolucion(TipoAtributo atributo, int cantidad) {
        return registrar("aplicarEvolucion", atributo, cantidad);
    }

    private boolean registrar(String llamada, TipoAtributo atributo, int cantidad) {
        ultimaLlamada = llamada;
        ultimoAtributo = atributo;
        ultimaCantidad = cantidad;
        return aceptaEfecto;
    }
}
