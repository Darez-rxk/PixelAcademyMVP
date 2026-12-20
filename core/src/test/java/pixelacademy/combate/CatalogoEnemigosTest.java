package pixelacademy.combate;

import static org.junit.jupiter.api.Assertions.*;

import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import pixelacademy.combate.Dobles.BusDoble;

class CatalogoEnemigosTest {

    @ParameterizedTest
    @ValueSource(strings = {"estudiante_rival", "ayudante_catedra", "tecnico_taller",
            "profesor_estricto", "guardia_campus", "asistente_administrativo"})
    void creaLosSeisEnemigosComunes_AnexoD1(String id) {
        Enemigo e = CatalogoEnemigos.crearEnemigo(id, new Vector2(10, 20), new BusDoble());
        assertEquals(new Vector2(10, 20), e.getPosicion());
        assertFalse(e instanceof Jefe);
    }

    @ParameterizedTest
    @ValueSource(strings = {"profesor_programacion", "ingeniero_experto", "director_universidad"})
    void creaLosTresJefes_AnexoD1(String id) {
        Jefe j = CatalogoEnemigos.crearJefe(id, new Vector2(), true, new BusDoble());
        assertFalse(j.estaHabilitado());
        assertEquals(1, j.getFase());
    }

    @Test
    void usaLosValoresDelAnexoD1() {
        Enemigo e = CatalogoEnemigos.crearEnemigo("guardia_campus", new Vector2(), new BusDoble());
        assertEquals(100, e.getSaludMaxima());
        assertEquals("Guardia del campus", e.getNombre());
        e.recibirAtaque(15); // 15 - defensa 10
        assertEquals(95, e.getSaludActual());
        assertEquals(380, CatalogoEnemigos.crearJefe("director_universidad", new Vector2(), false, new BusDoble())
                .getSaludMaxima());
    }

    @Test
    void rechazaIdsDesconocidos() {
        assertFalse(CatalogoEnemigos.existe("dragon"));
        assertThrows(IllegalArgumentException.class,
                () -> CatalogoEnemigos.crearEnemigo("profesor_programacion", new Vector2(), new BusDoble()));
        assertThrows(IllegalArgumentException.class,
                () -> CatalogoEnemigos.crearJefe("estudiante_rival", new Vector2(), false, new BusDoble()));
    }
}
