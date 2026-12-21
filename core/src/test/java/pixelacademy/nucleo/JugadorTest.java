package pixelacademy.nucleo;

import com.badlogic.gdx.Input.Keys;
import org.junit.jupiter.api.Test;

import java.util.List;

import pixelacademy.misiones.GestorGuardado;
import pixelacademy.misiones.GestorMisiones;
import pixelacademy.misiones.Progreso;
import pixelacademy.nucleo.DoblesModulos.GestorMisionesDoble;
import pixelacademy.nucleo.DoblesModulos.NivelDoble;
import pixelacademy.nucleo.DoblesModulos.PersonajeDoble;
import pixelacademy.nucleo.DoblesModulos.SistemaCombateDoble;
import pixelacademy.personajes.Apariencia;
import pixelacademy.personajes.Direccion;

import static org.junit.jupiter.api.Assertions.*;

class JugadorTest {

    private final NivelDoble nivel1 = new NivelDoble(true, new DoblesModulos.ControladorNivelDoble());
    private final Juego juego = new Juego(new BusEventos(), List.of(nivel1), new SistemaCombateDoble(),
            new GestorMisionesDoble(), new Progreso(), new GestorGuardado(new GestorMisiones(), new Progreso()), PersonajeDoble::new);
    private final Jugador jugador = new Jugador(juego);

    @Test
    void flujoCompletoCrearSeleccionarIniciarYMover() {
        jugador.solicitarCrearPersonaje("Andres", new Apariencia("negro", "cafe", "trigueno", "uniforme"));
        PersonajeDoble p = (PersonajeDoble) juego.seleccionarPersonaje("Andres");
        jugador.solicitarSeleccionarPersonaje("Andres");
        jugador.solicitarIniciarNivel(1);

        jugador.procesarEntrada(Keys.W);
        juego.actualizar(0.016f);

        assertEquals(1, nivel1.vecesReubicado);
        assertEquals(List.of(Direccion.ARRIBA), p.movimientos);
    }

    @Test
    void escPausaLaPartida() {
        jugador.procesarEntrada(Keys.ESCAPE);
        assertTrue(juego.estaEnPausa());
    }

    @Test
    void teclaSinAccionSeIgnora() {
        assertDoesNotThrow(() -> jugador.procesarEntrada(Keys.Z));
    }

    @Test
    void necesitaUnJuego() {
        assertThrows(NullPointerException.class, () -> new Jugador(null));
    }
}
