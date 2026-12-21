package pixelacademy.personajes;

/**
 * Direcciones de desplazamiento del personaje (W, A, S, D o flechas, 3.1.4).
 * Cada dirección sabe en qué sentido mueve al personaje: así Personaje no necesita
 * un switch por dirección (abierto a extensión, cerrado a modificación).
 */
public enum Direccion {
    ARRIBA(0, 1), ABAJO(0, -1), IZQUIERDA(-1, 0), DERECHA(1, 0);

    private final int dx;
    private final int dy;

    Direccion(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /** Sentido horizontal: -1, 0 o 1. */
    int sentidoX() {
        return dx;
    }

    /** Sentido vertical: -1, 0 o 1 (eje Y hacia arriba, como en LibGDX). */
    int sentidoY() {
        return dy;
    }
}
