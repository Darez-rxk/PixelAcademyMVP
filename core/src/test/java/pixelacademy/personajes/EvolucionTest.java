package pixelacademy.personajes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pixelacademy.misiones.Recompensa;
import pixelacademy.misiones.TipoRecompensa;

@DisplayName("Evolucion (rfep16 a rfep20, Anexo A.4)")
class EvolucionTest {
    private Evolucion evolucion;

    @BeforeEach
    void crear() {
        evolucion = new Evolucion();
    }

    @Test
    void subeElMaximoDeSaludHastaDoscientosYRechazaPorEncima() {
        AtributoVital salud = new AtributoVital(TipoAtributo.SALUD, 180);
        assertTrue(evolucion.aplicarEvolucion(salud, 20));
        assertEquals(200, salud.obtenerValorMaximo());
        assertFalse(evolucion.aplicarEvolucion(salud, 20));
        assertEquals(200, salud.obtenerValorMaximo(), "rechazada: sin cambios (rfep17)");
    }

    @Test
    void subeElMaximoDeManaHastaCincuentaYRechazaPorEncima() {
        AtributoVital mana = new AtributoVital(TipoAtributo.MANA, 45);
        assertTrue(evolucion.aplicarEvolucion(mana, 5));
        assertFalse(evolucion.aplicarEvolucion(mana, 5));
        assertEquals(50, mana.obtenerValorMaximo());
    }

    @Test
    void cuentaSoloLasMejorasAplicadas() {
        AtributoVital mana = new AtributoVital(TipoAtributo.MANA, 45);
        evolucion.aplicarEvolucion(mana, 5);
        evolucion.aplicarEvolucion(mana, 5);
        evolucion.aplicarEvolucion(new AtributoVital(TipoAtributo.SALUD, 100), 20);
        assertEquals(2, evolucion.getMejorasAplicadas());
    }

    @Test
    void rechazaAtributoNuloOCantidadNoPositiva() {
        assertFalse(evolucion.aplicarEvolucion(null, 5));
        assertFalse(evolucion.aplicarEvolucion(new AtributoVital(TipoAtributo.MANA, 20), 0));
        assertEquals(0, evolucion.getMejorasAplicadas());
    }

    @Test
    void acumulaExperienciaDeLasRecompensas() {
        assertTrue(evolucion.recibirRecompensa(new Recompensa("r1", TipoRecompensa.EXPERIENCIA, "", 150)));
        assertTrue(evolucion.recibirRecompensa(new Recompensa("r2", TipoRecompensa.EXPERIENCIA, "", 9999)));
        assertEquals(10149, evolucion.getExperiencia());
    }

    @Test
    void rechazaCantidadesFueraDeRangoYOtrosTipos() {
        assertFalse(evolucion.recibirRecompensa(new Recompensa("r1", TipoRecompensa.EXPERIENCIA, "", 0)));
        assertFalse(evolucion.recibirRecompensa(new Recompensa("r2", TipoRecompensa.EXPERIENCIA, "", 10000)));
        assertFalse(evolucion.recibirRecompensa(new Recompensa("r3", TipoRecompensa.PODER, "doble_salto", 1)));
        assertFalse(evolucion.recibirRecompensa(null));
        assertEquals(0, evolucion.getExperiencia());
    }

    @Test
    void ganarExperienciaIgnoraPuntosNoPositivos() {
        evolucion.ganarExperiencia(-5);
        evolucion.ganarExperiencia(0);
        assertEquals(0, evolucion.getExperiencia());
    }
}
