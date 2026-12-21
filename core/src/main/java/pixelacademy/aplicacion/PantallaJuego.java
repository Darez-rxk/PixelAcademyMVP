package pixelacademy.aplicacion;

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
import pixelacademy.mundo.ELEMENTOColision;
import pixelacademy.mundo.ELEMENTOInteractivo;
import pixelacademy.mundo.ELEMENTOPeligroso;
import pixelacademy.mundo.Escenarios;
import pixelacademy.mundo.Muro;
import pixelacademy.mundo.NPC;
import pixelacademy.mundo.ObjetoDesplazable;
import pixelacademy.mundo.Puerta;
import pixelacademy.mundo.PuntosConexion;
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

    private final Juego juego;
    private final Jugador jugador;
    private final OrthographicCamera camara = new OrthographicCamera();
    private final Viewport vista = new FitViewport(ANCHO, ALTO + HUD, camara);
    private final ShapeRenderer figuras = new ShapeRenderer();
    private final SpriteBatch lote = new SpriteBatch();
    private final BitmapFont fuente = new BitmapFont();
    private final GlyphLayout medida = new GlyphLayout();
    private final BarraInventario barra = new BarraInventario();
    private boolean misionesVisibles = true;
    private int espacioSeleccionado;
    private String aviso = "";
    private float tiempoAviso;

    public PantallaJuego(Juego juego, Jugador jugador) {
        this.juego = juego;
        this.jugador = jugador;
        camara.position.set(ANCHO / 2, (ALTO - HUD) / 2, 0);   // el mapa arriba, el HUD abajo
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int tecla) {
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
        Escenarios escenario = juego.getNivelActual().getEscenarioActual();
        dibujarEscenario(escenario, personaje);
        dibujarHud(escenario, personaje);
    }

    private void dibujarEscenario(Escenarios escenario, Personaje personaje) {
        figuras.begin(ShapeType.Filled);
        figuras.setColor(Color.valueOf("3b6e3b"));
        figuras.rect(0, 0, escenario.getAncho(), escenario.getAlto());
        figuras.setColor(Color.valueOf("8fd0ff"));
        for (PuntosConexion punto : juego.getNivelActual().getControladorEscenarios().getPuntosConexion()) {
            Vector2 p = punto.getPosicion();
            figuras.circle(p.x, p.y, 10);
        }
        for (ELEMENTOPeligroso e : escenario.getPeligrosos()) {
            figuras.setColor(Color.valueOf("c03070"));
            figuras.rect(e.getPosicion().x, e.getPosicion().y, e.getAncho(), e.getAlto());
        }
        for (ELEMENTOColision e : escenario.getColisiones()) {
            Color color = colorDe(e);
            if (color != null) {
                figuras.setColor(color);
                figuras.rect(e.getPosicion().x, e.getPosicion().y, e.getAncho(), e.getAlto());
            }
        }
        for (ELEMENTOInteractivo e : escenario.getInteractivos()) {
            figuras.setColor(colorDe(e));
            figuras.rect(e.getPosicion().x, e.getPosicion().y, e.getAncho(), e.getAlto());
        }
        for (Enemigo enemigo : escenario.getEnemigos()) {
            if (!enemigo.verificarVida()) {
                continue;
            }
            Vector2 p = enemigo.getPosicion();
            figuras.setColor(Color.valueOf("d84a3d"));
            figuras.rect(p.x - TAM_ENEMIGO / 2, p.y - TAM_ENEMIGO / 2, TAM_ENEMIGO, TAM_ENEMIGO);
            barraVida(p.x - TAM_ENEMIGO / 2, p.y + TAM_ENEMIGO / 2 + 3, TAM_ENEMIGO,
                    enemigo.getSaludActual() / (float) enemigo.getSaludMaxima(), Color.RED);
        }
        Vector2 p = personaje.getPosicion();
        figuras.setColor(personaje.verificarVida() ? Color.valueOf("3d7dd8") : Color.GRAY);
        figuras.rect(p.x - TAM_PERSONAJE / 2, p.y - TAM_PERSONAJE / 2, TAM_PERSONAJE, TAM_PERSONAJE);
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
        for (ELEMENTOInteractivo e : escenario.getInteractivos()) {
            fuente.draw(lote, nombreDe(e), e.getPosicion().x - 4, e.getPosicion().y - 4);
        }
        for (ELEMENTOColision e : escenario.getColisiones()) {
            if (e instanceof Barricada b && !b.estaRota()) {
                fuente.draw(lote, "Barricada", e.getPosicion().x - 4, e.getPosicion().y - 4);
            }
        }
        lote.end();
    }

    /** Colores provisionales hasta que haya sprites. null = no se dibuja (barricada rota). */
    private static Color colorDe(ELEMENTOColision e) {
        if (e instanceof Muro) return Color.valueOf("5a5f6b");
        if (e instanceof Barricada b) return b.estaRota() ? null : Color.valueOf("e09a2e");
        if (e instanceof ObjetoDesplazable) return Color.valueOf("b08850");
        return Color.LIGHT_GRAY;
    }

    /** Colores provisionales de los elementos interactivos (la puerta abierta se ve translúcida). */
    private static Color colorDe(ELEMENTOInteractivo e) {
        if (e instanceof Puerta p) return p.verificarCondicion() ? Color.valueOf("7a4a2a").cpy().mul(1, 1, 1, 0.3f) : Color.valueOf("7a4a2a");
        if (e instanceof Casillero) return Color.valueOf("9a6a3a");
        if (e instanceof NPC) return Color.valueOf("e0d060");
        return Color.LIGHT_GRAY;
    }

    private static String nombreDe(ELEMENTOInteractivo e) {
        if (e instanceof Casillero) return "Casillero";
        if (e instanceof NPC) return "NPC (E)";
        if (e instanceof Puerta) return "Puerta";
        return e.getId();
    }

    private void dibujarHud(Escenarios escenario, Personaje personaje) {
        barra.limpiar();
        personaje.mostrarInventarioEn(barra);
        if (barra.mensaje != null) {
            avisar(barra.mensaje);
        }
        String mensajeJuego = juego.consultarMensaje();

        Gdx.gl.glEnable(GL20.GL_BLEND);   // SpriteBatch.end() lo apaga
        figuras.begin(ShapeType.Filled);
        figuras.setColor(0.12f, 0.12f, 0.15f, 1);
        figuras.rect(0, -HUD, ANCHO, HUD);
        figuras.setColor(PANEL);
        figuras.rect(8, ALTO - 46, 220, 38);
        barraVida(16, ALTO - 22, 204, personaje.getSaludActual() / (float) personaje.getSaludMaxima(), Color.valueOf("e04848"));
        barraVida(16, ALTO - 38, 204, personaje.getManaActual() / (float) personaje.getManaMaximo(), Color.valueOf("4878e0"));
        if (misionesVisibles) {
            figuras.setColor(PANEL);
            figuras.rect(ANCHO - 300, ALTO - 96, 292, 88);   // <= 20 % del área (RN-20)
        }
        float x0 = ANCHO / 2 - 8 * 46 / 2f;
        for (int i = 0; i < 8; i++) {
            figuras.setColor(barra.seleccionado[i] ? Color.GOLD : (barra.equipado[i] ? Color.CYAN : PANEL));
            figuras.rect(x0 + i * 46 - 2, -HUD + 14, 44, 44);
            figuras.setColor(0.2f, 0.2f, 0.24f, 1);
            figuras.rect(x0 + i * 46, -HUD + 16, 40, 40);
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
        fuente.draw(lote, "WASD mover | K/clic atacar | E interactuar | Q usar | X descartar | rueda elegir | 1-3 habilidades | Esc pausa",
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
