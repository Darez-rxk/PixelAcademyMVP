package pixelacademy.personajes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.math.Vector2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("MovimientoPersonaje (diagrama final 1.0)")
class MovimientoPersonajeTest {
    private MovimientoPersonaje movimiento;

    @BeforeEach
    void crear() {
        movimiento = new MovimientoPersonaje(100f, 0.5f);
    }

    @Test
    void elDesplazamientoEsVelocidadPorDeltaEnLaDireccion() {
        assertEquals(new Vector2(50, 0), movimiento.mover(Direccion.DERECHA, 0.5f));
        assertEquals(new Vector2(0, -100), movimiento.mover(Direccion.ABAJO, 1f));
    }

    @Test
    void sinDireccionODeltaNoHayDesplazamiento() {
        assertEquals(new Vector2(), movimiento.mover(null, 1f));
        assertEquals(new Vector2(), movimiento.mover(Direccion.ARRIBA, 0f));
    }

    @Test
    void modificarVelocidadMultiplicaLaBaseYConUnoVuelve() {
        movimiento.modificarVelocidad(1.5f);
        assertEquals(new Vector2(150, 0), movimiento.mover(Direccion.DERECHA, 1f));
        movimiento.modificarVelocidad(1f);
        assertEquals(new Vector2(100, 0), movimiento.mover(Direccion.DERECHA, 1f));
        movimiento.modificarVelocidad(0f);
        assertEquals(new Vector2(100, 0), movimiento.mover(Direccion.DERECHA, 1f), "factor no positivo se ignora");
    }

    @Test
    void enElSueloSoloHayUnSalto() {
        assertTrue(movimiento.saltar());
        assertTrue(movimiento.verificarEnElAire());
        assertFalse(movimiento.saltar(), "no hay segundo salto sin Doble salto");
    }

    @Test
    void alAterrizarRecuperaElSalto() {
        movimiento.saltar();
        movimiento.actualizar(0.5f);
        assertFalse(movimiento.verificarEnElAire());
        assertTrue(movimiento.saltar());
    }

    @Test
    void conSaltoAdicionalHayDosSaltosHastaAterrizar() {
        movimiento.habilitarSaltoAdicional();
        assertTrue(movimiento.saltar());
        assertTrue(movimiento.saltar());
        assertFalse(movimiento.saltar());
        movimiento.actualizar(0.5f);
        assertTrue(movimiento.saltar());
        assertFalse(movimiento.saltar(), "al aterrizar vuelve a 1 salto");
    }

    @Test
    void reiniciarLoDejaEnElSueloYAVelocidadBase() {
        movimiento.modificarVelocidad(1.5f);
        movimiento.saltar();
        movimiento.reiniciar();
        assertFalse(movimiento.verificarEnElAire());
        assertEquals(new Vector2(100, 0), movimiento.mover(Direccion.DERECHA, 1f));
    }
}
