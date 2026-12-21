package pixelacademy.nucleo;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import pixelacademy.combate.SistemaCombate;
import pixelacademy.misiones.GestorMisiones;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.mundo.ControladorNivel;
import pixelacademy.mundo.Escenarios;
import pixelacademy.mundo.Facultad;
import pixelacademy.mundo.Mapa;
import pixelacademy.nucleo.ReceptorRecompensa;
import pixelacademy.personajes.Apariencia;
import pixelacademy.personajes.Direccion;
import pixelacademy.personajes.Personaje;

/**
 * Dobles (clases falsas) de los otros módulos para probar Juego sin esperar
 * a que ellos terminen (regla 8 del contrato). Solo anotan lo que les piden.
 */
final class DoblesModulos {
    private DoblesModulos() {
    }

    /** Doble de Facultad (= nivel): la victoria se fija a mano y cuenta lo que le pide ControladorNivel. */
    static class NivelDoble extends Facultad {
        boolean victoria;
        int vecesReubicado;
        int vecesReiniciado;
        int vecesCompletado;

        NivelDoble(boolean desbloqueado, ControladorNivelDoble controlador) {
            super(1, "doble", new com.badlogic.gdx.math.Vector2(),
                    List.of(new Escenarios("doble", "Doble", new Mapa(100, 100), true, null)),
                    null, desbloqueado, controlador, new BusEventos());
            crear();
        }

        void desbloquear() { getControladorNivel().desbloquear(this); }
        @Override public boolean evaluarVictoria() { return victoria; }
    }

    /** Doble de ControladorNivel (compartido por los 3 niveles, como en Universidad): cuenta en el nivel en curso. */
    static class ControladorNivelDoble extends ControladorNivel {
        ControladorNivelDoble() {
            super(new BusEventos());
        }

        private NivelDoble enCurso() { return (NivelDoble) getNivelEnCurso(); }
        @Override public void reubicarJugador(Personaje personaje) { enCurso().vecesReubicado++; }
        @Override public void reiniciarNivel() { enCurso().vecesReiniciado++; }
        @Override public void completarNivel() {
            super.completarNivel();
            if (verificarVictoria()) enCurso().vecesCompletado++;
        }
    }

    static class PersonajeDoble extends Personaje {
        final List<Direccion> movimientos = new ArrayList<>();
        final List<Integer> habilidades = new ArrayList<>();
        int saltos;
        float tiempoRecargas;

        PersonajeDoble(String nombre, Apariencia apariencia) {
            super(nombre, apariencia, new BusEventos(), new pixelacademy.inventario.CatalogoObjetos());
        }

        @Override public com.badlogic.gdx.math.Vector2 calcularSiguientePosicion(Direccion direccion, float delta) {
            movimientos.add(direccion);
            return new com.badlogic.gdx.math.Vector2(10, 10);
        }
        @Override public void saltar() { saltos++; }
        @Override public boolean usarHabilidad(int ranura) { habilidades.add(ranura); return true; }
        @Override public void actualizarRecarga(float delta) { tiempoRecargas += delta; }
    }

    static class GestorMisionesDoble extends GestorMisiones {
        final Map<TipoRecompensa, ReceptorRecompensa> receptores = new EnumMap<>(TipoRecompensa.class);
        final List<EventoJuego> eventos = new ArrayList<>();

        @Override public void registrarReceptor(TipoRecompensa tipo, ReceptorRecompensa receptor) { receptores.put(tipo, receptor); }
        @Override public void recibirEvento(EventoJuego evento) { eventos.add(evento); }
    }

    static class SistemaCombateDoble extends SistemaCombate {
        final List<EventoJuego> eventos = new ArrayList<>();

        SistemaCombateDoble() {
            super(List.of());
        }

        @Override public void recibirEvento(EventoJuego evento) { eventos.add(evento); }
    }
}
