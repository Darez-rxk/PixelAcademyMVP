package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;
import pixelacademy.inventario.UtilizableEnEscenario;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

/**
 * Barricada (Anexo B.3, rfeic21, RN-09, RN-28). Se rompe al tercer golpe del ataque básico
 * (SistemaCombate llama a recibirGolpe) o de una vez con herramienta_laboratorio
 * (Inventario llama a recibirObjeto → romperConHerramienta).
 * Al romperse publica DESAFIO_SALA_SUPERADO una sola vez, con el id de la barricada.
 */
public class Barricada extends ELEMENTOColision implements ReceptorDeObjeto {
    static final int GOLPES_NECESARIOS = 3;

    private final BusEventos busEventos;
    private int golpesRecibidos;
    private boolean rota;

    public Barricada(String id, Vector2 posicion, float ancho, float alto, BusEventos busEventos) {
        super(id, posicion, ancho, alto, true);
        if (busEventos == null) {
            throw new IllegalArgumentException("La barricada necesita el bus de eventos");
        }
        this.busEventos = busEventos;
    }

    /** Diagrama: +recibirGolpe(). */
    public void recibirGolpe() {
        if (rota) {
            return;
        }
        golpesRecibidos++;
        if (golpesRecibidos >= GOLPES_NECESARIOS) {
            romper();
        }
    }

    /** Diagrama: +romperConHerramienta(herramienta). true solo si se rompió con ella. */
    public boolean romperConHerramienta(UtilizableEnEscenario herramienta) {
        if (rota || herramienta == null || !herramienta.verificarCompatibilidad(getId())) {
            return false;
        }
        romper();
        return true;
    }

    /** ReceptorDeObjeto (la usa Inventario): misma acción que romperConHerramienta. */
    @Override
    public boolean recibirObjeto(UtilizableEnEscenario objeto) {
        return romperConHerramienta(objeto);
    }

    /** Diagrama: +colisionar(posicion). Rota ya no bloquea. */
    @Override
    public boolean colisionar(Vector2 posicion) {
        return !rota && super.colisionar(posicion);
    }

    public boolean estaRota() {
        return rota;
    }

    public int getGolpesRecibidos() {
        return golpesRecibidos;
    }

    @Override
    boolean permitePaso() {
        return rota;
    }

    @Override
    String describirEstado() {
        return rota ? "rota" : "golpes=" + golpesRecibidos;
    }

    @Override
    void restablecerEstado() {
        golpesRecibidos = 0;
        rota = false;
    }

    private void romper() {
        golpesRecibidos = GOLPES_NECESARIOS;
        rota = true;
        registrarCambioEstado();
        busEventos.publicar(new EventoJuego(TipoEvento.DESAFIO_SALA_SUPERADO, getId()));
    }
}
