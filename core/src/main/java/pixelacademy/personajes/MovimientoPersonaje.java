package pixelacademy.personajes;

import com.badlogic.gdx.math.Vector2;

/**
 * Movimiento del personaje (diagrama final 1.0): velocidad, salto y saltos disponibles.
 *
 * Responsabilidad única: decidir cuánto y hacia dónde se mueve el personaje y si puede
 * saltar. La posición no vive aquí sino en Combatiente (es privada), así que mover()
 * devuelve el desplazamiento y Personaje lo aplica. Así esta clase no necesita conocer a
 * Personaje (la flecha del diagrama va solo de Personaje a MovimientoPersonaje).
 */
public class MovimientoPersonaje {
    /** PROVISIONAL (no está en el ERS): velocidad de desplazamiento en píxeles por segundo. */
    static final float VELOCIDAD_BASE = 150f;
    /** PROVISIONAL (no está en el ERS): segundos que dura un salto en el aire. */
    static final float FUERZA_SALTO = 0.5f;
    private static final int SALTOS_NORMALES = 1;

    private final float velocidadBase;
    private float velocidadActual;
    private final float fuerzaSalto;
    private int saltosMaximos = SALTOS_NORMALES;
    private int saltosRealizados;
    private boolean enSuelo = true;
    private float tiempoEnAire;

    MovimientoPersonaje() {
        this(VELOCIDAD_BASE, FUERZA_SALTO);
    }

    MovimientoPersonaje(float velocidadBase, float fuerzaSalto) {
        this.velocidadBase = velocidadBase;
        this.velocidadActual = velocidadBase;
        this.fuerzaSalto = fuerzaSalto;
    }

    /**
     * Desplazamiento de este fotograma: velocidad actual × delta en la dirección pedida.
     * Devuelve (0, 0) si no hay dirección o delta no es positivo. Personaje lo suma a su
     * posición (mover) o lo usa para proponer la siguiente posición (calcularSiguientePosicion).
     */
    public Vector2 mover(Direccion direccion, float delta) {
        if (direccion == null || delta <= 0f) {
            return new Vector2();
        }
        float distancia = velocidadActual * delta;
        return new Vector2(direccion.sentidoX() * distancia, direccion.sentidoY() * distancia);
    }

    /**
     * Salta si le quedan saltos: en el suelo siempre hay 1; con Doble salto, 2 hasta aterrizar.
     * Devuelve true si saltó.
     */
    public boolean saltar() {
        if (saltosRealizados >= saltosMaximos) {
            return false;
        }
        saltosRealizados++;
        enSuelo = false;
        // El segundo salto reinicia el tiempo en el aire aunque el primero aún no haya terminado.
        tiempoEnAire = fuerzaSalto;
        return true;
    }

    /** Avanza el tiempo del salto; al aterrizar recupera los saltos y vuelve a 1 salto. */
    public void actualizar(float delta) {
        if (delta <= 0f || enSuelo) {
            return;
        }
        tiempoEnAire = Habilidad.descontar(tiempoEnAire, delta);
        if (tiempoEnAire == 0f) {
            aterrizar();
        }
    }

    /** Carrera veloz usa 1,5; con 1 vuelve a la velocidad base. Un factor no positivo se ignora. */
    public void modificarVelocidad(float factor) {
        if (factor > 0f) {
            // Usar la velocidad base evita que el multiplicador se acumule al aplicarlo varias veces.
            velocidadActual = velocidadBase * factor;
        }
    }

    // ---------- Solo dentro del paquete ----------

    /** Doble salto (Anexo A.3): un salto adicional hasta volver a tocar el suelo. */
    void habilitarSaltoAdicional() {
        saltosMaximos = SALTOS_NORMALES + 1;
    }

    boolean verificarEnElAire() {
        return !enSuelo;
    }

    /** Derrota o reaparición: en el suelo, sin saltos extra y a velocidad base. */
    void reiniciar() {
        aterrizar();
        velocidadActual = velocidadBase;
    }

    private void aterrizar() {
        enSuelo = true;
        tiempoEnAire = 0f;
        saltosRealizados = 0;
        saltosMaximos = SALTOS_NORMALES;
    }
}
