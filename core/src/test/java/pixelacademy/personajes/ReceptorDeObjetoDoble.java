package pixelacademy.personajes;

import pixelacademy.inventario.UtilizableEnEscenario;
import pixelacademy.mundo.ReceptorDeObjeto;

/** Doble de una puerta o barricada (Módulo 2). */
class ReceptorDeObjetoDoble implements ReceptorDeObjeto {
    @Override
    public boolean recibirObjeto(UtilizableEnEscenario objeto) {
        return true;
    }
}
