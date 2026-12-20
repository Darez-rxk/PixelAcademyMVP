package pixelacademy.mundo;

import java.util.LinkedHashMap;
import java.util.Map;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.personajes.Personaje;

/**
 * Coordina los niveles (facultades) de la universidad: ingreso (AccesoNivel), victoria y
 * completado (Registro), reinicio (ReinicioNivel), posición del jugador
 * (GestorPosicionJugador) y mensajes (Notificador). Juego decide cuándo llamar a cada acción.
 */
public class ControladorNivel {
    public static final String SIN_NIVEL = "SIN_NIVEL";
    public static final String EN_CURSO = "EN_CURSO";
    public static final String VICTORIA = "VICTORIA";

    static final String NIVEL_BLOQUEADO = "Nivel bloqueado";
    static final String SIN_PUNTO_INICIO = "Punto de inicio no definido";

    private Facultad nivelEnCurso;
    private String estadoPartida = SIN_NIVEL;
    private final Map<Facultad, AccesoNivel> accesos = new LinkedHashMap<>();
    private final Registro registro = new Registro();
    private final Notificador notificador;
    private final GestorPosicionJugador gestorPosicion = new GestorPosicionJugador();
    private ReinicioNivel reinicio = new ReinicioNivel(null);

    public ControladorNivel(BusEventos busEventos) {
        this.notificador = new Notificador(busEventos);
    }

    /** Diagrama: +ingresarNivel(nivel). rfmn3, rfmn4, rfmn7. */
    public boolean ingresarNivel(Facultad nivel) {
        if (!verificarIngreso(nivel)) {
            notificador.mostrarMensaje(NIVEL_BLOQUEADO);
            return false;
        }
        nivelEnCurso = nivel;
        estadoPartida = EN_CURSO;
        reinicio = new ReinicioNivel(nivel);
        gestorPosicion.establecerPuntoInicio(nivel.obtenerPuntoInicio());
        nivel.getControladorEscenarios().volverAlInicio();
        notificador.mostrarMensaje("");
        return true;
    }

    /** AccesoNivel de esa facultad. */
    public boolean verificarIngreso(Facultad nivel) {
        AccesoNivel acceso = nivel == null ? null : accesos.get(nivel);
        return acceso != null && acceso.verificarIngreso();
    }

    /** NIVELBloqueado → NIVELDesbloqueado (al completar el nivel anterior). */
    public void desbloquear(Facultad nivel) {
        if (accesos.containsKey(nivel)) {
            accesos.put(nivel, new NIVELDesbloqueado(nivel));
        }
    }

    /** rfmn5, RN-31: victoria cuando el jefe final del nivel en curso está derrotado. */
    public boolean verificarVictoria() {
        return nivelEnCurso != null && nivelEnCurso.evaluarVictoria();
    }

    /** rfmn9: solo tras una victoria; lo anota en el Registro. */
    public void completarNivel() {
        if (verificarVictoria()) {
            registro.registrarCompletado(nivelEnCurso);
            estadoPartida = VICTORIA;
        }
    }

    /** rfmn11: delega en ReinicioNivel. */
    public void reiniciarNivel() {
        if (nivelEnCurso == null) {
            return;
        }
        reinicio.reiniciar();
        estadoPartida = EN_CURSO;
    }

    /**
     * rfmn4 y rfmn10: lleva al jugador al punto de inicio y reinicia a los enemigos comunes
     * (RN-33, RN-41). Tras una derrota usa reaparecer (restablece atributos); si no, ubicarEnInicio.
     */
    public void reubicarJugador(Personaje personaje) {
        if (nivelEnCurso == null || personaje == null) {
            return;
        }
        if (nivelEnCurso.obtenerPuntoInicio() == null) {
            notificador.mostrarMensaje(SIN_PUNTO_INICIO);
            return;
        }
        notificador.mostrarMensaje("");
        nivelEnCurso.getControladorEscenarios().volverAlInicio();
        if (!personaje.verificarVida()) {
            gestorPosicion.reaparecer(personaje);
        } else {
            gestorPosicion.ubicarEnInicio(personaje);
        }
        nivelEnCurso.getEscenarios().forEach(Escenarios::reiniciarEnemigos);
    }

    /** "BLOQUEADO", "DESBLOQUEADO" o "COMPLETADO" (para la lista de niveles, rfmn6). */
    public String consultarEstado(Facultad nivel) {
        if (registro.verificarCompletado(nivel)) {
            return "COMPLETADO";
        }
        return verificarIngreso(nivel) ? "DESBLOQUEADO" : "BLOQUEADO";
    }

    // ---------- Uso interno del paquete (Facultad) ----------

    void registrarNivel(Facultad nivel, boolean desbloqueado) {
        accesos.put(nivel, desbloqueado ? new NIVELDesbloqueado(nivel) : new NIVELBloqueado(nivel));
    }

    void quitarNivel(Facultad nivel) {
        accesos.remove(nivel);
        if (nivelEnCurso == nivel) {
            nivelEnCurso = null;
            estadoPartida = SIN_NIVEL;
        }
    }

    // ---------- Consultas ----------

    public Facultad getNivelEnCurso() {
        return nivelEnCurso;
    }

    public String getEstadoPartida() {
        return estadoPartida;
    }

    public AccesoNivel getAcceso(Facultad nivel) {
        return accesos.get(nivel);
    }

    public Registro getRegistro() {
        return registro;
    }

    public Notificador getNotificador() {
        return notificador;
    }

    public GestorPosicionJugador getGestorPosicion() {
        return gestorPosicion;
    }
}
