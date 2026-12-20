package pixelacademy.mundo;

import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.Enemigo;
import pixelacademy.combate.HabilidadEnemigo;
import pixelacademy.combate.Jefe;
import pixelacademy.inventario.CatalogoObjetos;
import pixelacademy.inventario.UtilizableEnEscenario;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.personajes.Apariencia;
import pixelacademy.personajes.Personaje;

/** Dobles de los otros módulos: permiten probar Mundo sin sus implementaciones. */
final class Dobles {
    private Dobles() {
    }

    static final class BusEventosDoble extends BusEventos {
        final List<EventoJuego> publicados = new ArrayList<>();

        @Override
        public void publicar(EventoJuego evento) {
            publicados.add(evento);
        }
    }

    static final class PersonajeDoble extends Personaje {
        final List<Vector2> reapariciones = new ArrayList<>();
        final List<Vector2> ubicaciones = new ArrayList<>();
        final List<Float> danioPorcentual = new ArrayList<>();
        final List<String> entregas = new ArrayList<>();
        boolean aceptaEntregas = true;
        boolean derrotado;

        @Override
        public boolean verificarVida() {
            return !derrotado;
        }

        PersonajeDoble() {
            super("prueba", new Apariencia("negro", "cafe", "media", "casual"),
                    new BusEventosDoble(), new CatalogoObjetos());
        }

        @Override
        public boolean recibirEntrega(String idEntrega, List<String> idsObjetos) {
            if (!aceptaEntregas) {
                return false;
            }
            entregas.add(idEntrega + "=" + idsObjetos);
            return true;
        }

        @Override
        public void ubicarEn(Vector2 posicion) {
            ubicaciones.add(new Vector2(posicion));
        }

        @Override
        public void reaparecer(Vector2 puntoInicio) {
            reapariciones.add(new Vector2(puntoInicio));
        }

        @Override
        public void recibirDanioPorcentual(float porcentaje) {
            danioPorcentual.add(porcentaje);
        }
    }

    static final class ObjetoDoble implements UtilizableEnEscenario {
        private final String idCompatible;

        ObjetoDoble(String idCompatible) {
            this.idCompatible = idCompatible;
        }

        @Override
        public boolean verificarCompatibilidad(String idElemento) {
            return idCompatible.equals(idElemento);
        }

        @Override
        public boolean verificarConsumo() {
            return false;
        }
    }

    private static HabilidadEnemigo habilidad() {
        return new HabilidadEnemigo("golpe", 1f, 40f, 1f);
    }

    static final class EnemigoDoble extends Enemigo {
        private final Vector2 lugar;
        boolean derrotado;
        int reinicios;

        EnemigoDoble() {
            this(v(0, 0));
        }

        EnemigoDoble(Vector2 lugar) {
            super("estudiante_rival", "Doble", 40, 8, 2, 70f, lugar, List.of(), 0f, habilidad(),
                    new BusEventosDoble());
            this.lugar = new Vector2(lugar);
        }

        @Override
        public boolean estaEnRango(Vector2 posicion, float alcance) {
            return lugar.dst(posicion) <= alcance;
        }

        @Override
        public boolean verificarVida() {
            return !derrotado;
        }

        @Override
        public void reiniciar() {
            reinicios++;
            derrotado = false;
        }
    }

    static final class JefeDoble extends Jefe {
        boolean derrotado;
        int reinicios;
        int reiniciosCompletos;

        JefeDoble() {
            super("profesor_programacion", "Doble", 180, 16, 6, 55f, v(0, 0), List.of(), habilidad(), null,
                    false, new BusEventosDoble());
        }

        @Override
        public void reiniciarCompleto() {
            reiniciosCompletos++;
            derrotado = false;
        }

        @Override
        public boolean verificarVida() {
            return !derrotado;
        }

        @Override
        public void reiniciar() {
            reinicios++;
            derrotado = false;
        }
    }

    static Vector2 v(float x, float y) {
        return new Vector2(x, y);
    }
}
