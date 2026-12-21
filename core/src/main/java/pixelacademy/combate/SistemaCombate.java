package pixelacademy.combate;

import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.misiones.Recompensa;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.mundo.Barricada;
import pixelacademy.mundo.Escenarios;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.ObservadorEventos;
import pixelacademy.nucleo.ReceptorRecompensa;
import pixelacademy.nucleo.TipoEvento;
import pixelacademy.personajes.Personaje;

/**
 * Coordina el combate en cada fotograma (rfsc5 a rfsc8, rfhc12, rfjf13).
 *
 * Decisiones de diseño:
 * - No guarda enemigos: los pide al Escenario en cada fotograma (punto 4), así
 *   Mundo sigue siendo el dueño de quién está en cada lugar (punto 3).
 * - No calcula daños: pide a cada Combatiente que ataque o reciba el ataque
 *   ("pedir acciones, no datos").
 * - Observador del bus (punto 8) y receptor de HABILITAR_JEFE (punto 9): dos
 *   interfaces pequeñas en lugar de una grande (segregación de interfaces).
 */
public class SistemaCombate implements ObservadorEventos, ReceptorRecompensa {
    /** Alcance del ataque básico sin arma (Anexo G.2). */
    static final float ALCANCE_BASE = 48f;
    /** Mayor alcance de arma del Anexo C.3 (herramienta_laser): radio para pedir candidatos al Escenario. */
    static final float ALCANCE_MAXIMO_ARMA = 180f;
    /** Radio para pedir al Escenario todos sus enemigos en cada fotograma. */
    static final float RADIO_TODO_EL_ESCENARIO = Float.MAX_VALUE;

    private boolean hostilidadSuspendida;
    private final List<Jefe> jefes = new ArrayList<>();   // asociación 1 a 0..3

    /** @param jefes los jefes de los niveles (máx. 3, RN-31); Juego se los pasa al crearlo. */
    public SistemaCombate(List<Jefe> jefes) {
        if (jefes != null) {
            if (jefes.size() > 3) throw new IllegalArgumentException("hay como máximo 3 jefes (RN-31)");
            this.jefes.addAll(jefes);
        }
    }

    /** Un fotograma de combate: recargas, suspensión (rfsc8) e IA de los enemigos (rfen2). */
    public void actualizar(float delta, Personaje personaje, Escenarios escenario) {
        if (personaje == null || escenario == null) return;
        personaje.actualizarRecarga(delta);

        boolean personajeActivo = personaje.puedeActuar() && personaje.verificarVida();
        if (!personajeActivo) suspenderHostilidad();
        else hostilidadSuspendida = false; // Personajes volvió a habilitar acciones (rfa9)

        Combatiente objetivo = hostilidadSuspendida ? null : personaje;
        for (Enemigo enemigo : enemigosDe(escenario, personaje.getPosicion(), RADIO_TODO_EL_ESCENARIO)) {
            if (hostilidadSuspendida) enemigo.suspenderPersecucion();
            Vector2 antes = enemigo.getPosicion();
            enemigo.actualizarComportamiento(delta, objetivo);
            respetarMapa(enemigo, antes, escenario);
        }
    }

    /**
     * Ataque básico del jugador (CU-COM-005): golpea a todos los enemigos dentro del
     * alcance del arma equipada (lo decide Personaje con su Inventario, Anexo G.2; sin arma,
     * 48 px) y, si hay una barricada cerca, le notifica 1 golpe (RN-28).
     */
    public void procesarAtaquePersonaje(Personaje personaje, Escenarios escenario) {
        if (personaje == null || escenario == null) return;
        if (hostilidadSuspendida || !personaje.puedeActuar() || !personaje.puedeAtacar()) return;

        Combatiente atacante = personaje; // los métodos internos del paquete se ven desde Combatiente
        Vector2 posicion = personaje.getPosicion();
        for (Enemigo enemigo : enemigosDe(escenario, posicion, ALCANCE_MAXIMO_ARMA)) {
            if (!enemigo.verificarVida() || !enemigo.estaEnJuego()) continue;
            if (personaje.estaEnAlcanceDeAtaque(enemigo.distanciaA(posicion))) atacante.golpear(enemigo);
        }
        Object cercano = escenario.obtenerElemento(posicion);
        if (cercano instanceof Barricada barricada) barricada.recibirGolpe();

        // rfhc12: la recarga corre aunque no haya impacto; dura lo que diga el arma (Anexo C.3).
        atacante.iniciarRecarga(personaje.calcularRecargaDeAtaque());
    }

    /** CU-COM-008: bloquea ataques del jugador y manda a los enemigos a RETORNANDO. Idempotente. */
    public void suspenderHostilidad() {
        hostilidadSuspendida = true;
    }

    /** Escucha PERSONAJE_DERROTADO (contrato, tabla de eventos). */
    @Override
    public void recibirEvento(EventoJuego evento) {
        if (evento != null && evento.verificarCoincidencia(TipoEvento.PERSONAJE_DERROTADO, null)) suspenderHostilidad();
    }

    /**
     * Recompensa HABILITAR_JEFE (punto 9, rfjf13): habilita al jefe cuyo id_entidad es el
     * idReferencia de la recompensa. Devuelve false si no es de ese tipo o el jefe no existe.
     */
    @Override
    public boolean recibirRecompensa(Recompensa recompensa) {
        if (recompensa == null || recompensa.getTipo() != TipoRecompensa.HABILITAR_JEFE) return false;
        return habilitarJefe(recompensa.getIdReferencia());
    }

    // ------------------------------------- uso interno del paquete combate

    /** Habilita el jefe con ese id_entidad (rfjf13). False si no existe. */
    boolean habilitarJefe(String idJefe) {
        if (idJefe == null) return false;
        for (Jefe jefe : jefes) {
            if (jefe.idEntidad().equals(idJefe)) {
                jefe.habilitar();
                return true;
            }
        }
        return false;
    }

    boolean estaHostilidadSuspendida() {
        return hostilidadSuspendida;
    }

    /** rfen2: si el paso deja al enemigo fuera del mapa o dentro de un muro, se deshace. */
    private static void respetarMapa(Enemigo enemigo, Vector2 antes, Escenarios escenario) {
        Vector2 ahora = enemigo.getPosicion();
        if (ahora.equals(antes)) return;
        if (!escenario.verificarDentroDeLimites(ahora) || escenario.verificarObstaculoSolido(ahora)) enemigo.colocarEn(antes);
    }

    private static List<Enemigo> enemigosDe(Escenarios escenario, Vector2 posicion, float alcance) {
        List<Enemigo> enemigos = escenario.buscarEnemigosEnRango(posicion, alcance);
        return enemigos == null ? List.of() : enemigos;
    }
}
