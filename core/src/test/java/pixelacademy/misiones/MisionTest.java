package pixelacademy.misiones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

class MisionTest {

    @Test
    void sinPrerrequisitosEmpiezaDisponible() {
        Mision m = Fabrica.mision("MIS-001", 1);
        assertEquals(EstadoMision.DISPONIBLE, m.estado());
        assertTrue(m.verificarActivacion());
    }

    @Test
    void conPrerrequisitosEmpiezaBloqueadaYNoSeActiva() {
        Mision previa = Fabrica.mision("MIS-001", 1);
        Mision m = Fabrica.mision("MIS-002", 1, previa);
        assertEquals(EstadoMision.BLOQUEADA, m.estado());
        assertFalse(m.activar());
    }

    @Test
    void seDesbloqueaCuandoElPrerrequisitoSeCompleta() {
        Mision previa = Fabrica.mision("MIS-001", 1);
        Mision m = Fabrica.mision("MIS-002", 1, previa);
        previa.activar();
        previa.registrarEvento(Fabrica.rivalDerrotado());
        assertTrue(m.desbloquearSiCorresponde());
        assertEquals(EstadoMision.DISPONIBLE, m.estado());
    }

    @Test
    void soloAvanzaSiEstaActiva() {
        Mision m = Fabrica.mision("MIS-001", 1);
        m.registrarEvento(Fabrica.rivalDerrotado());
        assertEquals(List.of(0), m.progresosObjetivos());
        m.activar();
        m.registrarEvento(Fabrica.rivalDerrotado());
        assertTrue(m.verificarCompletitud());
        assertEquals(EstadoMision.COMPLETADA, m.estado());
    }

    @Test
    void seCompletaSoloConTodosLosObjetivos() {
        Mision m = new Mision("MIS-001", "Dos objetivos", "Descripción", true, 1);
        m.agregarObjetivo(new Objetivo("Rival", TipoEvento.ENEMIGO_DERROTADO, "estudiante_rival", 1));
        m.agregarObjetivo(new Objetivo("Bebida", TipoEvento.OBJETO_OBTENIDO, "bebida_energetica", 1));
        m.reiniciar();
        m.activar();
        m.registrarEvento(Fabrica.rivalDerrotado());
        assertFalse(m.verificarCompletitud());
        m.registrarEvento(new EventoJuego(TipoEvento.OBJETO_OBTENIDO, "bebida_energetica"));
        assertTrue(m.verificarCompletitud());
    }

    @Test
    void reclamarSoloDesdeCompletada() {
        Mision m = Fabrica.mision("MIS-001", 1);
        m.marcarReclamada();
        assertEquals(EstadoMision.DISPONIBLE, m.estado());
        m.activar();
        m.registrarEvento(Fabrica.rivalDerrotado());
        m.marcarReclamada();
        assertEquals(EstadoMision.RECLAMADA, m.estado());
        assertTrue(m.verificarCompletitud());
    }

    @Test
    void recompensasDeObjetoVanPrimero() {
        Mision m = Fabrica.mision("MIS-001", 1);
        m.agregarRecompensa(new Recompensa("mis_001_1", TipoRecompensa.EXPERIENCIA, "experiencia", 10));
        m.agregarRecompensa(new Recompensa("mis_001_2", TipoRecompensa.OBJETO, "tonico_vitalidad", 1));
        assertEquals(TipoRecompensa.OBJETO, m.recompensasPendientes().get(0).getTipo());
    }
}
