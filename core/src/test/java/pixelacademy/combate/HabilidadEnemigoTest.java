package pixelacademy.combate;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class HabilidadEnemigoTest {

    @Test
    void ataqueEsElPisoDelProducto_RN23() {
        assertEquals(24, new HabilidadEnemigo("h", 1.5f, 50f, 2f).calcularAtaque(16));
        assertEquals(14, new HabilidadEnemigo("h", 1.3f, 50f, 2f).calcularAtaque(11)); // 14,3
    }

    @Test
    void recargaBloqueaHastaCumplirElIntervalo_rfhc12() {
        HabilidadEnemigo h = new HabilidadEnemigo("h", 1f, 50f, 1.5f);
        assertTrue(h.verificarRecarga());
        h.activar();
        assertFalse(h.verificarRecarga());
        h.actualizarRecarga(1.0f);
        assertFalse(h.verificarRecarga());
        h.actualizarRecarga(0.5f);
        assertTrue(h.verificarRecarga());
    }

    @Test
    void reducirRecarga25PorCiento_RN30() {
        HabilidadEnemigo h = new HabilidadEnemigo("h", 1f, 50f, 4.0f);
        h.reducirRecarga(0.25f);
        h.activar();
        h.actualizarRecarga(2.99f);
        assertFalse(h.verificarRecarga());
        h.actualizarRecarga(0.01f);
        assertTrue(h.verificarRecarga(), "4,0 s × 0,75 = 3,0 s");
    }

    @Test
    void restablecerVuelveALaRecargaDelCatalogo() {
        HabilidadEnemigo h = new HabilidadEnemigo("h", 1f, 50f, 4.0f);
        h.reducirRecarga(0.25f);
        h.activar();
        h.restablecer();
        assertTrue(h.verificarRecarga());
        h.activar();
        h.actualizarRecarga(3.5f);
        assertFalse(h.verificarRecarga(), "vuelve a 4,0 s");
    }

    @Test
    void alcance() {
        HabilidadEnemigo h = new HabilidadEnemigo("h", 1f, 40f, 1f);
        assertTrue(h.estaEnAlcance(40f));
        assertFalse(h.estaEnAlcance(40.1f));
    }

    @Test
    void validaRangosDelERS() {
        assertThrows(IllegalArgumentException.class, () -> new HabilidadEnemigo("h", 0.9f, 10f, 1f));
        assertThrows(IllegalArgumentException.class, () -> new HabilidadEnemigo("h", 1.9f, 10f, 1f));
        assertThrows(IllegalArgumentException.class, () -> new HabilidadEnemigo("h", 1f, 10f, 0.2f));
        assertThrows(IllegalArgumentException.class, () -> new HabilidadEnemigo("h", 1f, 10f, 15.1f));
        assertThrows(IllegalArgumentException.class, () -> new HabilidadEnemigo(" ", 1f, 10f, 1f));
    }
}
