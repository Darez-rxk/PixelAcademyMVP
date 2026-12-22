package pixelacademy.personajes;

import com.badlogic.gdx.math.Vector2;

import pixelacademy.mundo.ELEMENTOInteractivo;

/** Doble de un elemento interactivo de Mundo (Módulo 2) que cuenta las interacciones. */
class InteractuableEspia extends ELEMENTOInteractivo {
    private int interacciones;

    InteractuableEspia() {
        super("espia", new Vector2(), 1f, 1f);
    }

    @Override
    public void interactuar(Personaje personaje) {
        interacciones++;
    }

    int interacciones() {
        return interacciones;
    }
}