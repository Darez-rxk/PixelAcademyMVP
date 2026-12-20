package pixelacademy.misiones;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ValidadorIdentificadoresTest {

    @ParameterizedTest
    @ValueSource(strings = {"MIS-001", "MIS-999", "MIS-120"})
    void aceptaCodigosDeMisionValidos(String id) {
        assertTrue(ValidadorIdentificadores.esCodigoValido(id, "MIS"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"MIS-000", "MIS-1", "mis-001", "MIS_001", "MIS-0012", "LOG-001", "MIS-00a", " MIS-01", "MIS -01"})
    void rechazaCodigosDeMisionInvalidos(String id) {
        assertFalse(ValidadorIdentificadores.esCodigoValido(id, "MIS"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"profesor_programacion", "herramienta_laboratorio", "entidad_ejemplo_01", "a"})
    void aceptaEntidadesValidas(String id) {
        assertTrue(ValidadorIdentificadores.esEntidadValida(id));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "_inicio", "fin_", "doble__guion", "Mayuscula", "con espacio", "tilde_á",
            "una_cadena_de_texto_con_mas_de_cuarenta_c"})
    void rechazaEntidadesInvalidas(String id) {
        assertFalse(ValidadorIdentificadores.esEntidadValida(id));
    }
}
