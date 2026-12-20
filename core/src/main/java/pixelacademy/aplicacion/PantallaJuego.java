package pixelacademy.aplicacion;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.List;
import java.util.Map;

import pixelacademy.combate.Enemigo;
import pixelacademy.inventario.VistaInventario;
import pixelacademy.mundo.Barricada;
import pixelacademy.mundo.Casillero;
import pixelacademy.mundo.ElementoEscenario;
import pixelacademy.mundo.Escenario;
import pixelacademy.mundo.Muro;
import pixelacademy.mundo.NPC;
import pixelacademy.mundo.ObjetoDesplazable;
import pixelacademy.mundo.ObstaculoPeligroso;
import pixelacademy.mundo.Puerta;
import pixelacademy.mundo.PuntoConexion;
import pixelacademy.nucleo.AccionJugador;
import pixelacademy.nucleo.Juego;
import pixelacademy.nucleo.Jugador;
import pixelacademy.nucleo.MapaControles;
import pixelacademy.personajes.Personaje;

/**
 * Pantalla de juego del MVP con las clases REALES de los cinco módulos.
 * Solo dibuja y traduce entrada: toda regla vive en Juego y en los módulos.
 *
 * <p>Es la única clase que lee datos con get, y solo para dibujar (regla 5).
 * El inventario se dibuja pidiéndole que se muestre en una VistaInventario.</p>
 */
public final class PantallaJuego extends ScreenAdapter {
    static final float ANCHO = 800f;    // tamaño de los escenarios de Mundo (S7)
    static final float ALTO = 480f;
    private static final float HUD = 120f;   // franja inferior para la barra de inventario
    private static final float TAM_PERSONAJE = 22f;
    private static final float TAM_ENEMIGO = 24f;
    private static final Color PANEL = new Color(0, 0, 0, 0.6f);

    private final Game aplicacion;
    private final Juego juego;
    private final Jugador jugador;
    private final OrthographicCamera camara = new OrthographicCamera();
    private final Viewport vista = new FitViewport(ANCHO, ALTO + HUD, camara);
    private final ShapeRenderer figuras = new ShapeRenderer();
    private final SpriteBatch lote = new SpriteBatch();
    private final BitmapFont fuente = TemaVisual.crearFuente();
    private final GlyphLayout medida = new GlyphLayout();
    private final BarraInventario barra = new BarraInventario();
    private boolean misionesVisibles = true;
    private int espacioSeleccionado;
    private String aviso = "";
    private float tiempoAviso;

    public PantallaJuego(Juego juego, Jugador jugador) {
        this(null, juego, jugador);
    }

    public PantallaJuego(Game aplicacion, Juego juego, Jugador jugador) {
        this.aplicacion = aplicacion;
        this.juego = juego;
        this.jugador = jugador;
        camara.position.set(ANCHO / 2, (ALTO - HUD) / 2, 0);   // el mapa arriba, el HUD abajo
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int tecla) {
                if (tecla == Input.Keys.C && aplicacion != null) {
                    aplicacion.setScreen(new PantallaCreadorPersonaje(aplicacion, juego, jugador));
                    return true;
                }
                AccionJugador accion = MapaControles.accionPara(tecla).orElse(null);
                if (accion == AccionJugador.PLEGAR_MISIONES) {
                    misionesVisibles = !misionesVisibles;
                } else if (accion != null && !accion.esMovimiento()) {
                    jugador.procesarEntrada(tecla);
                }
                return accion != null;
            }

            @Override
            public boolean touchDown(int x, int y, int puntero, int boton) {
                if (boton == Input.Buttons.LEFT) {
                    juego.ejecutarAccion(AccionJugador.ATACAR);
                }
                return true;
            }

            @Override
            public boolean scrolled(float dx, float dy) {
                espacioSeleccionado = Math.floorMod(espacioSeleccionado + (int) Math.signum(dy), 8);
                juego.seleccionarObjeto(espacioSeleccionado);
                return true;
            }
        });
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, 1 / 30f);
        for (Map.Entry<Integer, AccionJugador> e : MapaControles.tabla().entrySet()) {
            if (e.getValue().esMovimiento() && Gdx.input.isKeyPressed(e.getKey())) {
                jugador.procesarEntrada(e.getKey());   // Juego lo aplica en actualizar(delta)
            }
        }
        juego.actualizar(delta);
        juego.tomarNotificaciones().forEach(this::avisar);
        tiempoAviso = Math.max(0, tiempoAviso - delta);

        ScreenUtils.clear(0.07f, 0.07f, 0.09f, 1);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        vista.apply();
        figuras.setProjectionMatrix(camara.combined);
        lote.setProjectionMatrix(camara.combined);
        Personaje personaje = juego.getPersonajeActivo();
        if (personaje == null || juego.getNivelActual() == null) {
            return;
        }
        Escenario escenario = juego.getNivelActual().getEscenarioActual();
        dibujarEscenario(escenario, personaje);
        dibujarHud(escenario, personaje);
    }

    private void dibujarEscenario(Escenario escenario, Personaje personaje) {
        figuras.begin(ShapeType.Filled);
        figuras.setColor(Color.valueOf("2E5A36"));
        figuras.rect(0, 0, escenario.getAncho(), escenario.getAlto());
        // Cuadrícula sutil de baldosas para dar textura al suelo
        figuras.setColor(0f, 0f, 0f, 0.08f);
        for (float gx = 0; gx < escenario.getAncho(); gx += 40f) {
            figuras.rect(gx, 0, 1f, escenario.getAlto());
        }
        for (float gy = 0; gy < escenario.getAlto(); gy += 40f) {
            figuras.rect(0, gy, escenario.getAncho(), 1f);
        }
        figuras.setColor(Color.valueOf("8fd0ff"));
        for (PuntoConexion punto : escenario.getPuntosConexion()) {
            Vector2 p = punto.getPosicion();
            figuras.circle(p.x, p.y, 10);
        }
        for (ElementoEscenario e : escenario.getElementos()) {
            Color color = colorDe(e);
            if (color == null) {
                continue;
            }
            figuras.setColor(0f, 0f, 0f, 0.25f);
            figuras.rect(e.getPosicion().x + 2, e.getPosicion().y - 3, e.getAncho(), e.getAlto());
            figuras.setColor(color);
            figuras.rect(e.getPosicion().x, e.getPosicion().y, e.getAncho(), e.getAlto());
        }
        for (Enemigo enemigo : escenario.getEnemigos()) {
            if (!enemigo.verificarVida()) {
                continue;
            }
            Vector2 p = enemigo.getPosicion();
            figuras.setColor(0f, 0f, 0f, 0.35f);
            figuras.ellipse(p.x - TAM_ENEMIGO / 2, p.y - TAM_ENEMIGO / 2 - 4, TAM_ENEMIGO, 8);
            figuras.setColor(Color.valueOf("d84a3d"));
            figuras.rect(p.x - TAM_ENEMIGO / 2, p.y - TAM_ENEMIGO / 2, TAM_ENEMIGO, TAM_ENEMIGO);
            barraVida(p.x - TAM_ENEMIGO / 2, p.y + TAM_ENEMIGO / 2 + 3, TAM_ENEMIGO,
                    enemigo.getSaludActual() / (float) enemigo.getSaludMaxima(), Color.RED);
        }
        Vector2 p = personaje.getPosicion();
        figuras.setColor(0f, 0f, 0f, 0.38f);
        figuras.ellipse(p.x - 13f, p.y - 14f, 26f, 9f);
        float saltoY = personaje.estaEnElAire() ? 10f : 0f;
        RenderizadorAvatar.dibujarPersonaje(figuras, personaje.getApariencia(), p.x, p.y - 10f + saltoY, 0.44f, true);
        figuras.end();

        lote.begin();
        fuente.setColor(Color.WHITE);
        fuente.draw(lote, personaje.getNombre(), p.x - 18, p.y + TAM_PERSONAJE + 6);
        for (Enemigo enemigo : escenario.getEnemigos()) {
            if (enemigo.verificarVida()) {
                Vector2 q = enemigo.getPosicion();
                fuente.draw(lote, enemigo.getNombre(), q.x - 30, q.y + TAM_ENEMIGO + 10);
            }
        }
        for (ElementoEscenario e : escenario.getElementos()) {
            if (e instanceof Casillero || e instanceof NPC || e instanceof Puerta || e instanceof Barricada) {
                fuente.draw(lote, nombreDe(e), e.getPosicion().x - 4, e.getPosicion().y - 4);
            }
        }
        lote.end();
    }

    /** Colores provisionales hasta que haya sprites. null = no se dibuja (barricada rota, puerta abierta). */
    private static Color colorDe(ElementoEscenario e) {
        Vector2 centro = new Vector2(e.getPosicion().x + e.getAncho() / 2, e.getPosicion().y + e.getAlto() / 2);
        if (e instanceof Muro) return Color.valueOf("5a5f6b");
        if (e instanceof Barricada) return e.bloqueaPaso(centro) ? Color.valueOf("e09a2e") : null;
        if (e instanceof Puerta) return e.bloqueaPaso(centro) ? Color.valueOf("7a4a2a") : Color.valueOf("7a4a2a").cpy().mul(1, 1, 1, 0.3f);
        if (e instanceof Casillero) return Color.valueOf("9a6a3a");
        if (e instanceof NPC) return Color.valueOf("e0d060");
        if (e instanceof ObjetoDesplazable) return Color.valueOf("b08850");
        if (e instanceof ObstaculoPeligroso) return Color.valueOf("c03070");
        return Color.LIGHT_GRAY;
    }

    private static String nombreDe(ElementoEscenario e) {
        if (e instanceof Casillero) return "Casillero";
        if (e instanceof NPC) return "NPC (E)";
        if (e instanceof Puerta) return "Puerta";
        return "Barricada";
    }

    private void dibujarHud(Escenario escenario, Personaje personaje) {
        barra.limpiar();
        personaje.mostrarInventarioEn(barra);
        if (barra.mensaje != null) {
            avisar(barra.mensaje);
        }
        String mensajeJuego = juego.consultarMensaje();

        Gdx.gl.glEnable(GL20.GL_BLEND);   // SpriteBatch.end() lo apaga
        figuras.begin(ShapeType.Filled);
        TemaVisual.dibujarCaja(figuras, 0, -HUD, ANCHO, HUD, TemaVisual.FONDO_OSCURO, TemaVisual.BORDE_SUTIL);
        TemaVisual.dibujarCaja(figuras, 8, ALTO - 46, 220, 38, TemaVisual.PANEL_FONDO, TemaVisual.BORDE_SUTIL);
        barraVida(16, ALTO - 22, 204, personaje.getSaludActual() / (float) personaje.getSaludMaxima(), TemaVisual.SALUD_COLOR);
        barraVida(16, ALTO - 38, 204, personaje.getManaActual() / (float) personaje.getManaMaximo(), TemaVisual.MANA_COLOR);
        if (misionesVisibles) {
            TemaVisual.dibujarCaja(figuras, ANCHO - 300, ALTO - 96, 292, 88, TemaVisual.PANEL_FONDO, TemaVisual.BORDE_SUTIL);   // <= 20 % del área (RN-20)
        }
        float x0 = ANCHO / 2 - 8 * 46 / 2f;
        for (int i = 0; i < 8; i++) {
            Color borde = barra.seleccionado[i] ? TemaVisual.DORADO : (barra.equipado[i] ? Color.CYAN : TemaVisual.BORDE_SUTIL);
            TemaVisual.dibujarCaja(figuras, x0 + i * 46 - 2, -HUD + 14, 44, 44, TemaVisual.PANEL_INTERIOR, borde);
        }
        figuras.end();

        lote.begin();
        fuente.setColor(Color.WHITE);
        fuente.draw(lote, "Salud " + personaje.getSaludActual() + "/" + personaje.getSaludMaxima()
                + "   Mana " + personaje.getManaActual() + "/" + personaje.getManaMaximo(), 14, ALTO - 50);
        fuente.setColor(Color.LIGHT_GRAY);
        fuente.draw(lote, juego.getNivelActual().getNombre() + " - " + escenario.getNombre(), 14, ALTO - 68);
        if (misionesVisibles) {
            fuente.setColor(Color.GOLD);
            fuente.draw(lote, "Misiones (M)", ANCHO - 292, ALTO - 14);
            float y = ALTO - 32;
            for (String linea : primeras(juego.describirMisiones(), 4)) {
                fuente.setColor(Color.LIGHT_GRAY);
                fuente.draw(lote, recortar(linea, 40), ANCHO - 292, y);
                y -= 17;
            }
        }
        for (int i = 0; i < 8; i++) {
            if (barra.nombres[i] != null) {
                fuente.setColor(Color.WHITE);
                fuente.draw(lote, recortar(barra.nombres[i], 6), x0 + i * 46 + 1, -HUD + 44);
                if (barra.cantidades[i] > 1) {
                    fuente.draw(lote, "x" + barra.cantidades[i], x0 + i * 46 + 20, -HUD + 28);
                }
            }
        }
        fuente.setColor(Color.LIGHT_GRAY);
        fuente.draw(lote, barra.detalle, x0, -HUD + 80);
        fuente.draw(lote, "WASD mover | K/clic atacar | E interactuar | Q usar | X descartar | 1-3 hab | C creador | Esc pausa",
                8, -HUD + 104);
        if (!mensajeJuego.isEmpty()) {
            centrado(mensajeJuego, ALTO / 2 + 60, Color.GOLD);
        }
        if (tiempoAviso > 0) {
            centrado(aviso, 40, Color.WHITE);
        }
        if (juego.estaEnPausa()) {
            centrado("PAUSA  (Esc para continuar)", ALTO / 2, Color.GOLD);
        }
        lote.end();
    }

    private void avisar(String texto) {
        aviso = texto;
        tiempoAviso = 2.5f;
    }

    private static List<String> primeras(List<String> lista, int n) {
        return lista.size() <= n ? lista : lista.subList(0, n);
    }

    private static String recortar(String texto, int max) {
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + ".";
    }

    private void centrado(String texto, float y, Color color) {
        medida.setText(fuente, texto);
        fuente.setColor(color);
        fuente.draw(lote, texto, (ANCHO - medida.width) / 2, y);
    }

    private void barraVida(float x, float y, float ancho, float porcentaje, Color color) {
        figuras.setColor(0.1f, 0.1f, 0.1f, 1);
        figuras.rect(x, y, ancho, 8);
        figuras.setColor(color);
        figuras.rect(x, y, ancho * Math.max(0, Math.min(1, porcentaje)), 8);
    }

    @Override
    public void resize(int ancho, int alto) {
        vista.update(ancho, alto, false);
    }

    @Override
    public void dispose() {
        figuras.dispose();
        lote.dispose();
        fuente.dispose();
    }

    /** El Inventario se "pinta" aquí (contrato v4): la pantalla no lee sus slots. */
    private static final class BarraInventario implements VistaInventario {
        final String[] nombres = new String[8];
        final int[] cantidades = new int[8];
        final boolean[] seleccionado = new boolean[8];
        final boolean[] equipado = new boolean[8];
        String detalle = "";
        String mensaje;

        void limpiar() {
            detalle = "";
            mensaje = null;
        }

        @Override
        public void mostrarEspacio(int i, String id, String nombre, int cantidad, boolean sel, boolean eq) {
            nombres[i] = nombre;
            cantidades[i] = cantidad;
            seleccionado[i] = sel;
            equipado[i] = eq;
        }

        @Override
        public void mostrarEspacioVacio(int i) {
            nombres[i] = null;
            cantidades[i] = 0;
            seleccionado[i] = false;
            equipado[i] = false;
        }

        @Override
        public void mostrarDetalle(String nombre, String tipo, String funcion) {
            detalle = nombre + " (" + tipo + "): " + funcion;
        }

        @Override
        public void mostrarMensaje(String m) {
            mensaje = m;
        }
    }
}
