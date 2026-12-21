package pixelacademy.prototipo;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/** Enemigo común simplificado (Anexo D.1, RN-26). Temporal: lo reemplaza combate.Enemigo. */
public final class EnemigoPrototipo {
    static final float TAMANIO = 26f;            // valor del prototipo
    static final float VELOCIDAD = 85f;          // valor del prototipo (px/s)
    static final float RANGO_DETECCION = 220f;   // RN-26
    static final float RANGO_RETORNO = 380f;     // RN-26
    static final float ALCANCE_GOLPE = 34f;      // valor del prototipo

    public enum Estado { PATRULLANDO, PERSIGUIENDO, RETORNANDO, DERROTADO }

    private final String id;
    private final String nombre;
    private final int saludMaxima;
    private final int ataque;
    private final int defensa;
    private final float recarga;
    private final Vector2 posicionInicial;
    private final Vector2 posicion = new Vector2();
    private int salud;
    private float tiempoRecarga;
    private float reloj;
    private Estado estado;

    EnemigoPrototipo(String id, String nombre, int salud, int ataque, int defensa, float recarga, float x, float y) {
        this.id = id;
        this.nombre = nombre;
        this.saludMaxima = salud;
        this.ataque = ataque;
        this.defensa = defensa;
        this.recarga = recarga;
        this.posicionInicial = new Vector2(x, y);
        reiniciar();
    }

    /** RN-33: vuelve a su posición inicial con salud completa. */
    void reiniciar() {
        posicion.set(posicionInicial);
        salud = saludMaxima;
        tiempoRecarga = 0;
        estado = Estado.PATRULLANDO;
    }

    /** @return el daño que hace al jugador en este fotograma (0 si no ataca). */
    int actualizar(float delta, Vector2 jugador, int defensaJugador) {
        if (estado == Estado.DERROTADO) {
            return 0;
        }
        reloj += delta;
        tiempoRecarga = Math.max(0, tiempoRecarga - delta);
        float distancia = centro().dst(jugador);

        if (estado == Estado.RETORNANDO) {
            if (moverHacia(posicionInicial, delta)) {
                estado = Estado.PATRULLANDO;
                salud = saludMaxima;      // RN-26: recupera su salud máxima
            }
            return 0;
        }
        if (estado == Estado.PERSIGUIENDO && distancia > RANGO_RETORNO) {
            estado = Estado.RETORNANDO;
            return 0;
        }
        if (distancia <= RANGO_DETECCION) {
            estado = Estado.PERSIGUIENDO;
        }
        if (estado == Estado.PATRULLANDO) {
            posicion.x = posicionInicial.x + (float) Math.sin(reloj * 1.2f) * 40f;   // patrulla corta
            return 0;
        }
        if (distancia > ALCANCE_GOLPE) {
            moverHacia(new Vector2(jugador).sub(TAMANIO / 2, TAMANIO / 2), delta);
            return 0;
        }
        if (tiempoRecarga == 0) {
            tiempoRecarga = recarga;
            return Math.max(1, ataque - defensaJugador);   // RN-23 con multiplicador 1
        }
        return 0;
    }

    private boolean moverHacia(Vector2 destino, float delta) {
        Vector2 paso = new Vector2(destino).sub(posicion);
        float falta = paso.len();
        float avance = VELOCIDAD * delta;
        if (falta <= avance) {
            posicion.set(destino);
            return true;
        }
        posicion.mulAdd(paso.nor(), avance);
        return false;
    }

    /** RN-22. @return true si este golpe lo derrotó. */
    boolean recibirGolpe(int ataqueJugador) {
        if (estado == Estado.DERROTADO) {
            return false;
        }
        salud = Math.max(0, salud - Math.max(1, ataqueJugador - defensa));
        estado = Estado.PERSIGUIENDO;
        if (salud == 0) {
            estado = Estado.DERROTADO;
            return true;
        }
        return false;
    }

    boolean estaDerrotado() {
        return estado == Estado.DERROTADO;
    }

    Vector2 centro() {
        return new Vector2(posicion.x + TAMANIO / 2, posicion.y + TAMANIO / 2);
    }

    // --- lectura para la pantalla (regla 5: get solo donde una pantalla lo necesita)
    public Rectangle area() { return new Rectangle(posicion.x, posicion.y, TAMANIO, TAMANIO); }
    public String id() { return id; }
    public String nombre() { return nombre; }
    public float porcentajeSalud() { return salud / (float) saludMaxima; }
    public Estado estado() { return estado; }
}
