package pixelacademy.personajes;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Apariencia (rfcp2, CU-PER-002)")
class AparienciaTest {
    private static final String D = Apariencia.POR_DEFECTO;

    @Test
    void guardaLosRasgosElegidos() {
        Apariencia apariencia = new Apariencia("rojo", "verde", "clara", "deportiva");
        assertTrue(apariencia.tieneRasgos("rojo", "verde", "clara", "deportiva"));
    }

    @Test
    void losRasgosNoSeleccionadosTomanElValorPorDefecto() {
        Apariencia apariencia = new Apariencia(null, "", "  ", "formal");
        assertTrue(apariencia.tieneRasgos(D, D, D, "formal"));
    }

    @Test
    void laAparienciaPorDefectoTieneTodosLosRasgosPorDefecto() {
        assertTrue(Apariencia.porDefecto().tieneRasgos(D, D, D, D));
    }
}
