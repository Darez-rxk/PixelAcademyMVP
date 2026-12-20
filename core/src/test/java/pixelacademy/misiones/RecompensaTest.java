package pixelacademy.misiones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RecompensaTest {

    @Test
    void seEntregaUnaSolaVez() {
        Recompensa r = new Recompensa("mis_001_1", TipoRecompensa.EXPERIENCIA, "experiencia", 50);
        ReceptorFalso receptor = new ReceptorFalso();
        assertTrue(r.entregarA(receptor));
        assertFalse(r.entregarA(receptor), "RN-14: no se reenvía");
        assertEquals(1, receptor.recibidas.size());
    }

    @Test
    void siElReceptorRechazaQuedaPendiente() {
        Recompensa r = new Recompensa("mis_001_2", TipoRecompensa.OBJETO, "tonico_vitalidad", 1);
        ReceptorFalso receptor = new ReceptorFalso();
        receptor.acepta = false;
        assertFalse(r.entregarA(receptor));
        assertFalse(r.estaEntregada());
        receptor.acepta = true;
        assertTrue(r.entregarA(receptor));
    }

    @Test
    void sinReceptorNoSeEntrega() {
        Recompensa r = new Recompensa("mis_001_1", TipoRecompensa.PODER, "doble_salto", 1);
        assertFalse(r.entregarA(null));
    }
}
