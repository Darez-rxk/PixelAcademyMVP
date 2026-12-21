package pixelacademy.nucleo;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.regex.Pattern;

import com.badlogic.gdx.math.Vector2;

import pixelacademy.combate.SistemaCombate;
import pixelacademy.inventario.CatalogoObjetos;
import pixelacademy.misiones.GestorGuardado;
import pixelacademy.misiones.GestorMisiones;
import pixelacademy.misiones.Progreso;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.mundo.ControladorEscenarios;
import pixelacademy.mundo.ControladorNivel;
import pixelacademy.mundo.ELEMENTOInteractivo;
import pixelacademy.mundo.Escenarios;
import pixelacademy.mundo.Facultad;
import pixelacademy.mundo.PuntosConexion;
import pixelacademy.mundo.ReceptorDeObjeto;
import pixelacademy.personajes.Apariencia;
import pixelacademy.personajes.Direccion;
import pixelacademy.personajes.Personaje;

/**
 * Coordinador de la partida (Módulo 0). Requisitos: rfcp1, rfcp3, rfmn3 a
 * rfmn11 y la comunicación entre módulos (rfa8, rfmp3, rfmp8).
 *
 * <p>Decisiones de diseño:</p>
 * <ul>
 *   <li>Juego orquesta y delega: no calcula daño, no valida colisiones ni
 *       cuenta misiones. Cada regla vive en su módulo (SRP).</li>
 *   <li>Recibe sus partes por constructor (inyección de dependencias, DIP):
 *       en producción las crea el ensamblado de la aplicación y en las
 *       pruebas se pasan dobles. Sigue siendo composición: Juego es dueño
 *       de su ciclo de vida y nadie más las usa.</li>
 *   <li>Se entera de la derrota y de la victoria por el BusEventos, no
 *       porque Personaje o Jefe lo llamen (Observador).</li>
 *   <li>Los mensajes del ERS ("Nivel bloqueado", "Victoria"...) quedan en
 *       {@link #consultarMensaje()} para que la pantalla los muestre; es el
 *       único get y existe porque una pantalla lo necesita (regla 5).</li>
 * </ul>
 */
public class Juego implements ObservadorEventos {
    static final String MSG_NOMBRE_INVALIDO = "Nombre de personaje no válido";
    static final String MSG_SELECCIONAR = "Debe seleccionar un personaje";
    static final String MSG_NIVEL_BLOQUEADO = "Nivel bloqueado";
    static final String MSG_SIN_NIVEL = "No hay un nivel en curso";
    static final String MSG_VICTORIA = "Victoria";
    static final String MSG_DERROTA = "Derrota";
    static final String MSG_FIN = "¡Felicidades! Completaste Pixel Academy";

    /** Anexo A.1: alfanumérico, 3 a 20 caracteres, sin espacios ni símbolos. */
    private static final Pattern NOMBRE_VALIDO = Pattern.compile("^[A-Za-z0-9]{3,20}$");

    private boolean enPausa;
    private boolean terminado;
    private final Map<String, Personaje> personajes = new LinkedHashMap<>();
    private final List<Facultad> niveles;   // Facultad = nivel (Módulo 2)
    private final BusEventos busEventos;
    private final SistemaCombate sistemaCombate;
    private final GestorMisiones gestorMisiones;
    private final Progreso progreso;
    private final GestorGuardado gestorGuardado;
    private final BiFunction<String, Apariencia, Personaje> fabricaPersonajes;

    private Personaje personajeActivo;
    private Facultad nivelActual;
    private String mensaje = "";
    private final Set<Direccion> movimientosPendientes = EnumSet.noneOf(Direccion.class);

    /** @param catalogo catálogo de objetos ya cargado; cada Personaje lo pasa a su Inventario. */
    public Juego(BusEventos busEventos, List<Facultad> niveles, SistemaCombate sistemaCombate,
                 GestorMisiones gestorMisiones, Progreso progreso, GestorGuardado gestorGuardado,
                 CatalogoObjetos catalogo) {
        this(busEventos, niveles, sistemaCombate, gestorMisiones, progreso, gestorGuardado,
                (nombre, apariencia) -> new Personaje(nombre, apariencia, busEventos, catalogo));
    }

    /** Solo para pruebas: permite que crearPersonaje devuelva un doble de Personaje. */
    Juego(BusEventos busEventos, List<Facultad> niveles, SistemaCombate sistemaCombate,
          GestorMisiones gestorMisiones, Progreso progreso, GestorGuardado gestorGuardado,
          BiFunction<String, Apariencia, Personaje> fabricaPersonajes) {
        this.fabricaPersonajes = Objects.requireNonNull(fabricaPersonajes);
        this.busEventos = Objects.requireNonNull(busEventos);
        this.niveles = new ArrayList<>(Objects.requireNonNull(niveles));
        this.sistemaCombate = Objects.requireNonNull(sistemaCombate);
        this.gestorMisiones = Objects.requireNonNull(gestorMisiones);
        this.progreso = Objects.requireNonNull(progreso);
        this.gestorGuardado = Objects.requireNonNull(gestorGuardado);
        conectarModulos();
    }

    /** Punto 8 y 9 del contrato: suscribe observadores y registra receptores fijos. */
    private void conectarModulos() {
        busEventos.suscribir(this);
        busEventos.suscribir(sistemaCombate);
        busEventos.suscribir(gestorMisiones);
        gestorMisiones.registrarReceptor(TipoRecompensa.HABILITAR_JEFE, sistemaCombate);
    }

    // ---------------------------------------------------------------- partida

    /**
     * Contrato v5 (diagrama final 1.0): empieza una partida. Deja el juego sin nivel en
     * curso, sin pausa y sin mensaje, listo para crear o seleccionar un personaje. Los
     * niveles no se tocan: el Nivel 1 ya nace desbloqueado (Anexo B.1) y los demás
     * conservan lo que el jugador ya completó.
     */
    public void iniciarJuego() {
        terminado = false;
        enPausa = false;
        nivelActual = null;
        movimientosPendientes.clear();
        mensaje = "";
    }

    /**
     * Contrato v5: cierra la partida cuando los 3 niveles están completados (rfmn9 y el
     * fin del juego del ERS). Marca el juego como terminado, recalcula el progreso global
     * y deja el mensaje final para la pantalla. Si falta algún nivel no hace nada, así
     * nadie puede terminar el juego antes de tiempo.
     */
    public void finalizarJuego() {
        if (terminado || !niveles.stream().allMatch(Facultad::verificarCompletado)) {
            return;
        }
        terminado = true;
        movimientosPendientes.clear();
        gestorMisiones.calcularProgreso(progreso, niveles);
        mensaje = MSG_FIN;
    }

    /** true después de {@link #finalizarJuego()}: la pantalla muestra el cierre y ya no hay acciones. */
    public boolean verificarTerminado() {
        return terminado;
    }

    // ---------------------------------------------------------------- personajes

    /** rfcp1 / CU-PER-001. Devuelve null y deja el mensaje si el nombre no es válido. */
    public Personaje crearPersonaje(String nombre, Apariencia apariencia) {
        if (!validarNombre(nombre)) {
            mensaje = MSG_NOMBRE_INVALIDO;
            return null;
        }
        Personaje nuevo = fabricaPersonajes.apply(nombre, apariencia);
        personajes.put(nombre, nuevo);
        mensaje = "";
        return nuevo;
    }

    /**
     * Anexo A.1. Un nombre repetido también se rechaza porque el nombre es el
     * alias del archivo de progreso (Anexo E.1.3): dos personajes con el mismo
     * nombre se pisarían el guardado. (Supuesto anotado en el reporte.)
     */
    private boolean validarNombre(String nombre) {
        return nombre != null && NOMBRE_VALIDO.matcher(nombre).matches() && !personajes.containsKey(nombre);
    }

    /** rfcp3 / CU-PER-003. */
    public Personaje seleccionarPersonaje(String nombre) {
        Personaje elegido = nombre == null ? null : personajes.get(nombre);
        if (elegido == null) {
            mensaje = MSG_SELECCIONAR;
            return null;
        }
        personajeActivo = elegido;
        personajeActivo.registrarReceptores(gestorMisiones);   // EXPERIENCIA, PODER y OBJETO (punto 9)
        mensaje = "";
        return elegido;
    }

    // ---------------------------------------------------------------- niveles

    /** rfmn3, rfmn4, rfmn7. Los niveles se numeran 1, 2 y 3 (Anexo B.1). */
    public boolean iniciarNivel(int numero) {
        if (personajeActivo == null) {
            mensaje = MSG_SELECCIONAR;
            return false;
        }
        if (numero < 1 || numero > niveles.size()) {
            mensaje = MSG_NIVEL_BLOQUEADO;
            return false;
        }
        Facultad elegido = niveles.get(numero - 1);
        if (!elegido.getControladorNivel().ingresarNivel(elegido)) {   // AccesoNivel (rfmn3)
            mensaje = MSG_NIVEL_BLOQUEADO;
            return false;
        }
        nivelActual = elegido;
        gestorMisiones.registrarReceptor(TipoRecompensa.DESBLOQUEO_ZONA, nivelActual);
        personajeActivo.registrarEstadoDeIngreso();            // RN-40
        controladorNivel().reubicarJugador(personajeActivo);
        enPausa = false;
        movimientosPendientes.clear();
        mensaje = "";
        return true;
    }

    /** rfmn11 / CU-MUN-011 y RN-33: el nivel se restablece y el jugador vuelve al inicio. */
    public void reiniciarNivel() {
        if (nivelActual == null) {
            mensaje = MSG_SIN_NIVEL;
            return;
        }
        controladorNivel().reiniciarNivel();                   // ReinicioNivel
        personajeActivo.restablecerEstadoDeIngreso();          // RN-40
        controladorNivel().reubicarJugador(personajeActivo);
        movimientosPendientes.clear();
        mensaje = "";
    }

    public void pausar() {
        enPausa = true;
    }

    public void reanudar() {
        enPausa = false;
    }

    // ---------------------------------------------------------------- bucle

    /**
     * Pedido del jugador ya traducido por {@link Jugador}. Los movimientos se
     * guardan y se aplican en {@link #actualizar(float)}, que es donde se conoce
     * el delta (tiempo del fotograma).
     */
    public void ejecutarAccion(AccionJugador accion) {
        if (accion == AccionJugador.PAUSAR) {
            enPausa = !enPausa;
            return;
        }
        if (terminado || enPausa || personajeActivo == null || nivelActual == null) {
            return;
        }
        if (accion.esMovimiento()) {
            movimientosPendientes.add(accion.direccion());
        } else if (accion.ranuraHabilidad() > 0) {
            personajeActivo.usarHabilidad(accion.ranuraHabilidad());
        } else {
            switch (accion) {
                case SALTAR -> personajeActivo.saltar();
                case ATACAR -> sistemaCombate.procesarAtaquePersonaje(personajeActivo, escenarioActual());
                case INTERACTUAR -> interactuar();
                case USAR_OBJETO -> personajeActivo.usarObjetoSeleccionado(receptorCercano());
                case DESCARTAR_OBJETO -> personajeActivo.descartarObjetoSeleccionado();
                default -> { }   // PLEGAR_MISIONES, ABRIR_AYUDA y ABRIR_HISTORIAL los atiende la pantalla
            }
        }
    }

    /** Rueda del mouse o clic sobre un espacio (ERS 3.1.4). */
    public void seleccionarObjeto(int indice) {
        if (personajeActivo != null && !enPausa) {
            personajeActivo.seleccionarObjeto(indice);
        }
    }

    /** rfef13: primero los puntos de conexión; si no hay, el elemento interactivo más cercano. */
    private void interactuar() {
        ControladorEscenarios controlador = nivelActual.getControladorEscenarios();
        Vector2 posicion = personajeActivo.getPosicion();
        PuntosConexion punto = controlador.buscarPuntoConexionCercano(posicion);
        if (punto != null && controlador.usarPuntoConexion(punto, personajeActivo)) {
            return;   // TransicionZona ya trasladó al personaje y publicó ZONA_INGRESADA
        }
        Object elemento = escenarioActual().obtenerElemento(posicion);
        if (elemento instanceof ELEMENTOInteractivo interactivo) {
            personajeActivo.interactuar(interactivo);
            mensaje = interactivo.getUltimoMensaje();   // "Casillero abierto", diálogo del NPC...
        }
    }

    /** Puerta o barricada cercana para herramientas y llaves; null = usar sobre el personaje. */
    private ReceptorDeObjeto receptorCercano() {
        Object elemento = escenarioActual().obtenerElemento(personajeActivo.getPosicion());
        return elemento instanceof ReceptorDeObjeto receptor ? receptor : null;
    }

    private Escenarios escenarioActual() {
        return nivelActual.getEscenarioActual();
    }

    private ControladorNivel controladorNivel() {
        return nivelActual.getControladorNivel();
    }

    /** Llamado por la pantalla una vez por fotograma. En pausa no avanza nada. */
    public void actualizar(float delta) {
        if (terminado || enPausa || personajeActivo == null || nivelActual == null) {
            return;
        }
        for (Direccion direccion : movimientosPendientes) {
            moverValidado(direccion, delta);
        }
        movimientosPendientes.clear();
        // SistemaCombate avanza las recargas del personaje (actualizarRecarga) y la IA de enemigos.
        sistemaCombate.actualizar(delta, personajeActivo, escenarioActual());
    }

    /** rfmn1, rfmn2, rfeic19 y rfeic20: Personaje propone, ControladorEscenarios valida, Personaje se ubica. */
    private void moverValidado(Direccion direccion, float delta) {
        ControladorEscenarios controlador = nivelActual.getControladorEscenarios();
        Vector2 actual = personajeActivo.getPosicion();
        Vector2 siguiente = personajeActivo.calcularSiguientePosicion(direccion, delta);
        if (controlador.validarDesplazamiento(personajeActivo, actual, siguiente)) {
            personajeActivo.ubicarEn(controlador.getPosicionSiguiente());
            controladorNivel().getGestorPosicion().actualizarPosicion(siguiente);
        }
    }

    // ---------------------------------------------------------------- eventos

    @Override
    public void recibirEvento(EventoJuego evento) {
        if (nivelActual == null) {
            return;
        }
        if (evento.verificarCoincidencia(TipoEvento.PERSONAJE_DERROTADO, null)) {
            procesarDerrota();
        } else if (evento.verificarCoincidencia(TipoEvento.JEFE_DERROTADO, null)) {
            procesarPosibleVictoria();
        }
    }

    /** rfmn8 y rfmn10 (RN-41): mostrar "Derrota" y reaparecer en el inicio del nivel. */
    private void procesarDerrota() {
        mensaje = MSG_DERROTA;
        controladorNivel().reubicarJugador(personajeActivo);
        movimientosPendientes.clear();
    }

    /**
     * rfmn5, rfmn9 y RN-42. Juego no compara el id del jefe: la Facultad conoce a su
     * jefeFinal y ControladorNivel responde si la condición de victoria se cumple.
     */
    private void procesarPosibleVictoria() {
        ControladorNivel controlador = controladorNivel();
        if (!controlador.verificarVictoria()) {
            return;
        }
        controlador.completarNivel();                          // Registro
        int siguiente = niveles.indexOf(nivelActual) + 1;
        if (siguiente < niveles.size()) {
            controlador.desbloquear(niveles.get(siguiente));   // NIVELBloqueado -> NIVELDesbloqueado
        }
        gestorMisiones.calcularProgreso(progreso, niveles);   // rfmp10
        mensaje = MSG_VICTORIA;
        finalizarJuego();   // v5: si era el último nivel pendiente, cierra la partida
    }

    /** Texto que la pantalla debe mostrar ("" si no hay). */
    public String consultarMensaje() {
        return mensaje;
    }

    /** Para el HUD de misiones (rfmp4): delega en GestorMisiones. */
    public List<String> describirMisiones() {
        return gestorMisiones.describirMisionesActivas();
    }

    /** Avisos emergentes de misiones y logros (rfmp5, RN-21). */
    public List<String> tomarNotificaciones() {
        return gestorMisiones.tomarNotificaciones();
    }

    /** Para la pantalla (regla 5): personaje y nivel que se dibujan. */
    public Personaje getPersonajeActivo() {
        return personajeActivo;
    }

    public Facultad getNivelActual() {
        return nivelActual;
    }

    public boolean estaEnPausa() {
        return enPausa;
    }
}
