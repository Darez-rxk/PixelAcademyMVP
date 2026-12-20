package pixelacademy.misiones;

import java.util.ArrayList;
import java.util.List;
import pixelacademy.nucleo.ReceptorRecompensa;

/** Doble de los receptores de otros módulos (Personajes, Inventario, Mundo, Combate). */
class ReceptorFalso implements ReceptorRecompensa {
    final List<Recompensa> recibidas = new ArrayList<>();
    boolean acepta = true;

    @Override
    public boolean recibirRecompensa(Recompensa recompensa) {
        if (!acepta) {
            return false;
        }
        recibidas.add(recompensa);
        return true;
    }
}
