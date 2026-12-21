package pixelacademy.combate;

/**
 * Habilidad especial o definitiva de un enemigo o jefe (rfhc11, Anexo D.1).
 *
 * Responsabilidad única: sabe su multiplicador, su alcance y su recarga.
 * No conoce al objetivo: el Enemigo decide cuándo usarla y a quién golpea.
 */
public class HabilidadEnemigo {
    static final float RECARGA_MINIMA = 0.25f;   // rfhc12: rango 0,25 s a 15,0 s
    static final float RECARGA_MAXIMA = 15.0f;
    static final float MULTIPLICADOR_MINIMO = 1.0f; // rfsc7: rango 1,0 a 1,8
    static final float MULTIPLICADOR_MAXIMO = 1.8f;

    private String nombre;
    private float multiplicador;
    private float alcance;
    private float tiempoRecarga;
    private float tiempoRestante;
    private final float recargaOriginal;

    public HabilidadEnemigo(String nombre, float multiplicador, float alcance, float tiempoRecarga) {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("nombre vacío");
        if (multiplicador < MULTIPLICADOR_MINIMO || multiplicador > MULTIPLICADOR_MAXIMO)
            throw new IllegalArgumentException("multiplicador fuera de 1,0 a 1,8");
        if (alcance <= 0f) throw new IllegalArgumentException("alcance debe ser mayor que 0");
        if (tiempoRecarga < RECARGA_MINIMA || tiempoRecarga > RECARGA_MAXIMA)
            throw new IllegalArgumentException("recarga fuera de 0,25 s a 15,0 s");
        this.nombre = nombre;
        this.multiplicador = multiplicador;
        this.alcance = alcance;
        this.tiempoRecarga = tiempoRecarga;
        this.recargaOriginal = tiempoRecarga;
        this.tiempoRestante = 0f;
    }

    public boolean verificarRecarga() {
        return tiempoRestante <= 0f;
    }

    /** Marca la habilidad como usada: arranca su recarga. */
    public void activar() {
        tiempoRestante = tiempoRecarga;
    }

    public void actualizarRecarga(float delta) {
        if (delta <= 0f) return;
        tiempoRestante -= delta;
        if (tiempoRestante < Combatiente.EPSILON) tiempoRestante = 0f;
    }

    /** Reduce la recarga en un porcentaje (fase 2 del jefe: 0.25 = 25 %, RN-30). */
    public void reducirRecarga(float porcentaje) {
        if (porcentaje <= 0f || porcentaje >= 1f) return;
        tiempoRecarga = Math.max(RECARGA_MINIMA, tiempoRecarga * (1f - porcentaje));
        tiempoRestante = Math.min(tiempoRestante, tiempoRecarga);
    }

    /** piso(ataqueBase × multiplicador) (RN-23). La defensa la resta el objetivo. */
    public int calcularAtaque(int ataqueBase) {
        return (int) Math.floor(ataqueBase * multiplicador);
    }

    // ------------------------------------- uso interno del paquete combate

    boolean estaEnAlcance(float distancia) {
        return distancia <= alcance;
    }

    /** Vuelve a la recarga del catálogo, lista para usarse (reinicio del jefe). */
    void restablecer() {
        tiempoRecarga = recargaOriginal;
        tiempoRestante = 0f;
    }

    String nombre() {
        return nombre;
    }
}
