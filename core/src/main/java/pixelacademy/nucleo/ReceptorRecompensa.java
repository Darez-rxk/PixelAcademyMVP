package pixelacademy.nucleo;

import pixelacademy.misiones.Recompensa;

/**
 * Clase compartida congelada (contrato v3, punto 9).
 * Un receptor por tipo de recompensa: EXPERIENCIA → Evolucion,
 * PODER → GestorHabilidades, OBJETO → Inventario, DESBLOQUEO_ZONA → Nivel,
 * HABILITAR_JEFE → SistemaCombate.
 */
public interface ReceptorRecompensa {
    /** @return false si no pudo recibirla (Misiones no la marca como entregada). */
    boolean recibirRecompensa(Recompensa recompensa);
}
