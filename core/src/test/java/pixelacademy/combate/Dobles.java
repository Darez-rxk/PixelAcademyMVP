package pixelacademy.combate;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.inventario.Inventario;
import pixelacademy.mundo.Barricada;
import pixelacademy.mundo.ElementoEscenario;
import pixelacademy.mundo.Escenario;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.personajes.Personaje;

/** Dobles (clases falsas) de los otros módulos, regla 8 del contrato. */
final class Dobles {
    private Dobles() { }

    /** Bus que solo guarda lo publicado. */
    static class BusDoble extends BusEventos {
        final List<EventoJuego> publicados = new ArrayList<>();
        @Override public void publicar(EventoJuego evento) { publicados.add(evento); }
    }

    /** Combatiente mínimo con atributos controlados, para probar la clase base. */
    static class CombatienteDoble extends Combatiente {
        int derrotas;
        CombatienteDoble(int salud, int ataque, int defensa, Vector2 posicion, float recarga) {
            super(salud, ataque, defensa, posicion, recarga);
        }
        @Override protected void derrotar() { derrotas++; }
        void mover(Vector2 dir, float dist) { desplazar(dir, dist); }
        void ampliar(int c) { ampliarSaludMaxima(c); }
        void restablecerEn(Vector2 p) { restablecer(p); }
        float porcentaje() { return porcentajeSalud(); }
        pixelacademy.personajes.AtributoVital salud() { return obtenerSalud(); }
    }

    /**
     * Personaje falso: ataque 10 sin arma (RN-01), defensa 5 y recarga 0,40 s (super de v4),
     * registra el daño recibido y deja decidir si puede actuar.
     */
    static class PersonajeDoble extends Personaje {
        boolean puedeActuar = true;
        int ataque = 10;
        final List<Integer> daniosRecibidos = new ArrayList<>();
        /** Constructor v4: Personaje(nombre, apariencia, bus, catalogo). */
        PersonajeDoble() { super("tester", null, new BusDoble(), new pixelacademy.inventario.CatalogoObjetos()); }
        @Override public boolean puedeActuar() { return puedeActuar; }
        @Override protected int calcularAtaque() { return ataque; }
        /** Alcance del arma simulada; 48 px es el ataque sin arma (Anexo G.2). */
        float alcance = 48f;
        @Override public boolean estaEnAlcanceDeAtaque(float distancia) { return distancia <= alcance; }
        /** Recarga del arma simulada; 0,40 s es el ataque sin arma (RN-25). */
        float recarga = 0.40f;
        @Override public float calcularRecargaDeAtaque() { return recarga; }
        @Override public int recibirDanio(int danio) { daniosRecibidos.add(danio); return danio; }
        void moverA(Vector2 destino) { desplazar(new Vector2(destino).sub(getPosicion()), getPosicion().dst(destino)); }
    }

    /** Escenario falso: guarda enemigos y un elemento cercano. */
    static class EscenarioDoble extends Escenario {
        final List<Enemigo> enemigos = new ArrayList<>();
        /** Constructor v4: Escenario(id, nombre, ancho, alto, desbloqueado, elementos, enemigos). */
        EscenarioDoble() { super("escenario_prueba", "Escenario de prueba", 2000f, 2000f, true, List.of(), List.of()); }
        ElementoEscenario elementoCercano;
        float ultimoAlcancePedido;
        @Override public List<Enemigo> buscarEnemigosEnRango(Vector2 posicion, float alcance) {
            ultimoAlcancePedido = alcance;
            List<Enemigo> enRango = new ArrayList<>();
            for (Enemigo e : enemigos) if (e.getPosicion().dst(posicion) <= alcance) enRango.add(e);
            return enRango;
        }
        @Override public ElementoEscenario buscarElementoCercano(Vector2 posicion) { return elementoCercano; }
        /** Muro vertical en x >= muroEnX (por defecto, ninguno). */
        float muroEnX = Float.MAX_VALUE;
        @Override public boolean verificarDentroDeLimites(Vector2 posicion) { return true; }
        @Override public boolean verificarObstaculoSolido(Vector2 posicion) { return posicion.x >= muroEnX; }
    }

    static class BarricadaDoble extends Barricada {
        int golpes;
        /** Constructor v4: Barricada(id, posicion, ancho, alto, bus). */
        BarricadaDoble() { super("barricada_prueba", new Vector2(), 32f, 32f, new BusDoble()); }
        @Override public void recibirGolpe() { golpes++; }
    }

    static class InventarioDoble extends Inventario {
        boolean acepta = true;
        final List<String> idsEntrega = new ArrayList<>();
        final List<List<String>> objetos = new ArrayList<>();
        /** Constructor v4: Inventario(catalogo, bus). */
        InventarioDoble() { super(new pixelacademy.inventario.CatalogoObjetos(), new BusDoble()); }
        @Override public boolean recibirEntrega(String idEntrega, List<String> idsObjetos) {
            idsEntrega.add(idEntrega);
            objetos.add(idsObjetos);
            return acepta;
        }
    }

    /** Azar fijo: nextFloat siempre devuelve el mismo valor. */
    static class AzarFijo extends Random {
        private final float valor;
        AzarFijo(float valor) { this.valor = valor; }
        @Override public float nextFloat() { return valor; }
    }

    /** Estudiante rival del Anexo D.1 (40 salud, ataque 8, defensa 2), alcance 40, recarga 1,5 s. */
    static Enemigo estudiante(BusEventos bus, Vector2 pos, Random azar) {
        return new Enemigo("estudiante_rival", "Estudiante rival", 40, 8, 2, 100f, pos,
                List.of("bebida_energetica"), 0.40f,
                new HabilidadEnemigo("Empujón apresurado", 1.0f, 40f, 1.5f), bus, azar);
    }

    /** Profesor de programación (180 salud, ataque 16, defensa 6). */
    static Jefe profesor(BusEventos bus, boolean requiereHabilitacion) {
        return new Jefe("profesor_programacion", "Profesor de programación", 180, 16, 6, 50f, new Vector2(),
                List.of("llave_mecanica", "manual_algoritmos"),
                new HabilidadEnemigo("Error de sintaxis", 1.0f, 100f, 3.0f),
                new HabilidadEnemigo("Bucle infinito", 1.5f, 100f, 4.0f),
                requiereHabilitacion, bus);
    }
}
