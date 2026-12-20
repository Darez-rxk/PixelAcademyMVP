package pixelacademy.nucleo;

import com.badlogic.gdx.Input.Keys;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapaControlesTest {

    @Test
    void wasdYFlechasMuevenAlPersonaje() {
        assertEquals(AccionJugador.MOVER_ARRIBA, MapaControles.accionPara(Keys.W).orElseThrow());
        assertEquals(AccionJugador.MOVER_ARRIBA, MapaControles.accionPara(Keys.UP).orElseThrow());
        assertEquals(AccionJugador.MOVER_IZQUIERDA, MapaControles.accionPara(Keys.A).orElseThrow());
        assertEquals(AccionJugador.MOVER_ABAJO, MapaControles.accionPara(Keys.DOWN).orElseThrow());
        assertEquals(AccionJugador.MOVER_DERECHA, MapaControles.accionPara(Keys.D).orElseThrow());
    }

    @Test
    void controlesDelErs314() {
        assertEquals(AccionJugador.SALTAR, MapaControles.accionPara(Keys.SPACE).orElseThrow());
        assertEquals(AccionJugador.INTERACTUAR, MapaControles.accionPara(Keys.E).orElseThrow());
        assertEquals(AccionJugador.USAR_OBJETO, MapaControles.accionPara(Keys.Q).orElseThrow());
        assertEquals(AccionJugador.DESCARTAR_OBJETO, MapaControles.accionPara(Keys.X).orElseThrow());
        assertEquals(AccionJugador.ATACAR, MapaControles.accionPara(Keys.K).orElseThrow());
        assertEquals(AccionJugador.HABILIDAD_2, MapaControles.accionPara(Keys.NUM_2).orElseThrow());
        assertEquals(AccionJugador.PLEGAR_MISIONES, MapaControles.accionPara(Keys.TAB).orElseThrow());
        assertEquals(AccionJugador.ABRIR_AYUDA, MapaControles.accionPara(Keys.F1).orElseThrow());
        assertEquals(AccionJugador.ABRIR_HISTORIAL, MapaControles.accionPara(Keys.J).orElseThrow());
        assertEquals(AccionJugador.PAUSAR, MapaControles.accionPara(Keys.ESCAPE).orElseThrow());
    }

    @Test
    void unaTeclaSinAccionNoHaceNada() {
        assertTrue(MapaControles.accionPara(Keys.Z).isEmpty());
    }

    @Test
    void todasLasAccionesTienenAlMenosUnaTecla() {
        for (AccionJugador accion : AccionJugador.values()) {
            assertTrue(MapaControles.tabla().containsValue(accion), "sin tecla: " + accion);
        }
    }
}
