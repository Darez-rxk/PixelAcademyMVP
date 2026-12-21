package pixelacademy.inventario;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import pixelacademy.misiones.Recompensa;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.mundo.ReceptorDeObjeto;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.ReceptorRecompensa;
import pixelacademy.nucleo.TipoEvento;
import pixelacademy.personajes.Personaje;

/**
 * Barra de inventario de 8 espacios (Anexo C.1). Coordina las reglas; cada
 * objeto decide cómo se apila, se aplica o se usa (polimorfismo), y los demás
 * módulos se ven solo a través de interfaces compartidas (inversión de dependencias).
 */
public class Inventario implements ReceptorRecompensa {
    private static final int CAPACIDAD = 8;
    private static final int SIN_SELECCION = -1;
    private static final String MENSAJE_LLENO = "Inventario lleno";                    // rfao6
    private static final String MENSAJE_NO_DESCARTABLE = "Este objeto no se puede descartar";  // supuesto (rfgi4)
    private static final String MENSAJE_NO_COMPATIBLE = "No se puede usar aquí";       // supuesto (CU-INV-008/009)

    private int indiceSeleccionado = SIN_SELECCION;
    private final Set<String> entregasRegistradas = new HashSet<>();
    private final Slot[] slots = new Slot[CAPACIDAD];
    private Equipable armaEquipada;
    private final CatalogoObjetos catalogoObjetos;
    private final BusEventos busEventos;
    private String mensajePendiente;
    private EstadoDeIngreso estadoDeIngreso;

    /** Contrato v4: quien publica recibe el bus por constructor. */
    public Inventario(CatalogoObjetos catalogoObjetos, BusEventos busEventos) {
        this.catalogoObjetos = Objects.requireNonNull(catalogoObjetos);
        this.busEventos = Objects.requireNonNull(busEventos);
        for (int i = 0; i < CAPACIDAD; i++) {
            slots[i] = new Slot();
        }
    }

    // ---------------- Gestión (rfgi1 a rfgi4) ----------------

    /** rfgi2: selecciona sin equipar ni usar; una posición vacía deja sin selección. */
    public void seleccionarSlot(int indice) {
        indiceSeleccionado = esIndiceValido(indice) && !slots[indice].verificarVacio() ? indice : SIN_SELECCION;
    }

    /** rfgi4, RN-38: descarta todas las unidades del espacio si no es esencial ni está equipado. */
    public boolean descartarSeleccionado() {
        Slot slot = slotSeleccionado();
        if (slot == null) {
            return false;
        }
        if (!slot.contenido().verificarDescarte() || slot.contiene(armaEquipada)) {
            mensajePendiente = MENSAJE_NO_DESCARTABLE;
            return false;
        }
        slot.vaciar();
        indiceSeleccionado = SIN_SELECCION;
        return true;
    }

    /**
     * rfgi1, rfgi3: dibuja la barra, el detalle del seleccionado y el mensaje pendiente (contrato v4).
     */
    public void mostrarEn(VistaInventario vista) {
        for (int i = 0; i < CAPACIDAD; i++) {
            slots[i].mostrarEn(vista, i, i == indiceSeleccionado, slots[i].contiene(armaEquipada));
        }
        Slot seleccionado = slotSeleccionado();
        if (seleccionado != null) {
            seleccionado.contenido().describirEn(vista);
        }
        if (mensajePendiente != null) {
            vista.mostrarMensaje(mensajePendiente);
            mensajePendiente = null;
        }
    }

    // ---------------- Obtención (rfao5 a rfao7) ----------------

    /**
     * Punto 6. Cada id de la lista es una unidad (un id repetido suma cantidad).
     * Devuelve true solo si toda la entrega se guardó; false si ya estaba
     * registrada, si trae un id fuera del catálogo o si no cabe completa.
     */
    public boolean recibirEntrega(String idEntrega, List<String> idsObjetos) {
        if (idEntrega == null || idEntrega.isBlank() || idsObjetos == null || idsObjetos.isEmpty()) {
            return false;
        }
        if (entregasRegistradas.contains(idEntrega)) {
            return false;   // rfao7: ya procesada, sin nuevo evento
        }
        List<Objeto> objetos = new ArrayList<>();
        for (String id : idsObjetos) {
            if (!catalogoObjetos.verificarExistencia(id)) {
                return false;
            }
            objetos.add(catalogoObjetos.crearObjeto(id));
        }
        if (!verificarCapacidad(objetos)) {
            mensajePendiente = MENSAJE_LLENO;   // rfao6, RN-13: se rechaza la entrega completa
            return false;
        }
        for (Objeto objeto : objetos) {
            colocar(slots, objeto);
        }
        entregasRegistradas.add(idEntrega);
        for (Objeto objeto : objetos) {
            busEventos.publicar(new EventoJuego(TipoEvento.OBJETO_OBTENIDO, objeto.obtenerId()));
        }
        return true;
    }

    /** Simula la entrega sobre una copia de los espacios: el inventario real no cambia. */
    private boolean verificarCapacidad(List<Objeto> objetos) {
        Slot[] simulacion = copiarSlots();
        for (Objeto objeto : objetos) {
            if (!colocar(simulacion, objeto)) {
                return false;
            }
        }
        return true;
    }

    /** Primero apila en un espacio compatible; si no hay, usa el primer espacio libre. */
    private static boolean colocar(Slot[] destino, Objeto objeto) {
        for (Slot slot : destino) {
            if (slot.verificarApilamiento(objeto)) {
                return slot.agregar(objeto);
            }
        }
        for (Slot slot : destino) {
            if (slot.verificarVacio()) {
                return slot.agregar(objeto);
            }
        }
        return false;
    }

    /**
     * Punto 9 (OBJETO → Inventario). idEntrega = "recompensa_" + id (contrato v4),
     * así una recompensa reclamada dos veces no duplica objetos (RN-14). Si no
     * cabe, devuelve false y la recompensa queda pendiente (RN-18).
     */
    @Override
    public boolean recibirRecompensa(Recompensa recompensa) {
        if (recompensa == null || recompensa.getTipo() != TipoRecompensa.OBJETO) {
            return false;
        }
        return recibirObjetosDeRecompensa(recompensa.getId(), recompensa.getIdReferencia(),
                recompensa.getCantidad());
    }

    boolean recibirObjetosDeRecompensa(String idRecompensa, String idObjeto, int cantidad) {
        if (idRecompensa == null || cantidad < 1) {
            return false;
        }
        return recibirEntrega("recompensa_" + idRecompensa, Collections.nCopies(cantidad, idObjeto));
    }

    // ---------------- Utilización (rfuo8 a rfuo13) ----------------

    /** CU-INV-007: descuenta una unidad solo si Personajes confirma el efecto (RN-15). */
    public boolean usarSobrePersonaje(Personaje personaje) {
        Slot slot = slotUsable(personaje);
        if (slot == null || !(slot.contenido() instanceof AplicableAPersonaje aplicable)) {
            return false;
        }
        if (!aplicable.aplicarA(personaje)) {
            return false;   // rechazo de Personajes: no se descuenta (RN-06)
        }
        descontarUnidad(slot);
        return true;
    }

    /**
     * CU-INV-008 y CU-INV-009 (punto 5): el elemento decide; solo se descuenta si
     * confirmó y el objeto se consume (llaves según catálogo, RN-37; herramientas nunca, RN-36).
     */
    public boolean usarSobreElemento(Personaje personaje, ReceptorDeObjeto receptor) {
        Slot slot = slotUsable(personaje);
        if (slot == null || receptor == null
                || !(slot.contenido() instanceof UtilizableEnEscenario utilizable)) {
            return false;
        }
        if (!receptor.recibirObjeto(utilizable)) {
            mensajePendiente = MENSAJE_NO_COMPATIBLE;
            return false;
        }
        if (utilizable.verificarConsumo()) {
            descontarUnidad(slot);
        }
        return true;
    }

    /**
     * rfuo8, RN-35: equipa el arma del espacio y reemplaza a la anterior, que sigue
     * en su espacio. La validación de acciones (rfuo13) la hace quien llama: ver reporte.
     */
    public boolean equiparArma(int indice) {
        if (!esIndiceValido(indice) || !(slots[indice].contenido() instanceof Equipable arma)) {
            return false;
        }
        armaEquipada = arma;
        return true;
    }

    /** Punto 2: sin arma se usa el ataque base (Anexo C.3). */
    public int calcularAtaqueConArma(int ataqueBase) {
        return armaEquipada == null ? ataqueBase : armaEquipada.calcularAtaque(ataqueBase);
    }

    /** Contrato v4: Combate consulta el alcance; sin arma usa el alcance base (Anexo C.3, G.2). */
    public boolean estaEnAlcanceConArma(float distancia, float alcanceBase) {
        return armaEquipada == null
                ? distancia >= 0f && distancia <= alcanceBase
                : armaEquipada.verificarAlcance(distancia);
    }

    /** Contrato v4: Combate consulta la recarga; sin arma usa la recarga base (Anexo C.3, G.2). */
    public float calcularRecargaConArma(float recargaBase) {
        return armaEquipada == null ? recargaBase : armaEquipada.calcularRecarga(recargaBase);
    }

    // ---------------- Conservación (Anexo C.5, RN-39, RN-40) ----------------

    /** Contrato v4: Juego lo invoca (vía Personaje) al iniciar un nivel. */
    public void registrarEstadoDeIngreso() {
        estadoDeIngreso = new EstadoDeIngreso(copiarSlots(), armaEquipada, new HashSet<>(entregasRegistradas));
    }

    /**
     * Contrato v4: reinicio manual del nivel. Vuelve a los objetos, cantidades,
     * arma equipada y entregas registradas que había al ingresar. Sin registro previo no hace nada.
     */
    public void restablecerEstadoDeIngreso() {
        if (estadoDeIngreso == null) {
            return;
        }
        for (int i = 0; i < CAPACIDAD; i++) {
            slots[i] = estadoDeIngreso.slots()[i].copia();
        }
        armaEquipada = estadoDeIngreso.armaEquipada();
        entregasRegistradas.clear();
        entregasRegistradas.addAll(estadoDeIngreso.entregas());
        indiceSeleccionado = SIN_SELECCION;
        mensajePendiente = null;
    }

    /** Foto inmutable del inventario al ingresar al nivel (patrón Memento, privado al módulo). */
    private record EstadoDeIngreso(Slot[] slots, Equipable armaEquipada, Set<String> entregas) {
    }

    // ---------------- Ayudas privadas ----------------

    private Slot[] copiarSlots() {
        Slot[] copia = new Slot[CAPACIDAD];
        for (int i = 0; i < CAPACIDAD; i++) {
            copia[i] = slots[i].copia();
        }
        return copia;
    }

    private boolean esIndiceValido(int indice) {
        return indice >= 0 && indice < CAPACIDAD;
    }

    private Slot slotSeleccionado() {
        if (!esIndiceValido(indiceSeleccionado) || slots[indiceSeleccionado].verificarVacio()) {
            return null;
        }
        return slots[indiceSeleccionado];
    }

    /** rfuo13, RN-16: sin acciones habilitadas u objeto seleccionado no se usa nada. */
    private Slot slotUsable(Personaje personaje) {
        if (personaje == null || !personaje.puedeActuar()) {
            return null;
        }
        return slotSeleccionado();
    }

    private void descontarUnidad(Slot slot) {
        slot.quitarUnidad();
        if (slot.verificarVacio()) {
            indiceSeleccionado = SIN_SELECCION;
        }
    }
}
