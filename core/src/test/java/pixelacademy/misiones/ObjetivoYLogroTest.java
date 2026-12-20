package pixelacademy.misiones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

class ObjetivoYLogroTest {

    @Test
    void objetivoAvanzaSoloConEventosQueCoinciden() {
        Objetivo objetivo = new Objetivo("Derrota rivales", TipoEvento.ENEMIGO_DERROTADO, "estudiante_rival", 2);
        objetivo.registrarAvance(new EventoJuego(TipoEvento.ENEMIGO_DERROTADO, "ayudante_catedra"));
        objetivo.registrarAvance(new EventoJuego(TipoEvento.OBJETO_OBTENIDO, "estudiante_rival"));
        assertEquals("Derrota rivales: 0/2", objetivo.describirAvance());
        objetivo.registrarAvance(Fabrica.rivalDerrotado());
        assertEquals("Derrota rivales: 1/2", objetivo.describirAvance());
        assertFalse(objetivo.verificarCumplimiento());
    }

    @Test
    void objetivoNuncaSuperaLaMeta() {
        Objetivo objetivo = new Objetivo("Derrota rivales", TipoEvento.ENEMIGO_DERROTADO, "estudiante_rival", 1);
        objetivo.registrarAvance(Fabrica.rivalDerrotado());
        objetivo.registrarAvance(Fabrica.rivalDerrotado());
        assertTrue(objetivo.verificarCumplimiento());
        assertEquals("Derrota rivales: 1/1", objetivo.describirAvance());
    }

    @Test
    void logroSeDesbloqueaYAvisaUnaSolaVez() {
        Logro logro = new Logro("LOG-001", "Cazador", TipoEvento.ENEMIGO_DERROTADO, null, 2, null);
        assertFalse(logro.evaluar(new EventoJuego(TipoEvento.ENEMIGO_DERROTADO, "ayudante_catedra")));
        assertTrue(logro.evaluar(Fabrica.rivalDerrotado()));
        assertFalse(logro.evaluar(Fabrica.rivalDerrotado()), "RN-21: solo se notifica una vez");
        assertTrue(logro.estaDesbloqueado());
        assertNotNull(logro.fechaDesbloqueo());
    }

    @Test
    void logroConReferenciaIgnoraOtrasEntidades() {
        Logro logro = new Logro("LOG-002", "Jefe", TipoEvento.JEFE_DERROTADO, "profesor_programacion", 1, null);
        assertFalse(logro.evaluar(new EventoJuego(TipoEvento.JEFE_DERROTADO, "ingeniero_experto")));
        assertTrue(logro.evaluar(new EventoJuego(TipoEvento.JEFE_DERROTADO, "profesor_programacion")));
    }

    @Test
    void recompensaDeLogroQuedaPendienteHastaEntregarse() {
        Recompensa premio = new Recompensa("log_001_1", TipoRecompensa.OBJETO, "esencia_mana", 1);
        Logro logro = new Logro("LOG-001", "Cazador", TipoEvento.ENEMIGO_DERROTADO, null, 1, premio);
        assertNull(logro.recompensaPendiente());
        logro.evaluar(Fabrica.rivalDerrotado());
        assertEquals(premio, logro.recompensaPendiente());
        premio.entregarA(new ReceptorFalso());
        assertNull(logro.recompensaPendiente());
    }
}
