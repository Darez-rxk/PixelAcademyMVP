package pixelacademy.misiones;

import java.util.List;
import pixelacademy.mundo.Facultad;

/**
 * Progreso por nivel y global (rfmp10, RN-19, Anexo E.3).
 * Lee niveles y misiones pidiéndoles acciones: a la misión, si es obligatoria del nivel y está
 * completa; al nivel, si su victoria (jefe derrotado, RN-31) ya ocurrió.
 */
public class Progreso {
    private static final float PESO_MISIONES = 0.70f;
    private static final float PESO_JEFES = 0.30f;
    /** Anexo H: exactamente 1 jefe final por nivel. */
    private static final int JEFES_POR_NIVEL = 1;

    private float porcentajeNivel;
    private float porcentajeGlobal;

    /**
     * El número de cada nivel es su posición en la lista (1, 2, 3). El "nivel actual" es el último
     * que puede iniciarse (supuesto, ver reporte).
     */
    public void calcular(List<Facultad> niveles, List<Mision> misiones) {
        if (niveles == null || niveles.isEmpty()) {
            porcentajeNivel = 0f;
            porcentajeGlobal = 0f;
            return;
        }
        List<Mision> lista = misiones == null ? List.of() : misiones;
        float suma = 0f;
        float actual = 0f;
        for (int i = 0; i < niveles.size(); i++) {
            int numero = i + 1;
            Facultad nivel = niveles.get(i);
            int totalMisiones = 0;
            int completadas = 0;
            for (Mision mision : lista) {
                if (mision.esObligatoriaDelNivel(numero)) {
                    totalMisiones++;
                    if (mision.verificarCompletitud()) {
                        completadas++;
                    }
                }
            }
            int jefesDerrotados = nivel.evaluarVictoria() ? 1 : 0;
            float pn = porcentajeDeNivel(totalMisiones, completadas, JEFES_POR_NIVEL, jefesDerrotados);
            suma += pn;
            if (i == 0 || nivel.verificarIngreso()) {
                actual = pn;
            }
        }
        porcentajeNivel = actual;
        porcentajeGlobal = acotar(redondear(suma / niveles.size()));
    }

    // --- Lecturas para el HUD y el panel de historial. Pendientes de aprobación de M0. ---

    public float getPorcentajeNivel() {
        return porcentajeNivel;
    }

    public float getPorcentajeGlobal() {
        return porcentajeGlobal;
    }

    // --- Uso interno del paquete ---

    /** Pₙ = (Wm·mₙ/Mₙ + Wj·jₙ/Jₙ)·100, con los casos de división por cero y numeradores acotados de E.3. */
    static float porcentajeDeNivel(int totalMisiones, int misionesCompletas, int totalJefes, int jefesDerrotados) {
        int m = Math.min(Math.max(misionesCompletas, 0), totalMisiones);
        int j = Math.min(Math.max(jefesDerrotados, 0), totalJefes);
        float pn;
        if (totalMisiones <= 0 && totalJefes <= 0) {
            pn = 0f;
        } else if (totalJefes <= 0) {
            pn = (float) m / totalMisiones * 100f;
        } else if (totalMisiones <= 0) {
            pn = (float) j / totalJefes * 100f;
        } else {
            pn = (PESO_MISIONES * m / totalMisiones + PESO_JEFES * j / totalJefes) * 100f;
        }
        return acotar(redondear(pn));
    }

    void restaurar(float nivelGuardado, float globalGuardado) {
        porcentajeNivel = acotar(nivelGuardado);
        porcentajeGlobal = acotar(globalGuardado);
    }

    private static float redondear(float valor) {
        return Math.round(valor * 10f) / 10f;
    }

    private static float acotar(float valor) {
        return Math.max(0f, Math.min(100f, valor));
    }
}
