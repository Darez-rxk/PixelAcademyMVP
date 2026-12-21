package pixelacademy.mundo;

import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.personajes.Personaje;

/**
 * Coordina los escenarios de una facultad: en qué escenario está el jugador, si puede
 * moverse a una posición (rfmn1, rfmn2, rfeic19, rfeic20), el paso por los puntos de
 * conexión (rfef13 a rfef15) y el registro de cambios de los elementos (EstadoElemento).
 */
public class ControladorEscenarios {
    private Escenarios escenarioActual;
    private Vector2 posicionSiguiente;
    private final EstadoElemento estadoElemento = new EstadoElemento();
    private final List<PuntosConexion> puntosConexion = new ArrayList<>();
    private final List<Escenarios> escenarios = new ArrayList<>();
    private final BusEventos busEventos;

    public ControladorEscenarios(BusEventos busEventos) {
        if (busEventos == null) {
            throw new IllegalArgumentException("ControladorEscenarios necesita el bus de eventos");
        }
        this.busEventos = busEventos;
    }

    /**
     * Diagrama: +validarDesplazamiento(posicion). true si la posición está dentro del mapa
     * del escenario actual y no hay nada sólido; entonces queda como posicionSiguiente.
     */
    public boolean validarDesplazamiento(Vector2 posicion) {
        if (escenarioActual == null || !escenarioActual.verificarDentroDeLimites(posicion)
                || escenarioActual.verificarObstaculoSolido(posicion)) {
            return false;
        }
        posicionSiguiente = new Vector2(posicion);
        return true;
    }

    /**
     * Movimiento completo del jugador de {@code desde} a {@code hasta}:
     * 1) empuja los objetos desplazables que estén en {@code hasta} (rfeic19);
     * 2) valida la posición (rfmn1, rfmn2);
     * 3) si es válida, los obstáculos peligrosos que pisa le causan daño (rfeic20).
     * Quien mueve al personaje (Juego) lo ubica en {@link #getPosicionSiguiente()}.
     */
    public boolean validarDesplazamiento(Personaje personaje, Vector2 desde, Vector2 hasta) {
        if (escenarioActual == null || desde == null || hasta == null) {
            return false;
        }
        Vector2 empuje = new Vector2(hasta).sub(desde);
        for (ObjetoDesplazable objeto : escenarioActual.desplazablesEn(hasta)) {
            objeto.desplazar(empuje);
        }
        if (!validarDesplazamiento(hasta)) {
            return false;
        }
        for (ELEMENTOPeligroso peligro : escenarioActual.peligrososEn(hasta)) {
            peligro.causarDanio(personaje);
        }
        return true;
    }

    /**
     * Diagrama: +usarPuntoConexion(punto). Si el punto es del escenario actual y su acceso
     * se cumple, TransicionZona traslada al personaje y el destino pasa a ser el escenario
     * actual. Devuelve true si cruzó.
     */
    public boolean usarPuntoConexion(PuntosConexion punto, Personaje personaje) {
        if (punto == null || punto.getOrigen() != escenarioActual || !punto.verificarAcceso()) {
            return false;
        }
        new TransicionZona(punto.getOrigen(), punto.getDestino(), busEventos)
                .trasladarPersonaje(personaje, punto.getPosicionLlegada());
        escenarioActual = punto.getDestino();
        posicionSiguiente = punto.getPosicionLlegada();
        return true;
    }

    /** rfef13: punto de conexión del escenario actual que el jugador tiene al alcance, o null. */
    public PuntosConexion buscarPuntoConexionCercano(Vector2 posicion) {
        for (PuntosConexion punto : puntosConexion) {
            if (punto.getOrigen() == escenarioActual && punto.verificarCercania(posicion)) {
                return punto;
            }
        }
        return null;
    }

    /** Diagrama: +registrarCambioEstado(elemento). Lo llaman los elementos al cambiar. */
    public void registrarCambioEstado(String idElemento, String estado) {
        estadoElemento.guardarEstado(idElemento, estado);
    }

    // ---------- Uso interno del paquete (Facultad, Universidad y ReinicioNivel) ----------

    void vincular(List<Escenarios> escenariosDeFacultad) {
        escenarios.clear();
        escenarios.addAll(escenariosDeFacultad);
        escenarios.forEach(e -> e.vincularControlador(this));
        escenarioActual = escenarios.isEmpty() ? null : escenarios.get(0);
    }

    void agregarPuntoConexion(PuntosConexion punto) {
        puntosConexion.add(punto);
    }

    /** Vuelve al escenario inicial (al ingresar, reaparecer o reiniciar el nivel). */
    void volverAlInicio() {
        escenarioActual = escenarios.isEmpty() ? null : escenarios.get(0);
        posicionSiguiente = null;
    }

    /** rfmn11: borra los cambios anotados. */
    void reiniciar() {
        estadoElemento.limpiar();
        volverAlInicio();
    }

    // ---------- Consultas para Juego y la pantalla ----------

    public Escenarios getEscenarioActual() {
        return escenarioActual;
    }

    public Vector2 getPosicionSiguiente() {
        return posicionSiguiente == null ? null : new Vector2(posicionSiguiente);
    }

    public EstadoElemento getEstadoElemento() {
        return estadoElemento;
    }

    /** Puntos de conexión del escenario actual (para dibujarlos). */
    public List<PuntosConexion> getPuntosConexion() {
        List<PuntosConexion> r = new ArrayList<>();
        for (PuntosConexion p : puntosConexion) {
            if (p.getOrigen() == escenarioActual) {
                r.add(p);
            }
        }
        return r;
    }
}
