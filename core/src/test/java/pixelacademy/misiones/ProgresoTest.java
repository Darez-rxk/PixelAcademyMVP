package pixelacademy.misiones;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import pixelacademy.mundo.Facultad;

class ProgresoTest {

    @Test
    void formulaDelAnexoE3() {
        assertEquals(70.0f, Progreso.porcentajeDeNivel(2, 2, 1, 0));
        assertEquals(100.0f, Progreso.porcentajeDeNivel(2, 2, 1, 1));
        assertEquals(53.3f, Progreso.porcentajeDeNivel(3, 1, 1, 1));   // 23,33 + 30 = 53,3
        assertEquals(30.0f, Progreso.porcentajeDeNivel(3, 0, 1, 1));
    }

    @Test
    void casosSinDivisionPorCero() {
        assertEquals(50.0f, Progreso.porcentajeDeNivel(2, 1, 0, 0));
        assertEquals(100.0f, Progreso.porcentajeDeNivel(0, 0, 1, 1));
        assertEquals(0.0f, Progreso.porcentajeDeNivel(0, 0, 0, 0));
    }

    @Test
    void numeradoresAcotados() {
        assertEquals(100.0f, Progreso.porcentajeDeNivel(1, 5, 1, 3));
    }

    @Test
    void calculaNivelActualYGlobal() {
        Mision completa = Fabrica.mision("MIS-001", 1);
        completa.activar();
        completa.registrarEvento(Fabrica.rivalDerrotado());
        Mision pendiente = Fabrica.mision("MIS-002", 1);
        List<Facultad> niveles = List.of(new NivelFalso(true, false), new NivelFalso(false, false), new NivelFalso(false, false));

        Progreso progreso = new Progreso();
        progreso.calcular(niveles, List.of(completa, pendiente));

        assertEquals(35.0f, progreso.getPorcentajeNivel());   // 0,7 × 1/2 × 100
        assertEquals(11.7f, progreso.getPorcentajeGlobal());  // (35 + 0 + 0) / 3
    }

    @Test
    void jefeDerrotadoSumaTreintaPorCiento() {
        List<Facultad> niveles = List.of(new NivelFalso(true, true), new NivelFalso(true, false));
        Progreso progreso = new Progreso();
        progreso.calcular(niveles, List.of());
        assertEquals(0.0f, progreso.getPorcentajeNivel());   // el actual es el nivel 2
        assertEquals(50.0f, progreso.getPorcentajeGlobal()); // nivel 1 sin misiones obligatorias: 100 %
    }

    @Test
    void sinNivelesTodoEnCero() {
        Progreso progreso = new Progreso();
        progreso.calcular(List.of(), List.of());
        assertEquals(0.0f, progreso.getPorcentajeGlobal());
    }
}