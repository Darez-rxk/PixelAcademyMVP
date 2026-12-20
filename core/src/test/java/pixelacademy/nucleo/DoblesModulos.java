package pixelacademy.nucleo;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import pixelacademy.combate.SistemaCombate;
import pixelacademy.misiones.GestorMisiones;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.mundo.Nivel;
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

    static class NivelDoble extends Nivel {
        boolean desbloqueado;
        boolean victoria;
        int vecesReubicado;
        int vecesReiniciado;
        int vecesCompletado;

        NivelDoble(boolean desbloqueado) {
            super(1, "doble", pixelacademy.mundo.EstadoNivel.DESBLOQUEADO, new com.badlogic.gdx.math.Vector2(), java.util.List.of(new pixelacademy.mundo.Escenario("doble", "Doble", 100, 100, true, null, null)), null);
            this.desbloqueado = desbloqueado;
        }

        @Override public boolean verificarIngreso() { return desbloqueado; }
        @Override public void desbloquear() { desbloqueado = true; }
        @Override public boolean evaluarVictoria() { return victoria; }
        @Override public void completar() { vecesCompletado++; }
        @Override public pixelacademy.mundo.EstadoNivel getEstado() {
            return vecesCompletado > 0 ? pixelacademy.mundo.EstadoNivel.COMPLETADO : pixelacademy.mundo.EstadoNivel.DESBLOQUEADO;
        }
        @Override public void reiniciar() { vecesReiniciado++; }
        @Override public void reubicar(Personaje personaje) { vecesReubicado++; }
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
