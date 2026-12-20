package pixelacademy.misiones;

import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

/** Atajos para armar misiones en las pruebas sin pasar por el JSON. */
final class Fabrica {
    private Fabrica() {
    }

    static Mision mision(String id, int meta, Mision... prerrequisitos) {
        Mision m = new Mision(id, "Misión " + id, "Descripción", true, 1);
        m.agregarObjetivo(new Objetivo("Derrota rivales", TipoEvento.ENEMIGO_DERROTADO, "estudiante_rival", meta));
        for (Mision previa : prerrequisitos) {
            m.agregarPrerrequisito(previa);
        }
        m.reiniciar();
        return m;
    }

    static EventoJuego rivalDerrotado() {
        return new EventoJuego(TipoEvento.ENEMIGO_DERROTADO, "estudiante_rival");
    }
}
