package pixelacademy.inventario;

import pixelacademy.mundo.ReceptorDeObjeto;

/** Doble de Puerta/Barricada (Módulo 2): acepta solo si el objeto es compatible con su id (punto 5). */
class ReceptorFalso implements ReceptorDeObjeto {
    private final String idElemento;
    private final boolean confirma;
    int solicitudes;

    ReceptorFalso(String idElemento, boolean confirma) {
        this.idElemento = idElemento;
        this.confirma = confirma;
    }

    @Override
    public boolean recibirObjeto(UtilizableEnEscenario objeto) {
        solicitudes++;
        return confirma && objeto.verificarCompatibilidad(idElemento);
    }
}
