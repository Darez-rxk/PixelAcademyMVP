package pixelacademy.misiones;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.ObservadorEventos;
import pixelacademy.mundo.Facultad;
import pixelacademy.nucleo.ReceptorRecompensa;

/**
 * Coordina misiones y logros. Escucha el BusEventos (Observer, punto 8) y entrega recompensas
 * a través de un receptor por tipo (punto 9).
 * DIP/OCP: depende solo de la interfaz ReceptorRecompensa; no conoce Personaje, Inventario,
 * Nivel ni SistemaCombate, así que agregar un receptor no obliga a cambiar esta clase.
 */
public class GestorMisiones implements ObservadorEventos {
    static final String MSG_YA_RECLAMADA = "La recompensa de esta misión ya fue reclamada";
    static final String MSG_INVENTARIO_LLENO = "Inventario lleno: libera espacio para reclamar tu recompensa";
    static final String MSG_BLOQUEADA = "Misión bloqueada: complete las misiones previas requeridas";
    static final String MSG_SIN_ACTIVAS = "Sin misiones activas en este momento";

    private final List<Mision> misiones = new ArrayList<>();                     // composición 1..*
    private final List<Logro> logros = new ArrayList<>();                        // composición 0..*
    private final Map<TipoRecompensa, ReceptorRecompensa> receptores = new EnumMap<>(TipoRecompensa.class);
    private final List<String> notificaciones = new ArrayList<>();
    private final List<String> registroInterno = new ArrayList<>();

    /** rfmp1. Lanza IllegalStateException con el mensaje del ERS si el catálogo no es válido. */
    public void cargarCatalogo(String ruta) {
        LectorCatalogo.Catalogo catalogo = new LectorCatalogo().leer(ruta);
        misiones.clear();
        misiones.addAll(catalogo.misiones());
        logros.clear();
        logros.addAll(catalogo.logros());
        registrar("Catálogo de misiones cargado correctamente");
    }

    /** Contrato v4: registrar otra vez el mismo tipo reemplaza al receptor anterior. */
    public void registrarReceptor(TipoRecompensa tipo, ReceptorRecompensa receptor) {
        receptores.put(Objects.requireNonNull(tipo, "tipo"), Objects.requireNonNull(receptor, "receptor"));
    }

    /** rfmp2. */
    public boolean activarMision(String idMision) {
        Mision mision = buscar(idMision);
        if (mision == null) {
            return false;
        }
        if (mision.activar()) {
            notificar("Nueva misión activa: " + mision.titulo());
            return true;
        }
        if (!mision.estaActiva()) {
            notificar(MSG_BLOQUEADA);
        }
        return false;
    }

    /** rfmp3 y rfmp7: el bus llama a este método con cada evento del juego. */
    @Override
    public void recibirEvento(EventoJuego evento) {
        if (evento == null) {
            registrar("Error: evento de juego no válido");
            return;
        }
        List<Mision> completadas = new ArrayList<>();
        for (Mision mision : misiones) {
            boolean estabaCompleta = mision.verificarCompletitud();
            mision.registrarEvento(evento);
            if (!estabaCompleta && mision.verificarCompletitud()) {
                notificar("¡Misión completada: " + mision.titulo() + "!");
                completadas.add(mision);
            }
        }
        if (!completadas.isEmpty()) {
            desbloquearMisiones();
            completadas.forEach(this::reclamarRecompensas);   // rfmp8: entrega automática
        }
        for (Logro logro : logros) {
            if (logro.evaluar(evento)) {
                notificar("¡Logro desbloqueado: " + logro.nombre() + "!");   // RN-21: una sola vez
            }
        }
        entregarRecompensasDeLogros();
    }

    /**
     * rfmp8 y RN-14/RN-18. Entrega las recompensas pendientes (las de OBJETO primero). Si un
     * receptor no puede recibir, la misión se queda COMPLETADA y se puede volver a intentar sin
     * duplicar lo ya entregado.
     */
    public boolean reclamarRecompensas(Mision mision) {
        if (mision == null || !misiones.contains(mision)) {
            return false;
        }
        if (mision.fueReclamada()) {
            registrar(MSG_YA_RECLAMADA);
            return false;
        }
        if (!mision.estaPendienteDeReclamo()) {
            return false;
        }
        for (Recompensa recompensa : mision.recompensasPendientes()) {
            if (!entregar(recompensa)) {
                return false;
            }
        }
        mision.marcarReclamada();
        return true;
    }

    /**
     * rfmp10 (contrato v4). Juego lo llama tras cada victoria y al completar misiones;
     * así la lista de misiones no sale del módulo.
     */
    public void calcularProgreso(Progreso progreso, List<Facultad> niveles) {
        Objects.requireNonNull(progreso, "progreso").calcular(niveles, Collections.unmodifiableList(misiones));
    }

    // --- Lecturas para pantallas (HUD rfmp4 y notificaciones). Pendientes de aprobación de M0. ---

    /** Líneas de texto para la ventana flotante: título de cada misión activa y sus contadores. */
    public List<String> describirMisionesActivas() {
        List<String> lineas = new ArrayList<>();
        for (Mision mision : misiones) {
            if (mision.estaActiva()) {
                lineas.addAll(mision.lineasHud());
            }
        }
        if (lineas.isEmpty()) {
            lineas.add(MSG_SIN_ACTIVAS);
        }
        return lineas;
    }

    /** Devuelve y vacía los avisos emergentes pendientes de mostrar (rfmp2, rfmp3, rfmp7, rfmp8, rfmp11, rfmp12). */
    public List<String> tomarNotificaciones() {
        List<String> pendientes = List.copyOf(notificaciones);
        notificaciones.clear();
        return pendientes;
    }

    // --- Uso interno del paquete (Progreso, GestorGuardado y pruebas) ---

    List<Mision> misiones() {
        return Collections.unmodifiableList(misiones);
    }

    List<Logro> logros() {
        return Collections.unmodifiableList(logros);
    }

    Mision buscar(String idMision) {
        for (Mision mision : misiones) {
            if (mision.id().equals(idMision)) {
                return mision;
            }
        }
        return null;
    }

    Logro buscarLogro(String idLogro) {
        for (Logro logro : logros) {
            if (logro.id().equals(idLogro)) {
                return logro;
            }
        }
        return null;
    }

    void reiniciarProgreso() {
        misiones.forEach(Mision::reiniciar);
        logros.forEach(Logro::reiniciar);
    }

    void notificar(String mensaje) {
        notificaciones.add(mensaje);
    }

    List<String> registroInterno() {
        return Collections.unmodifiableList(registroInterno);
    }

    // --- Privados ---

    private void desbloquearMisiones() {
        misiones.forEach(Mision::desbloquearSiCorresponde);
    }

    private void entregarRecompensasDeLogros() {
        for (Logro logro : logros) {
            Recompensa pendiente = logro.recompensaPendiente();
            if (pendiente != null) {
                entregar(pendiente);
            }
        }
    }

    private boolean entregar(Recompensa recompensa) {
        ReceptorRecompensa receptor = receptores.get(recompensa.getTipo());
        if (receptor == null) {
            registrar("Error: no hay receptor registrado para " + recompensa.getTipo());
            return false;
        }
        if (recompensa.entregarA(receptor)) {
            notificar("Recompensa recibida: " + recompensa.describir());
            return true;
        }
        if (recompensa.esDeTipo(TipoRecompensa.OBJETO)) {
            notificar(MSG_INVENTARIO_LLENO);
        } else {
            registrar("Error: el receptor rechazó la recompensa " + recompensa.getId());
        }
        return false;
    }

    private void registrar(String mensaje) {
        registroInterno.add(mensaje);
    }
}
