package pixelacademy.mundo;

import static org.junit.jupiter.api.Assertions.*;
import static pixelacademy.mundo.Dobles.v;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import pixelacademy.combate.Enemigo;
import pixelacademy.mundo.Dobles.BusEventosDoble;
import pixelacademy.mundo.Dobles.JefeDoble;

/** Mundo → Universidad → Facultad: lo que antes armaba FabricaNiveles. */
class MundoTest {

    private List<Facultad> crear(JefeDoble jefe) {
        Mundo mundo = new Mundo(new BusEventosDoble(), jefe == null ? Map.of() : Map.of(1, jefe), Map.of());
        mundo.crear();
        return mundo.obtenerFacultades();
    }

    @Test
    void creaLasTresFacultadesDelAnexoB1() {
        JefeDoble jefe = new JefeDoble();
        List<Facultad> facultades = crear(jefe);
        assertEquals(3, facultades.size());
        assertTrue(facultades.get(0).verificarIngreso());
        assertFalse(facultades.get(1).verificarIngreso());
        assertFalse(facultades.get(2).verificarIngreso());
        assertEquals("nivel1_patio", facultades.get(0).getEscenarioInicial().getId());
        assertEquals("nivel3_pasillo", facultades.get(2).getEscenarioInicial().getId());
        assertSame(facultades.get(0).getControladorNivel(), facultades.get(2).getControladorNivel());
        jefe.derrotado = true;
        assertTrue(facultades.get(0).evaluarVictoria());
    }

    @Test
    void ubicaEnemigosYJefeSegunElAnexoD1_punto3() {
        JefeDoble jefe = new JefeDoble();
        Facultad sistemas = crear(jefe).get(0);
        Escenarios patio = sistemas.getEscenarioInicial();
        assertEquals(2, patio.getEnemigos().size());
        Escenarios lab = sistemas.getEscenarios().stream()
                .filter(e -> e.getId().equals("nivel1_laboratorio_computacion")).findFirst().orElseThrow();
        assertEquals(List.of(jefe), lab.getEnemigos());
        for (Enemigo enemigo : patio.getEnemigos()) {
            assertTrue(enemigo.verificarVida());
        }
    }

    @Test
    void enLaFacultad1LaBarricadaCierraElLaboratorio() {
        Facultad sistemas = crear(null).get(0);
        ControladorEscenarios ce = sistemas.getControladorEscenarios();
        PuntosConexion haciaPasillo = ce.buscarPuntoConexionCercano(v(780, 240));
        assertTrue(ce.usarPuntoConexion(haciaPasillo, new Dobles.PersonajeDoble()));
        PuntosConexion haciaLab = ce.buscarPuntoConexionCercano(v(780, 240));
        assertInstanceOf(Restringido.class, haciaLab);
        assertEquals("nivel1_laboratorio_computacion", haciaLab.getDestino().getId());
        assertFalse(haciaLab.verificarAcceso());
    }

    @Test
    void eliminarVaciaElMundo() {
        Mundo mundo = new Mundo(new BusEventosDoble(), Map.of(), Map.of());
        mundo.crear();
        Facultad primera = mundo.obtenerFacultades().get(0);
        mundo.eliminar();
        assertTrue(mundo.obtenerFacultades().isEmpty());
        assertFalse(primera.verificarIngreso());
    }
}
