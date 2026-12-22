package pixelacademy.misiones;

import pixelacademy.mundo.ControladorNivel;
import pixelacademy.mundo.Escenarios;
import pixelacademy.mundo.Facultad;
import pixelacademy.mundo.Mapa;
import pixelacademy.nucleo.BusEventos;

/** Doble de Facultad (= nivel, Mundo): solo responde si puede iniciarse y si su jefe ya fue derrotado. */
class NivelFalso extends Facultad {
    private final boolean desbloqueado;
    private final boolean victoria;

    NivelFalso(boolean desbloqueado, boolean victoria) {
        super(1, "doble", new com.badlogic.gdx.math.Vector2(),
                java.util.List.of(new Escenarios("doble", "Doble", new Mapa(100, 100), true, null)),
                null, desbloqueado, new ControladorNivel(new BusEventos()), new BusEventos());
        this.desbloqueado = desbloqueado;
        this.victoria = victoria;
    }

    @Override
    public boolean verificarIngreso() {
        return desbloqueado;
    }

    @Override
    public boolean evaluarVictoria() {
        return victoria;
    }
}