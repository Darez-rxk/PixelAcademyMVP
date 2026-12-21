package pixelacademy.personajes;

import pixelacademy.misiones.Recompensa;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.nucleo.ReceptorRecompensa;

/**
 * Evolución del personaje: topes de las mejoras permanentes, contador de mejoras y
 * experiencia (rfep16 a rfep20, Anexo A.4). Receptor de recompensas EXPERIENCIA (punto 9).
 *
 * Diagrama final 1.0: antes se llamaba EvolucionPersonaje.
 *
 * Responsabilidad única: AtributoVital guarda el valor; Evolucion sabe hasta dónde puede
 * crecer cada atributo (topes 200 y 50) y cuántas mejoras se aplicaron.
 */
public class Evolucion implements ReceptorRecompensa {
    private static final int TOPE_SALUD = 200;
    private static final int TOPE_MANA = 50;
    private static final int EXPERIENCIA_MAXIMA_POR_RECOMPENSA = 9999;

    private int experiencia;
    private int mejorasAplicadas;

    Evolucion() {
        this.experiencia = 0;
        this.mejorasAplicadas = 0;
    }

    /**
     * CU-PER-015 a CU-PER-018: sube el máximo del atributo en "cantidad" si no pasa de su
     * tope y cuenta la mejora (rfep18). Si lo pasa, no cambia nada (rfep17) y devuelve
     * false, para que Inventario no descuente el consumible (RN-06).
     */
    public boolean aplicarEvolucion(AtributoVital atributo, int cantidad) {
        if (atributo == null || cantidad <= 0) {
            return false;
        }
        TipoAtributo tipo = atributo.verificarTipo(TipoAtributo.SALUD) ? TipoAtributo.SALUD : TipoAtributo.MANA;
        if (!autorizarMejora(tipo, atributo.obtenerValorMaximo() + cantidad)) {
            return false;
        }
        atributo.aumentarMaximo(cantidad);
        return true;
    }

    /** Autoriza el nuevo máximo si no pasa del tope y cuenta la mejora. */
    private boolean autorizarMejora(TipoAtributo atributo, int nuevoMaximo) {
        if (atributo == null || nuevoMaximo > topeDe(atributo)) {
            return false;
        }
        mejorasAplicadas++;
        return true;
    }

    /** rfep20: suma puntos a la experiencia acumulada (no hay subida de nivel en esta versión). */
    public void ganarExperiencia(int puntos) {
        if (puntos > 0) {
            experiencia += puntos;
        }
    }

    /** CU-PER-019: acepta recompensas EXPERIENCIA con cantidad de 1 a 9999. */
    @Override
    public boolean recibirRecompensa(Recompensa recompensa) {
        if (recompensa == null || recompensa.getTipo() != TipoRecompensa.EXPERIENCIA) {
            return false;
        }
        int cantidad = recompensa.getCantidad();
        if (cantidad < 1 || cantidad > EXPERIENCIA_MAXIMA_POR_RECOMPENSA) {
            return false;
        }
        ganarExperiencia(cantidad);
        return true;
    }

    private static int topeDe(TipoAtributo atributo) {
        return atributo == TipoAtributo.SALUD ? TOPE_SALUD : TOPE_MANA;
    }

    /** Consultas para el HUD y el progreso (regla 5 del contrato). */
    public int getExperiencia() {
        return experiencia;
    }

    public int getMejorasAplicadas() {
        return mejorasAplicadas;
    }
}
