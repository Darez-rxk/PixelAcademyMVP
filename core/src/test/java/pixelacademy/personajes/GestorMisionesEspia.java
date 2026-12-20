package pixelacademy.personajes;

import java.util.EnumMap;
import java.util.Map;

import pixelacademy.misiones.GestorMisiones;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.nucleo.ReceptorRecompensa;

/** Doble de GestorMisiones (Módulo 5) que guarda los receptores registrados. */
class GestorMisionesEspia extends GestorMisiones {
    private final Map<TipoRecompensa, ReceptorRecompensa> receptores = new EnumMap<>(TipoRecompensa.class);

    @Override
    public void registrarReceptor(TipoRecompensa tipo, ReceptorRecompensa receptor) {
        receptores.put(tipo, receptor);
    }

    ReceptorRecompensa receptorDe(TipoRecompensa tipo) {
        return receptores.get(tipo);
    }
}
