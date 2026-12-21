package pixelacademy.mundo;

import pixelacademy.inventario.UtilizableEnEscenario;

/**
 * «interface» agregada en integración (la usa Inventario): elemento sobre el que se usa una
 * llave o herramienta. La implementan Puerta y Barricada. Devuelve true solo si la puerta
 * se abrió o la barricada se rompió.
 */
public interface ReceptorDeObjeto {
    boolean recibirObjeto(UtilizableEnEscenario objeto);
}
