package pixelacademy.personajes;

/**
 * Habilidad dinámica del personaje (rfh12 a rfh15, Anexo A.3).
 *
 * Patrón Método Plantilla: ejecutar() fija el algoritmo común (recarga, validación y
 * descuento de maná con Personaje.consumirMana) y cada subclase solo define su efecto
 * en aplicarEfecto(). Así una habilidad nueva se agrega sin tocar esta clase (OCP) y
 * ninguna subclase puede saltarse la validación de maná (rfh15, LSP).
 */
public abstract class Habilidad {
    private final String nombre;
    private final int costoMana;
    private final float duracion;
    private final float tiempoRecarga;
    private float tiempoRestante;

    /** Margen para errores de redondeo de float al sumar fotogramas (1/60 s). */
    static final float MARGEN_TIEMPO = 1e-4f;

    Habilidad(String nombre, int costoMana, float duracion, float tiempoRecarga) {
        this.nombre = nombre;
        this.costoMana = costoMana;
        this.duracion = duracion;
        this.tiempoRecarga = tiempoRecarga;
        this.tiempoRestante = 0f;
    }

    /**
     * CU-PER-013 usarHabilidad con CU-PER-014 validarYDescontarMana.
     * Si la habilidad está en recarga o Personaje rechaza el costo (acciones
     * deshabilitadas o maná insuficiente), no aplica efectos ni descuenta maná.
     */
    public boolean ejecutar(Personaje personaje) {
        // Validamos primero la recarga para que una pulsación repetida no gaste maná.
        if (personaje == null || !verificarDisponibilidad()) {
            return false;
        }
        if (!personaje.consumirMana(costoMana)) {
            return false;
        }
        aplicarEfecto(personaje);
        tiempoRestante = tiempoRecarga;
        return true;
    }

    /** Cada subclase aplica su efecto aquí. {@code ejecutar()} ya descontó el maná. */
    protected abstract void aplicarEfecto(Personaje personaje);

    /** true cuando terminó su tiempo de recarga. */
    public boolean verificarDisponibilidad() {
        return tiempoRestante <= 0f;
    }

    public void actualizarRecarga(float delta) {
        if (delta > 0f && tiempoRestante > 0f) {
            tiempoRestante = descontar(tiempoRestante, delta);
        }
    }

    /** Resta delta a un temporizador; por debajo del margen de redondeo queda en cero. */
    static float descontar(float tiempo, float delta) {
        float resto = tiempo - delta;
        return resto <= MARGEN_TIEMPO ? 0f : resto;
    }

    /** Duración del efecto, para las subclases con efecto sostenido. */
    float duracionEfecto() {
        return duracion;
    }

    /** Pide una acción en vez de exponer el nombre: "¿eres esta habilidad?". */
    boolean tieneNombre(String otroNombre) {
        return nombre.equals(otroNombre);
    }

    boolean esMismaQue(Habilidad otra) {
        return otra != null && tieneNombre(otra.nombre);
    }
}
