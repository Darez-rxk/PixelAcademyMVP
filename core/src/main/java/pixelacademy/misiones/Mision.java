package pixelacademy.misiones;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import pixelacademy.nucleo.EventoJuego;

/**
 * Misión con ciclo de vida BLOQUEADA → DISPONIBLE → ACTIVA → COMPLETADA → RECLAMADA (Anexo E.2).
 * La propia misión controla sus transiciones (encapsulamiento): nadie de fuera cambia su estado
 * directamente, solo le pide acciones (activar, registrarEvento, marcarReclamada).
 */
public class Mision {
    private final String id;
    private final String titulo;
    private final String descripcion;
    private final boolean obligatoria;
    /** Privado: nivel (1..N) al que pertenece la misión, para el cálculo de RN-19. */
    private final int nivel;
    private EstadoMision estado;
    private LocalDateTime fechaCumplimiento;
    private final List<Objetivo> objetivos = new ArrayList<>();        // composición 1..*
    private final List<Mision> prerrequisitos = new ArrayList<>();     // asociación 0..*
    private final List<Recompensa> recompensas = new ArrayList<>();    // asociación 0..*

    Mision(String id, String titulo, String descripcion, boolean obligatoria, int nivel) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.obligatoria = obligatoria;
        this.nivel = nivel;
        this.estado = EstadoMision.DISPONIBLE;
    }

    /** RN-17: se activa si está Disponible o si todos sus prerrequisitos ya están Completados o Reclamados. */
    public boolean verificarActivacion() {
        return estado == EstadoMision.DISPONIBLE
                || (estado == EstadoMision.BLOQUEADA && prerrequisitosCumplidos());
    }

    public boolean activar() {
        if (!verificarActivacion()) {
            return false;
        }
        estado = EstadoMision.ACTIVA;
        return true;
    }

    /** Solo las misiones activas avanzan; al cumplirse todos los objetivos pasa a COMPLETADA. */
    public void registrarEvento(EventoJuego evento) {
        if (estado != EstadoMision.ACTIVA) {
            return;
        }
        for (Objetivo objetivo : objetivos) {
            objetivo.registrarAvance(evento);
        }
        if (objetivos.stream().allMatch(Objetivo::verificarCumplimiento)) {
            estado = EstadoMision.COMPLETADA;
            fechaCumplimiento = LocalDateTime.now();
        }
    }

    /** Completada o Reclamada: cuenta para prerrequisitos y para el progreso. */
    public boolean verificarCompletitud() {
        return estado == EstadoMision.COMPLETADA || estado == EstadoMision.RECLAMADA;
    }

    /** Transición irreversible COMPLETADA → RECLAMADA. */
    public void marcarReclamada() {
        if (estado == EstadoMision.COMPLETADA) {
            estado = EstadoMision.RECLAMADA;
        }
    }

    // --- Construcción desde el catálogo (uso interno del paquete) ---

    void agregarObjetivo(Objetivo objetivo) {
        objetivos.add(objetivo);
    }

    void agregarPrerrequisito(Mision mision) {
        prerrequisitos.add(mision);
    }

    void agregarRecompensa(Recompensa recompensa) {
        recompensas.add(recompensa);
    }

    /** E.2 Inicialización: sin prerrequisitos DISPONIBLE, con prerrequisitos BLOQUEADA. */
    void reiniciar() {
        estado = prerrequisitos.isEmpty() ? EstadoMision.DISPONIBLE : EstadoMision.BLOQUEADA;
        fechaCumplimiento = null;
        objetivos.forEach(o -> o.restaurarProgreso(0));
        recompensas.forEach(r -> r.restaurarEntrega(false));
    }

    // --- Consultas internas del paquete ---

    /** E.2 Desbloqueo: BLOQUEADA → DISPONIBLE cuando todos los prerrequisitos están completos. */
    boolean desbloquearSiCorresponde() {
        if (estado == EstadoMision.BLOQUEADA && prerrequisitosCumplidos()) {
            estado = EstadoMision.DISPONIBLE;
            return true;
        }
        return false;
    }

    boolean estaActiva() {
        return estado == EstadoMision.ACTIVA;
    }

    boolean estaPendienteDeReclamo() {
        return estado == EstadoMision.COMPLETADA;
    }

    boolean fueReclamada() {
        return estado == EstadoMision.RECLAMADA;
    }

    boolean esObligatoriaDelNivel(int numeroNivel) {
        return obligatoria && nivel == numeroNivel;
    }

    /** Recompensas aún no entregadas; las de OBJETO primero (E.2: se consulta antes al Inventario). */
    List<Recompensa> recompensasPendientes() {
        return recompensas.stream()
                .filter(r -> !r.estaEntregada())
                .sorted(Comparator.comparing((Recompensa r) -> !r.esDeTipo(TipoRecompensa.OBJETO)))
                .toList();
    }

    List<String> lineasHud() {
        List<String> lineas = new ArrayList<>();
        lineas.add(titulo);
        for (Objetivo objetivo : objetivos) {
            lineas.add("  " + objetivo.describirAvance());
        }
        return lineas;
    }

    String id() {
        return id;
    }

    String titulo() {
        return titulo;
    }

    String descripcion() {
        return descripcion;
    }

    EstadoMision estado() {
        return estado;
    }

    LocalDateTime fechaCumplimiento() {
        return fechaCumplimiento;
    }

    List<Integer> progresosObjetivos() {
        return objetivos.stream().map(Objetivo::progresoActual).toList();
    }

    List<Boolean> entregasRecompensas() {
        return recompensas.stream().map(Recompensa::estaEntregada).toList();
    }

    void restaurar(EstadoMision estadoGuardado, LocalDateTime fecha, List<Integer> progresos, List<Boolean> entregas) {
        estado = estadoGuardado;
        fechaCumplimiento = fecha;
        for (int i = 0; i < objetivos.size() && i < progresos.size(); i++) {
            objetivos.get(i).restaurarProgreso(progresos.get(i));
        }
        for (int i = 0; i < recompensas.size() && i < entregas.size(); i++) {
            recompensas.get(i).restaurarEntrega(entregas.get(i));
        }
    }

    private boolean prerrequisitosCumplidos() {
        return prerrequisitos.stream().allMatch(Mision::verificarCompletitud);
    }
}
