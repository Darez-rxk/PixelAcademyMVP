package pixelacademy.combate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.inventario.Inventario;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

/**
 * Enemigo común (rfen1 a rfen4, rfhc11, Anexo D.1).
 *
 * Decisiones de diseño:
 * - Máquina de estados simple (EstadoEnemigo) dentro de actualizarComportamiento:
 *   PATRULLANDO → PERSIGUIENDO a 220 px, PERSIGUIENDO → RETORNANDO a más de 380 px
 *   (RN-26), RETORNANDO → PATRULLANDO al llegar a su punto inicial con salud máxima.
 * - Un objetivo null significa "no hay a quién perseguir" (hostilidad suspendida,
 *   rfsc8): el enemigo retorna sin atacar.
 * - Inversión de dependencias: recibe el BusEventos por constructor (regla del contrato)
 *   y el Inventario como parámetro de entregarBotin; no crea a sus colaboradores.
 * - El botín se calcula una vez por derrota y queda pendiente hasta que el
 *   Inventario lo acepte (RN-32); cada derrota usa un idEntrega distinto (RN-14).
 */
public class Enemigo extends Combatiente {
    /** RN-26 */
    static final float RANGO_DETECCION = 220f;
    /** RN-26 */
    static final float RANGO_RETORNO = 380f;
    /** Recarga del ataque básico heredado; los enemigos atacan con su habilidad especial. */
    static final float RECARGA_ATAQUE_ENEMIGO = 0.40f;

    private static final AtomicInteger CONTADOR_INSTANCIAS = new AtomicInteger();

    private String id;
    private String nombre;
    private float velocidad;
    private float rangoDeteccion;
    private float rangoRetorno;
    private Vector2 posicionInicial;
    private EstadoEnemigo estadoIA;
    private List<String> botin;
    private HabilidadEnemigo especial;   // composición 1 a 1

    private final BusEventos busEventos;
    private final float probabilidadBotin;
    private final Random azar;
    private final int numeroInstancia;
    private int derrotas;
    private final List<String> botinPendiente = new ArrayList<>();
    private String idEntregaPendiente;

    /**
     * @param id                identificador de catálogo en snake_case (Anexo D.1), p. ej. "estudiante_rival"
     * @param probabilidadBotin entre 0 y 1 (0.40 = 40 %, Anexo D.1)
     */
    public Enemigo(String id, String nombre, int saludMaxima, int ataque, int defensa, float velocidad,
                   Vector2 posicionInicial, List<String> botin, float probabilidadBotin,
                   HabilidadEnemigo especial, BusEventos busEventos) {
        this(id, nombre, saludMaxima, ataque, defensa, velocidad, posicionInicial, botin, probabilidadBotin,
                especial, busEventos, new Random());
    }

    /** Constructor con el generador de azar inyectado, para pruebas deterministas. */
    Enemigo(String id, String nombre, int saludMaxima, int ataque, int defensa, float velocidad,
            Vector2 posicionInicial, List<String> botin, float probabilidadBotin,
            HabilidadEnemigo especial, BusEventos busEventos, Random azar) {
        super(saludMaxima, ataque, defensa, posicionInicial, RECARGA_ATAQUE_ENEMIGO);
        if (!esIdentificadorValido(id)) throw new IllegalArgumentException("id inválido (Anexo E.1.2): " + id);
        if (especial == null) throw new IllegalArgumentException("todo enemigo tiene una habilidad especial");
        if (busEventos == null) throw new IllegalArgumentException("se requiere el BusEventos");
        if (velocidad <= 0f) throw new IllegalArgumentException("velocidad debe ser mayor que 0");
        this.id = id;
        this.nombre = nombre;
        this.velocidad = velocidad;
        this.rangoDeteccion = RANGO_DETECCION;
        this.rangoRetorno = RANGO_RETORNO;
        this.posicionInicial = posicionInicial == null ? new Vector2() : new Vector2(posicionInicial);
        this.estadoIA = EstadoEnemigo.PATRULLANDO;
        this.botin = botin == null ? List.of() : List.copyOf(botin);
        this.probabilidadBotin = Math.max(0f, Math.min(1f, probabilidadBotin));
        this.especial = especial;
        this.busEventos = busEventos;
        this.azar = azar;
        this.numeroInstancia = CONTADOR_INSTANCIAS.incrementAndGet();
    }

    // ------------------------------------------------------------------- IA

    /** Un paso de IA por fotograma (CU-COM-002). */
    public void actualizarComportamiento(float delta, Combatiente objetivo) {
        if (!verificarVida() || !estaEnJuego()) return;
        actualizarRecarga(delta);
        actualizarRecargasHabilidades(delta);

        boolean hayObjetivo = objetivo != null && objetivo.verificarVida();
        switch (estadoIA) {
            case PATRULLANDO -> {
                if (hayObjetivo && distanciaA(objetivo) <= rangoDeteccion) estadoIA = EstadoEnemigo.PERSIGUIENDO;
            }
            case PERSIGUIENDO -> {
                if (!hayObjetivo || distanciaA(objetivo) > rangoRetorno) {
                    estadoIA = EstadoEnemigo.RETORNANDO;
                } else if (estaEnRangoDeAtaque(objetivo)) {
                    usarHabilidadEspecial(objetivo);
                } else {
                    moverHacia(objetivo.getPosicion(), velocidad * delta);
                }
            }
            case RETORNANDO -> retornar(delta);
        }
    }

    public boolean estaEnRangoDeAtaque(Combatiente objetivo) {
        return objetivo != null && especial.estaEnAlcance(distanciaA(objetivo));
    }

    /** Ataque con la habilidad especial (rfhc11, RN-23). Devuelve true si se ejecutó. */
    public boolean usarHabilidadEspecial(Combatiente objetivo) {
        return lanzar(especial, objetivo);
    }

    // ---------------------------------------------------------------- botín

    /**
     * Entrega el botín pendiente al inventario (punto de integración 6).
     * Si el inventario lo rechaza, el botín sigue pendiente en el escenario (RN-32).
     * @return true solo si el inventario aceptó la entrega
     */
    public boolean entregarBotin(Inventario inventario) {
        if (inventario == null || botinPendiente.isEmpty()) return false;
        boolean aceptado = inventario.recibirEntrega(idEntregaPendiente, List.copyOf(botinPendiente));
        if (aceptado) {
            botinPendiente.clear();
            idEntregaPendiente = null;
        }
        return aceptado;
    }

    /** Derrota de enemigo común (CU-COM-003): botín y evento ENEMIGO_DERROTADO una sola vez. */
    @Override
    protected void derrotar() {
        prepararBotin(probabilidadBotin);
        publicar(TipoEvento.ENEMIGO_DERROTADO);
    }

    /** Vuelve al punto inicial, con salud máxima y patrullando (rfen4, RN-33). */
    public void reiniciar() {
        restablecer(posicionInicial);
        estadoIA = EstadoEnemigo.PATRULLANDO;
        especial.restablecer();
    }

    // ----------------------------------------------- pantallas (rfsc9)

    public String getNombre() {
        return nombre;
    }

    public EstadoEnemigo getEstadoIA() {
        return estadoIA;
    }

    /** True si dejó botín que el inventario aún no aceptó (para dibujarlo en el suelo). */
    public boolean tieneBotinPendiente() {
        return !botinPendiente.isEmpty();
    }

    // ------------------------------------- uso interno del paquete combate

    /** Jefe lo redefine: un jefe sin habilitar no actúa ni recibe daño (RN-31). */
    boolean estaEnJuego() {
        return true;
    }

    /** Jefe lo amplía para actualizar también su habilidad definitiva. */
    void actualizarRecargasHabilidades(float delta) {
        especial.actualizarRecarga(delta);
    }

    String idEntidad() {
        return id;
    }

    HabilidadEnemigo habilidadEspecial() {
        return especial;
    }

    void suspenderPersecucion() {
        if (verificarVida() && estadoIA != EstadoEnemigo.PATRULLANDO) estadoIA = EstadoEnemigo.RETORNANDO;
    }

    boolean lanzar(HabilidadEnemigo habilidad, Combatiente objetivo) {
        if (habilidad == null || objetivo == null || !verificarVida() || !estaEnJuego()
                || !objetivo.verificarVida() || !habilidad.verificarRecarga()
                || !habilidad.estaEnAlcance(distanciaA(objetivo))) {
            return false;
        }
        objetivo.recibirAtaque(habilidad.calcularAtaque(calcularAtaque()));
        habilidad.activar();
        return true;
    }

    void prepararBotin(float probabilidad) {
        derrotas++;
        botinPendiente.clear();
        idEntregaPendiente = null;
        if (botin.isEmpty()) return;
        if (probabilidad >= 1f || azar.nextFloat() < probabilidad) {
            botinPendiente.addAll(botin);
            idEntregaPendiente = "botin_" + id + "_" + numeroInstancia + "_" + derrotas;
        }
    }

    void publicar(TipoEvento tipo) {
        busEventos.publicar(new EventoJuego(tipo, id));
    }

    List<String> botinPendiente() {
        return Collections.unmodifiableList(botinPendiente);
    }

    // ------------------------------------------------------------ privados

    private void retornar(float delta) {
        float paso = velocidad * delta;
        if (distanciaA(posicionInicial) <= paso) {
            reiniciar(); // llegó: salud máxima y patrulla (RN-26)
        } else {
            moverHacia(posicionInicial, paso);
        }
    }

    private void moverHacia(Vector2 destino, float distancia) {
        Vector2 direccion = new Vector2(destino).sub(getPosicion());
        float restante = direccion.len();
        if (restante == 0f) return;
        desplazar(direccion, Math.min(distancia, restante));
    }

    /** Anexo E.1.2: minúsculas, dígitos y guion bajo; 1 a 40 caracteres; sin "_" al inicio, al final ni doble. */
    static boolean esIdentificadorValido(String id) {
        return id != null && id.length() <= 40 && id.matches("[a-z0-9]+(_[a-z0-9]+)*");
    }
}
