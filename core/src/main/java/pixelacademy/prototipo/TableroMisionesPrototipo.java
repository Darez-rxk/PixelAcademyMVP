package pixelacademy.prototipo;

import java.util.List;
import java.util.function.Consumer;

import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.ObservadorEventos;
import pixelacademy.nucleo.TipoEvento;

/**
 * Escucha el BusEventos REAL igual que lo hará GestorMisiones: el prototipo
 * demuestra el punto de integración 8 sin que el emisor conozca al receptor.
 */
public final class TableroMisionesPrototipo implements ObservadorEventos {
    private final List<MisionPrototipo> misiones = List.of(
            new MisionPrototipo("Derrota 2 estudiantes rivales", TipoEvento.ENEMIGO_DERROTADO, "estudiante_rival", 2),
            new MisionPrototipo("Abre el casillero del patio", TipoEvento.OBJETO_OBTENIDO, "herramienta_laboratorio", 1),
            new MisionPrototipo("Rompe la barricada", TipoEvento.DESAFIO_SALA_SUPERADO, "barricada_patio", 1));
    private final Consumer<String> avisar;

    TableroMisionesPrototipo(Consumer<String> avisar) {
        this.avisar = avisar;
    }

    @Override
    public void recibirEvento(EventoJuego evento) {
        for (MisionPrototipo mision : misiones) {
            if (mision.registrarEvento(evento)) {
                avisar.accept("Mision cumplida");
            }
        }
        if (todasCompletas()) {
            avisar.accept("Todas las misiones cumplidas");
        }
    }

    public boolean todasCompletas() {
        return misiones.stream().allMatch(MisionPrototipo::estaCompleta);
    }

    public List<MisionPrototipo> misiones() {
        return misiones;
    }
}
