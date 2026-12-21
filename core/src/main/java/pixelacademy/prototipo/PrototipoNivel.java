package pixelacademy.prototipo;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import pixelacademy.nucleo.AccionJugador;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;
import pixelacademy.personajes.Direccion;

/**
 * Lógica del prototipo: el patio de la Facultad de Ingeniería de Sistemas
 * (Nivel 1, Anexo B.1). Sin dibujo: se puede probar con JUnit sin ventana.
 * Temporal: la reemplazan Juego + las clases de los cinco módulos.
 */
public final class PrototipoNivel {
    public static final float ANCHO = 960f;
    public static final float ALTO = 540f;
    static final float TAMANIO_JUGADOR = 26f;
    static final float VELOCIDAD = 160f;             // valor del prototipo (px/s)
    static final float ALCANCE_ATAQUE = 52f;         // valor del prototipo
    static final float RECARGA_ATAQUE = 0.40f;       // RN-25
    static final float INVULNERABLE = 0.60f;         // RN-25
    static final float DISTANCIA_INTERACCION = 48f;  // valor del prototipo
    static final int CAPACIDAD = 8;                  // Anexo C.1
    static final String NOMBRE = "Andres";

    private final BusEventos bus;
    private final TableroMisionesPrototipo misiones;
    private final Random azar = new Random(2026);

    private final Vector2 puntoInicio = new Vector2(70, 250);
    private final Vector2 jugador = new Vector2();
    private final int saludMaxima = 100, manaMaximo = 20, ataqueBase = 10, defensa = 5;   // Anexo A.2
    private int salud, mana;
    private float recargaAtaque, invulnerable, carreraVeloz, recargaCarrera, regeneracion, recargaRegeneracion;
    private boolean enPausa;
    private float relojAtaque;
    private float acumuladoRegeneracion;

    private final List<Rectangle> muros = new ArrayList<>();
    private final List<EnemigoPrototipo> enemigos = new ArrayList<>();
    private final Rectangle casillero = new Rectangle(440, 430, 34, 44);
    private boolean casilleroAbierto;
    private final Rectangle barricada = new Rectangle(800, 230, 22, 90);
    private int golpesBarricada = 3;                 // Anexo B.3
    private final Rectangle salida = new Rectangle(900, 230, 40, 90);

    private final List<String> slots = new ArrayList<>(Collections.nCopies(CAPACIDAD, null));
    private final int[] cantidades = new int[CAPACIDAD];
    private int seleccionado;

    private String mensaje = "WASD para moverte - K atacar - E interactuar - Q usar";
    private float tiempoMensaje = 6f;

    public PrototipoNivel(BusEventos bus) {
        this.bus = bus;
        this.misiones = new TableroMisionesPrototipo(this::avisar);
        bus.suscribir(misiones);
        armarSala();
        reaparecer();
    }

    private void armarSala() {
        muros.add(new Rectangle(0, 0, ANCHO, 16));            // bordes (rfmn1)
        muros.add(new Rectangle(0, ALTO - 16, ANCHO, 16));
        muros.add(new Rectangle(0, 0, 16, ALTO));
        muros.add(new Rectangle(ANCHO - 16, 0, 16, ALTO));
        muros.add(new Rectangle(780, 16, 60, 214));           // pared que deja paso solo por la barricada
        muros.add(new Rectangle(780, 320, 60, 204));
        muros.add(new Rectangle(220, 140, 120, 40));          // mesas del patio (rfmn2, Anexo B.3)
        muros.add(new Rectangle(220, 360, 120, 40));
        muros.add(new Rectangle(520, 250, 40, 120));
        // Anexo D.1: estudiante_rival (salud 40, ataque 8, defensa 2, recarga 1,5 s)
        enemigos.add(new EnemigoPrototipo("estudiante_rival", "Estudiante rival", 40, 8, 2, 1.5f, 420, 120));
        enemigos.add(new EnemigoPrototipo("estudiante_rival", "Estudiante rival", 40, 8, 2, 1.5f, 640, 330));
        // Anexo D.1: ayudante_catedra (salud 55, ataque 11, defensa 4, recarga 2,5 s)
        enemigos.add(new EnemigoPrototipo("ayudante_catedra", "Ayudante de catedra", 55, 11, 4, 2.5f, 660, 120));
    }

    // ------------------------------------------------------------------ entrada

    /** Movimiento continuo: la pantalla lo llama cada fotograma con las teclas presionadas. */
    public void mover(Direccion direccion, float delta) {
        if (enPausa) {
            return;
        }
        float v = VELOCIDAD * (carreraVeloz > 0 ? 1.5f : 1f) * delta;   // Carrera veloz +50 % (A.3)
        float dx = direccion == Direccion.IZQUIERDA ? -v : direccion == Direccion.DERECHA ? v : 0;
        float dy = direccion == Direccion.ABAJO ? -v : direccion == Direccion.ARRIBA ? v : 0;
        Rectangle siguiente = new Rectangle(jugador.x + dx, jugador.y + dy, TAMANIO_JUGADOR, TAMANIO_JUGADOR);
        if (!chocaConSolido(siguiente)) {
            jugador.add(dx, dy);
        }
        if (salida.overlaps(areaJugador())) {
            avisar("Llegaste al pasillo (fin del prototipo)");
        }
    }

    /** Acciones de una sola pulsación (ERS 3.1.4). */
    public void ejecutar(AccionJugador accion) {
        if (accion == AccionJugador.PAUSAR) {
            enPausa = !enPausa;
            return;
        }
        if (enPausa) {
            return;
        }
        switch (accion) {
            case ATACAR -> atacar();
            case INTERACTUAR -> interactuar();
            case USAR_OBJETO -> usarSeleccionado();
            case DESCARTAR_OBJETO -> descartarSeleccionado();
            case HABILIDAD_1 -> avisar("Doble salto: no aplica en esta vista superior");
            case HABILIDAD_2 -> activarCarreraVeloz();
            case HABILIDAD_3 -> activarRegeneracion();
            default -> { }
        }
    }

    public void seleccionarSlot(int indice) {
        seleccionado = Math.floorMod(indice, CAPACIDAD);
    }

    // ------------------------------------------------------------------ bucle

    public void actualizar(float delta) {
        if (enPausa) {
            return;
        }
        recargaAtaque = Math.max(0, recargaAtaque - delta);
        invulnerable = Math.max(0, invulnerable - delta);
        carreraVeloz = Math.max(0, carreraVeloz - delta);
        recargaCarrera = Math.max(0, recargaCarrera - delta);
        recargaRegeneracion = Math.max(0, recargaRegeneracion - delta);
        relojAtaque = Math.max(0, relojAtaque - delta);
        tiempoMensaje = Math.max(0, tiempoMensaje - delta);
        if (regeneracion > 0) {                                   // 2 de maná por segundo, 5 s (A.3)
            float paso = Math.min(delta, regeneracion);
            regeneracion -= paso;
            acumuladoRegeneracion += paso;
            while (acumuladoRegeneracion >= 1f - 1e-4f) {
                acumuladoRegeneracion -= 1f;
                mana = Math.min(manaMaximo, mana + 2);
            }
        }
        Vector2 centro = centroJugador();
        for (EnemigoPrototipo enemigo : enemigos) {
            int danio = enemigo.actualizar(delta, centro, defensa);
            if (danio > 0) {
                recibirDanio(danio);
            }
        }
    }

    // ------------------------------------------------------------------ reglas

    private void atacar() {
        if (recargaAtaque > 0) {
            return;
        }
        recargaAtaque = RECARGA_ATAQUE;
        relojAtaque = 0.12f;
        Vector2 centro = centroJugador();
        for (EnemigoPrototipo enemigo : enemigos) {
            if (!enemigo.estaDerrotado() && enemigo.centro().dst(centro) <= ALCANCE_ATAQUE + EnemigoPrototipo.TAMANIO / 2) {
                if (enemigo.recibirGolpe(ataqueBase)) {
                    bus.publicar(new EventoJuego(TipoEvento.ENEMIGO_DERROTADO, enemigo.id()));
                    soltarBotin(enemigo);
                }
            }
        }
        if (golpesBarricada > 0 && cerca(barricada, ALCANCE_ATAQUE)) {   // RN-28
            golpesBarricada--;
            avisar(golpesBarricada == 0 ? "Barricada rota" : "Barricada: faltan " + golpesBarricada + " golpes");
            if (golpesBarricada == 0) {
                bus.publicar(new EventoJuego(TipoEvento.DESAFIO_SALA_SUPERADO, "barricada_patio"));
            }
        }
    }

    /** Anexo C.2: bebida_energetica 40 %, cafe_politico 50 %. */
    private void soltarBotin(EnemigoPrototipo enemigo) {
        boolean esRival = enemigo.id().equals("estudiante_rival");
        double probabilidad = esRival ? 0.40 : 0.50;
        if (azar.nextDouble() < probabilidad) {
            recibir(List.of(esRival ? "bebida_energetica" : "cafe_politico"));
        } else {
            avisar(enemigo.nombre() + " derrotado");
        }
    }

    private void interactuar() {
        if (!cerca(casillero, DISTANCIA_INTERACCION)) {
            avisar("No hay nada para interactuar");
            return;
        }
        if (casilleroAbierto) {
            avisar("Casillero vacio");
            return;
        }
        if (recibir(List.of("herramienta_laboratorio", "bebida_energetica"))) {   // RN-12: una sola vez
            casilleroAbierto = true;
            avisar("Casillero abierto");
        }
    }

    /** rfao6: si no cabe todo, no entra nada. */
    private boolean recibir(List<String> ids) {
        long libres = slots.stream().filter(s -> s == null).count();
        long necesarios = ids.stream().filter(id -> indiceApilable(id) < 0).distinct().count();
        if (necesarios > libres) {
            avisar("Inventario lleno");
            return false;
        }
        for (String id : ids) {
            int i = indiceApilable(id);
            if (i < 0) {
                i = slots.indexOf(null);
                slots.set(i, id);
            }
            cantidades[i]++;
            bus.publicar(new EventoJuego(TipoEvento.OBJETO_OBTENIDO, id));
            avisar("Obtuviste " + id);
        }
        return true;
    }

    /** RN-34: solo los consumibles se apilan (hasta 10). */
    private int indiceApilable(String id) {
        if (!esConsumible(id)) {
            return -1;
        }
        for (int i = 0; i < CAPACIDAD; i++) {
            if (id.equals(slots.get(i)) && cantidades[i] < 10) {
                return i;
            }
        }
        return -1;
    }

    private static boolean esConsumible(String id) {
        return id.equals("bebida_energetica") || id.equals("cafe_politico");
    }

    private void usarSeleccionado() {
        String id = slots.get(seleccionado);
        if (id == null) {
            avisar("No hay objeto seleccionado");
        } else if (id.equals("bebida_energetica") && salud < saludMaxima) {   // +20 salud (C.2, rfa6)
            salud = Math.min(saludMaxima, salud + 20);
            quitarUnidad();
            avisar("Recuperaste salud");
        } else if (id.equals("cafe_politico") && mana < manaMaximo) {         // +10 maná (C.2, rfa10)
            mana = Math.min(manaMaximo, mana + 10);
            quitarUnidad();
            avisar("Recuperaste mana");
        } else if (id.equals("herramienta_laboratorio") && golpesBarricada > 0 && cerca(barricada, DISTANCIA_INTERACCION)) {
            golpesBarricada = 0;                                               // RN-09, se conserva (RN-36)
            avisar("Barricada rota con la herramienta");
            bus.publicar(new EventoJuego(TipoEvento.DESAFIO_SALA_SUPERADO, "barricada_patio"));
        } else {
            avisar("No se puede usar aqui");
        }
    }

    private void descartarSeleccionado() {
        if (slots.get(seleccionado) != null) {
            avisar("Descartaste " + slots.get(seleccionado));
            slots.set(seleccionado, null);
            cantidades[seleccionado] = 0;
        }
    }

    private void quitarUnidad() {
        if (--cantidades[seleccionado] == 0) {
            slots.set(seleccionado, null);
        }
    }

    /** Carrera veloz: 6 de maná, 3 s, recarga 5 s (Anexo A.3). */
    private void activarCarreraVeloz() {
        if (recargaCarrera == 0 && mana >= 6) {
            mana -= 6;
            carreraVeloz = 3f;
            recargaCarrera = 5f;
            avisar("Carrera veloz");
        } else {
            avisar("Habilidad no disponible");
        }
    }

    /** Regeneración de maná: 2 de maná, 5 s, recarga 15 s (Anexo A.3). */
    private void activarRegeneracion() {
        if (recargaRegeneracion == 0 && mana >= 2) {
            mana -= 2;
            regeneracion = 5f;
            acumuladoRegeneracion = 0;
            recargaRegeneracion = 15f;
            avisar("Regeneracion de mana");
        } else {
            avisar("Habilidad no disponible");
        }
    }

    /** RN-25: 0,6 s de invulnerabilidad tras un daño válido. */
    private void recibirDanio(int danio) {
        if (invulnerable > 0) {
            return;
        }
        salud = Math.max(0, salud - danio);
        invulnerable = INVULNERABLE;
        if (salud == 0) {
            bus.publicar(new EventoJuego(TipoEvento.PERSONAJE_DERROTADO, NOMBRE.toLowerCase()));
            avisar("Derrota");
            reaparecer();
        }
    }

    /** RN-41: vuelve al inicio con salud y maná completos; se conserva el inventario. */
    private void reaparecer() {
        jugador.set(puntoInicio);
        salud = saludMaxima;
        mana = manaMaximo;
        invulnerable = 0;
        for (EnemigoPrototipo enemigo : enemigos) {
            if (!enemigo.estaDerrotado()) {
                enemigo.reiniciar();
            }
        }
    }

    private boolean chocaConSolido(Rectangle area) {
        for (Rectangle muro : muros) {
            if (muro.overlaps(area)) {
                return true;
            }
        }
        return area.overlaps(casillero) || golpesBarricada > 0 && area.overlaps(barricada);
    }

    private boolean cerca(Rectangle elemento, float distancia) {
        Rectangle ampliada = new Rectangle(elemento.x - distancia, elemento.y - distancia,
                elemento.width + 2 * distancia, elemento.height + 2 * distancia);
        return ampliada.overlaps(areaJugador());
    }

    private void avisar(String texto) {
        mensaje = texto;
        tiempoMensaje = 2.5f;
    }

    private Vector2 centroJugador() {
        return new Vector2(jugador.x + TAMANIO_JUGADOR / 2, jugador.y + TAMANIO_JUGADOR / 2);
    }

    // ------------------------------------------------------------------ lectura para la pantalla

    public Rectangle areaJugador() { return new Rectangle(jugador.x, jugador.y, TAMANIO_JUGADOR, TAMANIO_JUGADOR); }
    public float porcentajeSalud() { return salud / (float) saludMaxima; }
    public float porcentajeMana() { return mana / (float) manaMaximo; }
    public String textoVitales() { return "Salud " + salud + "/" + saludMaxima + "   Mana " + mana + "/" + manaMaximo; }
    public boolean parpadea() { return invulnerable > 0; }
    public boolean estaAtacando() { return relojAtaque > 0; }
    public boolean enCarrera() { return carreraVeloz > 0; }
    public boolean estaEnPausa() { return enPausa; }
    public List<Rectangle> muros() { return muros; }
    public List<EnemigoPrototipo> enemigos() { return enemigos; }
    public Rectangle casillero() { return casillero; }
    public boolean casilleroAbierto() { return casilleroAbierto; }
    public Rectangle barricada() { return barricada; }
    public int golpesBarricada() { return golpesBarricada; }
    public Rectangle salida() { return salida; }
    public String objetoEn(int i) { return slots.get(i); }
    public int cantidadEn(int i) { return cantidades[i]; }
    public int seleccionado() { return seleccionado; }
    public TableroMisionesPrototipo misiones() { return misiones; }
    public String mensaje() { return tiempoMensaje > 0 ? mensaje : ""; }
    public String nombreJugador() { return NOMBRE; }
}
