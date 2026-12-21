package pixelacademy.mundo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.Jefe;
import pixelacademy.misiones.Recompensa;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.ReceptorRecompensa;

/**
 * Facultad = nivel del juego (Anexo B.1): un edificio del campus con sus escenarios, su
 * punto de inicio y su jefe final. Sus reglas de nivel las aplica ControladorNivel
 * (compartido por toda la universidad) y sus escenarios los coordina su ControladorEscenarios.
 * Recibe la recompensa DESBLOQUEO_ZONA de Misiones (ReceptorRecompensa).
 */
public class Facultad implements ReceptorRecompensa {
    private final int numero;
    private final String nombre;
    private final List<Escenarios> escenarios = new ArrayList<>();
    private final Vector2 puntoInicio;
    private final Jefe jefeFinal;
    private final boolean desbloqueadaAlInicio;
    private final ControladorNivel controladorNivel;
    private final ControladorEscenarios controladorEscenarios;

    /**
     * @param escenarios  el primero es donde está el punto de inicio
     * @param puntoInicio puede ser null: al reubicar se avisa "Punto de inicio no definido"
     */
    public Facultad(int numero, String nombre, Vector2 puntoInicio, List<Escenarios> escenarios, Jefe jefeFinal,
                    boolean desbloqueadaAlInicio, ControladorNivel controladorNivel, BusEventos busEventos) {
        if (escenarios == null || escenarios.isEmpty()) {
            throw new IllegalArgumentException("Una facultad tiene al menos un escenario");
        }
        if (controladorNivel == null) {
            throw new IllegalArgumentException("La facultad necesita el ControladorNivel");
        }
        this.numero = numero;
        this.nombre = nombre;
        this.puntoInicio = puntoInicio == null ? null : new Vector2(puntoInicio);
        this.escenarios.addAll(escenarios);
        this.jefeFinal = jefeFinal;
        this.desbloqueadaAlInicio = desbloqueadaAlInicio;
        this.controladorNivel = controladorNivel;
        this.controladorEscenarios = new ControladorEscenarios(busEventos);
    }

    /** Diagrama: +crear(). Une los escenarios con su controlador y registra el nivel. */
    public void crear() {
        controladorEscenarios.vincular(escenarios);
        controladorNivel.registrarNivel(this, desbloqueadaAlInicio);
    }

    /** Diagrama: +eliminar(). Saca el nivel del ControladorNivel. */
    public void eliminar() {
        controladorNivel.quitarNivel(this);
    }

    /** Diagrama: +obtenerPuntoInicio(). */
    public Vector2 obtenerPuntoInicio() {
        return puntoInicio == null ? null : new Vector2(puntoInicio);
    }

    /** rfmn5, RN-31: hay victoria cuando el jefe final está derrotado. */
    public boolean evaluarVictoria() {
        return jefeFinal != null && !jefeFinal.verificarVida();
    }

    /** rfmn3: delega en el AccesoNivel que guarda ControladorNivel. */
    public boolean verificarIngreso() {
        return controladorNivel.verificarIngreso(this);
    }

    /** rfmn9: delega en el Registro. */
    public boolean verificarCompletado() {
        return controladorNivel.getRegistro().verificarCompletado(this);
    }

    /**
     * DESBLOQUEO_ZONA (rfef15): desbloquea el escenario cuyo id trae la recompensa.
     * Devuelve false si no es de ese tipo o el escenario no es de esta facultad.
     */
    @Override
    public boolean recibirRecompensa(Recompensa recompensa) {
        if (recompensa == null || recompensa.getTipo() != TipoRecompensa.DESBLOQUEO_ZONA) {
            return false;
        }
        for (Escenarios escenario : escenarios) {
            if (escenario.tieneId(recompensa.getIdReferencia())) {
                escenario.desbloquear();
                return true;
            }
        }
        return false;
    }

    // ---------- Consultas ----------

    public int getNumero() {
        return numero;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Escenarios> getEscenarios() {
        return Collections.unmodifiableList(escenarios);
    }

    public Escenarios getEscenarioInicial() {
        return escenarios.get(0);
    }

    /** Escenario donde está el jugador (lo lleva ControladorEscenarios). */
    public Escenarios getEscenarioActual() {
        return controladorEscenarios.getEscenarioActual();
    }

    public ControladorNivel getControladorNivel() {
        return controladorNivel;
    }

    public ControladorEscenarios getControladorEscenarios() {
        return controladorEscenarios;
    }

    Jefe getJefeFinal() {
        return jefeFinal;
    }
}
