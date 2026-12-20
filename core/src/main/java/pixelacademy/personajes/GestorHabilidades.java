package pixelacademy.personajes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.Map;

import pixelacademy.misiones.Recompensa;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.ReceptorRecompensa;
import pixelacademy.nucleo.TipoEvento;

/**
 * Habilidades desbloqueadas y equipadas del personaje (rfh12, rfh13, rfep20; RN-07).
 *
 * Responsabilidad única: decidir qué habilidades tiene el personaje y en qué ranura.
 * No sabe qué hace cada habilidad (eso es de cada subclase de Habilidad) ni cómo se
 * valida el maná (eso es de Personaje). Es el receptor de recompensas PODER (punto 9).
 */
public class GestorHabilidades implements ReceptorRecompensa {
    private static final int MAX_EQUIPADAS = 3;

    /** Habilidades del Anexo A.3 por identificador (PROVISIONAL: el ERS no fija los identificadores). */
    private static final Map<String, Supplier<Habilidad>> CATALOGO = Map.of(
            DobleSalto.ID, DobleSalto::new,
            CarreraVeloz.ID, CarreraVeloz::new,
            RegeneracionMana.ID, RegeneracionMana::new);

    private final List<Habilidad> desbloqueadas = new ArrayList<>();      // asociación 1 a 0..*
    private final Habilidad[] equipadas = new Habilidad[MAX_EQUIPADAS];   // asociación 1 a 0..3
    private final BusEventos busEventos;

    /** Lo crea Personaje (composición) y le pasa el bus para publicar PODER_DESBLOQUEADO. */
    GestorHabilidades(BusEventos busEventos) {
        this.busEventos = busEventos;
    }

    /** rfh12: agrega la habilidad si aún no está desbloqueada (sin duplicados). */
    public void desbloquear(Habilidad habilidad) {
        if (habilidad != null && !verificarDesbloqueo(habilidad)) {
            desbloqueadas.add(habilidad);
        }
    }

    /**
     * rfh13, CU-PER-012: equipa una habilidad desbloqueada en la ranura 1, 2 o 3.
     * Devuelve false si no está desbloqueada, si ya está equipada ("La habilidad ya está
     * equipada"), si la ranura no existe o está ocupada ("No hay ranuras de habilidad disponibles").
     */
    public boolean equipar(Habilidad habilidad, int ranura) {
        if (habilidad == null || !ranuraValida(ranura) || !verificarDesbloqueo(habilidad)) {
            return false;
        }
        if (estaEquipada(habilidad) || equipadas[ranura - 1] != null) {
            return false;
        }
        equipadas[ranura - 1] = buscarDesbloqueada(habilidad);
        return true;
    }

    /** Variante por identificador para Personaje.equiparHabilidad (la pantalla elige por id). */
    boolean equipar(String idHabilidad, int ranura) {
        for (Habilidad desbloqueada : desbloqueadas) {
            if (desbloqueada.tieneNombre(idHabilidad)) {
                return equipar(desbloqueada, ranura);
            }
        }
        return false;
    }

    /** rfh14: ejecuta la habilidad de la ranura; la validación de maná la hace Habilidad.ejecutar. */
    public boolean activar(int ranura, Personaje personaje) {
        if (!ranuraValida(ranura) || equipadas[ranura - 1] == null) {
            return false;
        }
        return equipadas[ranura - 1].ejecutar(personaje);
    }

    public void actualizarRecargas(float delta) {
        for (Habilidad habilidad : desbloqueadas) {
            habilidad.actualizarRecarga(delta);
        }
    }

    /**
     * rfep20, CU-PER-019: una recompensa PODER desbloquea la habilidad indicada en su
     * idReferencia y publica PODER_DESBLOQUEADO. Si ya estaba desbloqueada, no la duplica
     * y confirma la entrega. Devuelve false si no es de tipo PODER o la habilidad no existe.
     */
    @Override
    public boolean recibirRecompensa(Recompensa recompensa) {
        if (recompensa == null || recompensa.getTipo() != TipoRecompensa.PODER) {
            return false;
        }
        String idHabilidad = recompensa.getIdReferencia();
        if (verificarDesbloqueo(idHabilidad)) {
            return true;
        }
        Supplier<Habilidad> fabrica = CATALOGO.get(idHabilidad);
        if (fabrica == null) {
            return false;
        }
        desbloqueadas.add(fabrica.get());
        if (busEventos != null) {
            busEventos.publicar(new EventoJuego(TipoEvento.PODER_DESBLOQUEADO, idHabilidad));
        }
        return true;
    }

    private boolean verificarDesbloqueo(String nombre) {
        for (Habilidad habilidad : desbloqueadas) {
            if (habilidad.tieneNombre(nombre)) {
                return true;
            }
        }
        return false;
    }

    private boolean verificarDesbloqueo(Habilidad habilidad) {
        return buscarDesbloqueada(habilidad) != null;
    }

    /** Devuelve la instancia registrada (la que lleva la recarga), no la que llega por parámetro. */
    private Habilidad buscarDesbloqueada(Habilidad habilidad) {
        for (Habilidad desbloqueada : desbloqueadas) {
            if (desbloqueada.esMismaQue(habilidad)) {
                return desbloqueada;
            }
        }
        return null;
    }

    private boolean estaEquipada(Habilidad habilidad) {
        for (Habilidad equipada : equipadas) {
            if (equipada != null && equipada.esMismaQue(habilidad)) {
                return true;
            }
        }
        return false;
    }

    private static boolean ranuraValida(int ranura) {
        return ranura >= 1 && ranura <= MAX_EQUIPADAS;
    }

    public boolean desequipar(int ranura) {
        if (!ranuraValida(ranura) || equipadas[ranura - 1] == null) {
            return false;
        }
        equipadas[ranura - 1] = null;
        return true;
    }
}
