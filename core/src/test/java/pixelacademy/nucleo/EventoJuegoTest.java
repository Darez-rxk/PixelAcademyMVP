package pixelacademy.nucleo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class EventoJuegoTest {

    @Test
    void verificarCoincidenciaElMismoTipoEIdentificador() {
        EventoJuego evento = new EventoJuego(TipoEvento.ENEMIGO_DERROTADO, "estudiante_rival");
        assertTrue(evento.verificarCoincidencia(TipoEvento.ENEMIGO_DERROTADO, "estudiante_rival"));
    }

    @Test
    void noCoincideSiCambiaElTipoOElIdentificador() {
        EventoJuego evento = new EventoJuego(TipoEvento.ENEMIGO_DERROTADO, "estudiante_rival");
        assertFalse(evento.verificarCoincidencia(TipoEvento.JEFE_DERROTADO, "estudiante_rival"));
        assertFalse(evento.verificarCoincidencia(TipoEvento.ENEMIGO_DERROTADO, "ayudante_catedra"));
    }

    @Test
    void idNuloCoincideConCualquierEntidadDelMismoTipo() {
        EventoJuego evento = new EventoJuego(TipoEvento.JEFE_DERROTADO, "profesor_programacion");
        assertTrue(evento.verificarCoincidencia(TipoEvento.JEFE_DERROTADO, null));
        assertFalse(evento.verificarCoincidencia(TipoEvento.ENEMIGO_DERROTADO, null));
    }

    @Test
    void rechazaTipoNulo() {
        assertThrows(NullPointerException.class, () -> new EventoJuego(null, "estudiante_rival"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"Estudiante_rival", "estudiante rival", "_rival", "rival_", "doble__guion",
            "cafe_político", "a_identificador_que_tiene_mas_de_cuarenta_c"})
    void rechazaIdentificadoresFueraDelAnexoE12(String id) {
        assertThrows(IllegalArgumentException.class, () -> new EventoJuego(TipoEvento.OBJETO_OBTENIDO, id));
    }

    @ParameterizedTest
    @ValueSource(strings = {"bebida_energetica", "entidad_ejemplo_01", "a", "llave_mecanica"})
    void aceptaIdentificadoresDelAnexoE12(String id) {
        assertDoesNotThrow(() -> new EventoJuego(TipoEvento.OBJETO_OBTENIDO, id));
    }
}
