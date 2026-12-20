package pixelacademy.personajes;

import pixelacademy.mundo.Interactuable;

/** Doble de un elemento de Mundo (Módulo 2) que cuenta las interacciones. */
class InteractuableEspia implements Interactuable {
    private int interacciones;

    @Override
    public void interactuar(Personaje personaje) {
        interacciones++;
    }

    int interacciones() {
        return interacciones;
    }
}
