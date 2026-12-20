package pixelacademy.misiones;

import pixelacademy.mundo.Nivel;

/** Doble de Nivel (Mundo): solo responde si puede iniciarse y si su jefe ya fue derrotado. */
class NivelFalso extends Nivel {
    private final boolean desbloqueado;
    private final boolean victoria;

    NivelFalso(boolean desbloqueado, boolean victoria) {
        super(1, "doble", pixelacademy.mundo.EstadoNivel.DESBLOQUEADO, new com.badlogic.gdx.math.Vector2(), java.util.List.of(new pixelacademy.mundo.Escenario("doble", "Doble", 100, 100, true, null, null)), null);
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
