package pixelacademy.combate;

import java.util.List;
import java.util.Random;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.TipoEvento;

/**
 * Jefe final de un nivel (rfjf13 a rfjf15, RN-30, RN-31, RN-33).
 *
 * Decisiones de diseño:
 * - Hereda de Enemigo (Liskov): se comporta como un enemigo más dentro del
 *   Escenario y del SistemaCombate; solo cambia lo que el ERS dice que cambia
 *   (fases, habilitación, evento propio y botín seguro).
 * - La transición de fase se decide dentro de recibirDanio, el único momento en
 *   que la salud baja, así nadie de fuera tiene que preguntar la salud del jefe.
 */
public class Jefe extends Enemigo {
    private static final float UMBRAL_FASE_2 = 0.5f;
    private static final float REDUCCION_RECARGA_FASE_2 = 0.25f;

    private int fase;
    private boolean habilitado;
    private HabilidadEnemigo definitiva;   // composición 1 a 0..1

    private final boolean requiereHabilitacion;

    /**
     * @param definitiva           habilidad de fase 2; puede ser null
     * @param requiereHabilitacion true si el jefe espera la recompensa HABILITAR_JEFE de Misiones (RN-31)
     */
    public Jefe(String id, String nombre, int saludMaxima, int ataque, int defensa, float velocidad,
                Vector2 posicionInicial, List<String> botin, HabilidadEnemigo especial,
                HabilidadEnemigo definitiva, boolean requiereHabilitacion, BusEventos busEventos) {
        super(id, nombre, saludMaxima, ataque, defensa, velocidad, posicionInicial, botin, 1f,
                especial, busEventos, new Random());
        this.fase = 1;
        this.definitiva = definitiva;
        this.requiereHabilitacion = requiereHabilitacion;
        this.habilitado = !requiereHabilitacion;
    }

    /** Recompensa HABILITAR_JEFE (rfjf13). Repetirla no cambia nada. */
    public void habilitar() {
        if (habilitado) return;
        habilitado = true;
        if (verificarVida()) reiniciar();
    }

    /** Daño + paso a FASE_2 al llegar a 50 % o menos de salud (RN-30). */
    @Override
    public int recibirDanio(int danio) {
        if (!habilitado) return 0;
        int aplicado = super.recibirDanio(danio);
        if (fase == 1 && verificarVida() && verificarFaseDos()) cambiarFase();
        return aplicado;
    }

    /** RN-30: true cuando la salud está en 50 % o menos, el umbral de la FASE_2. */
    public boolean verificarFaseDos() {
        return porcentajeSalud() <= UMBRAL_FASE_2;
    }

    private void cambiarFase() {
        fase = 2;
        // RN-30: la recarga de la especial baja 25 %; la definitiva se habilita con
        // la recarga que da el Anexo D.1 para la fase 2.
        habilidadEspecial().reducirRecarga(REDUCCION_RECARGA_FASE_2);
    }

    /** En FASE_2 usa primero la definitiva si está lista; si no, la especial. */
    @Override
    public boolean usarHabilidadEspecial(Combatiente objetivo) {
        if (fase == 2 && lanzar(definitiva, objetivo)) return true;
        return super.usarHabilidadEspecial(objetivo);
    }

    /** CU-COM-015: botín exclusivo seguro y JEFE_DERROTADO una sola vez (RN-32). */
    @Override
    protected void derrotar() {
        prepararBotin(1f);
        publicar(TipoEvento.JEFE_DERROTADO);
    }

    /**
     * Reaparición del jugador: un jefe ya derrotado sigue derrotado (RN-33).
     * Un jefe vivo vuelve a su punto, con salud máxima y en FASE_1.
     */
    @Override
    public void reiniciar() {
        if (!verificarVida()) return;
        reiniciarCompleto();
    }

    // ----------------------------------------------- pantallas (rfsc9)

    /** Para la barra superior del jefe activo. */
    public boolean estaHabilitado() {
        return habilitado;
    }

    public int getFase() {
        return fase;
    }

    /** Reinicio manual completo del nivel: también revive a un jefe derrotado (RN-33). Lo llama ReinicioNivel.reiniciar() (Mundo). */
    public void reiniciarCompleto() {
        super.reiniciar();
        fase = 1;
        if (definitiva != null) definitiva.restablecer();
    }

    // ------------------------------------- uso interno del paquete combate

    @Override
    boolean estaEnJuego() {
        return habilitado;
    }

    @Override
    void actualizarRecargasHabilidades(float delta) {
        super.actualizarRecargasHabilidades(delta);
        if (definitiva != null) definitiva.actualizarRecarga(delta);
    }

    boolean requiereHabilitacion() {
        return requiereHabilitacion;
    }
}
