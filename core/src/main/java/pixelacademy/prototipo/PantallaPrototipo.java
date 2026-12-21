package pixelacademy.prototipo;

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
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.Map;

import pixelacademy.nucleo.AccionJugador;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.MapaControles;

/**
 * Pantalla del prototipo MVP. En LibGDX una "pantalla" (Screen) tiene
 * render(delta), que se llama unas 60 veces por segundo: ahí se lee el
 * teclado, se actualiza la lógica y se dibuja todo de nuevo.
 *
 * <p>Dibuja con figuras simples (ShapeRenderer) para no depender de imágenes
 * todavía; cuando el equipo tenga sprites se cambian aquí sin tocar la lógica.</p>
 */
public final class PantallaPrototipo extends ScreenAdapter {
    private static final Color FONDO = Color.valueOf("3b6e3b");
    private static final Color MURO = Color.valueOf("5a5f6b");
    private static final Color JUGADOR = Color.valueOf("3d7dd8");
    private static final Color RIVAL = Color.valueOf("d84a3d");
    private static final Color AYUDANTE = Color.valueOf("b0459e");
    private static final Color CASILLERO = Color.valueOf("9a6a3a");
    private static final Color BARRICADA = Color.valueOf("e09a2e");
    private static final Color PANEL = new Color(0, 0, 0, 0.55f);

    private final PrototipoNivel nivel = new PrototipoNivel(new BusEventos());
    private final OrthographicCamera camara = new OrthographicCamera();
    private final Viewport vista = new FitViewport(PrototipoNivel.ANCHO, PrototipoNivel.ALTO, camara);
    private final ShapeRenderer figuras = new ShapeRenderer();
    private final SpriteBatch lote = new SpriteBatch();
    private final BitmapFont fuente = new BitmapFont();
    private final GlyphLayout medida = new GlyphLayout();
    private boolean misionesVisibles = true;

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int tecla) {
                MapaControles.accionPara(tecla).ifPresent(accion -> {
                    if (accion == AccionJugador.PLEGAR_MISIONES) {
                        misionesVisibles = !misionesVisibles;   // sin pausar (ERS 3.1.4)
                    } else if (!accion.esMovimiento()) {
                        nivel.ejecutar(accion);
                    }
                });
                return true;
            }

            @Override
            public boolean touchDown(int x, int y, int puntero, int boton) {
                if (boton == Input.Buttons.LEFT) {
                    nivel.ejecutar(AccionJugador.ATACAR);       // clic izquierdo = ataque básico
                }
                return true;
            }

            @Override
            public boolean scrolled(float dx, float dy) {
                nivel.seleccionarSlot(nivel.seleccionado() + (int) Math.signum(dy));   // rueda = elegir espacio
                return true;
            }
        });
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, 1 / 30f);   // evita saltos si la ventana se congela
        leerMovimiento(delta);
        nivel.actualizar(delta);

        ScreenUtils.clear(0.08f, 0.08f, 0.1f, 1);
        vista.apply();
        figuras.setProjectionMatrix(camara.combined);
        lote.setProjectionMatrix(camara.combined);
        dibujarMundo();
        dibujarHud();
    }

    /** Las teclas de movimiento se consultan cada fotograma para que el paso sea continuo. */
    private void leerMovimiento(float delta) {
        for (Map.Entry<Integer, AccionJugador> e : MapaControles.tabla().entrySet()) {
            if (e.getValue().esMovimiento() && Gdx.input.isKeyPressed(e.getKey())) {
                nivel.mover(e.getValue().direccion(), delta);
            }
        }
    }

    private void dibujarMundo() {
        figuras.begin(ShapeType.Filled);
        figuras.setColor(FONDO);
        figuras.rect(0, 0, PrototipoNivel.ANCHO, PrototipoNivel.ALTO);
        figuras.setColor(Color.valueOf("4a4a55"));
        rect(nivel.salida());
        figuras.setColor(MURO);
        nivel.muros().forEach(this::rect);
        figuras.setColor(nivel.casilleroAbierto() ? CASILLERO.cpy().mul(0.6f, 0.6f, 0.6f, 1) : CASILLERO);
        rect(nivel.casillero());
        if (nivel.golpesBarricada() > 0) {
            figuras.setColor(BARRICADA);
            rect(nivel.barricada());
        }
        for (EnemigoPrototipo enemigo : nivel.enemigos()) {
            if (enemigo.estado() == EnemigoPrototipo.Estado.DERROTADO) {
                continue;
            }
            Rectangle a = enemigo.area();
            figuras.setColor(enemigo.id().equals("estudiante_rival") ? RIVAL : AYUDANTE);
            rect(a);
            barra(a.x, a.y + a.height + 4, a.width, 4, enemigo.porcentajeSalud(), Color.RED);
        }
        Rectangle j = nivel.areaJugador();
        if (nivel.estaAtacando()) {
            figuras.setColor(1, 1, 1, 0.35f);
            figuras.circle(j.x + j.width / 2, j.y + j.height / 2, PrototipoNivel.ALCANCE_ATAQUE + 13);
        }
        boolean visible = !nivel.parpadea() || (System.currentTimeMillis() / 80) % 2 == 0;
        if (visible) {
            figuras.setColor(nivel.enCarrera() ? Color.CYAN : JUGADOR);
            rect(j);
        }
        figuras.end();

        lote.begin();
        fuente.setColor(Color.WHITE);
        fuente.draw(lote, nivel.nombreJugador(), j.x - 6, j.y + j.height + 16);
        fuente.draw(lote, "Casillero", nivel.casillero().x - 12, nivel.casillero().y - 4);
        if (nivel.golpesBarricada() > 0) {
            fuente.draw(lote, "Barricada", nivel.barricada().x - 22, nivel.barricada().y - 4);
        }
        fuente.draw(lote, "Pasillo", nivel.salida().x - 4, nivel.salida().y + nivel.salida().height + 16);
        lote.end();
    }

    private void dibujarHud() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        figuras.begin(ShapeType.Filled);
        // Vitales (Personajes)
        figuras.setColor(PANEL);
        figuras.rect(20, 478, 230, 46);
        barra(28, 506, 214, 10, nivel.porcentajeSalud(), Color.valueOf("e04848"));
        barra(28, 488, 214, 10, nivel.porcentajeMana(), Color.valueOf("4878e0"));
        // Ventana de misiones (Misiones), esquina superior, <= 20 % del área (RN-20)
        if (misionesVisibles) {
            figuras.setColor(PANEL);
            figuras.rect(PrototipoNivel.ANCHO - 330, 440, 314, 84);
        }
        // Barra de inventario de 8 espacios (Inventario)
        float x0 = PrototipoNivel.ANCHO / 2 - 8 * 46 / 2f;
        for (int i = 0; i < 8; i++) {
            figuras.setColor(i == nivel.seleccionado() ? Color.GOLD : PANEL);
            figuras.rect(x0 + i * 46 - 2, 18, 44, 44);
            figuras.setColor(0.15f, 0.15f, 0.18f, 1);
            figuras.rect(x0 + i * 46, 20, 40, 40);
            String id = nivel.objetoEn(i);
            if (id != null) {
                figuras.setColor(colorObjeto(id));
                figuras.rect(x0 + i * 46 + 10, 30, 20, 20);
            }
        }
        figuras.end();

        lote.begin();
        fuente.setColor(Color.WHITE);
        fuente.draw(lote, nivel.textoVitales(), 28, 476);
        if (misionesVisibles) {
            fuente.setColor(Color.GOLD);
            fuente.draw(lote, "Misiones  (M para plegar)", PrototipoNivel.ANCHO - 320, 518);
            float y = 498;
            for (MisionPrototipo m : nivel.misiones().misiones()) {
                fuente.setColor(m.estaCompleta() ? Color.valueOf("6fe06f") : Color.LIGHT_GRAY);
                fuente.draw(lote, m.texto(), PrototipoNivel.ANCHO - 320, y);
                y -= 18;
            }
        }
        fuente.setColor(Color.WHITE);
        float x0t = PrototipoNivel.ANCHO / 2 - 8 * 46 / 2f;
        for (int i = 0; i < 8; i++) {
            if (nivel.cantidadEn(i) > 1) {
                fuente.draw(lote, "x" + nivel.cantidadEn(i), x0t + i * 46 + 22, 34);
            }
        }
        String id = nivel.objetoEn(nivel.seleccionado());
        fuente.draw(lote, id == null ? "(espacio vacio)" : id, x0t, 80);
        centrado(nivel.mensaje(), 140, Color.WHITE);
        if (nivel.estaEnPausa()) {
            centrado("PAUSA  (Esc para continuar)", PrototipoNivel.ALTO / 2, Color.GOLD);
        }
        fuente.setColor(Color.LIGHT_GRAY);
        fuente.draw(lote, "WASD mover | K/clic atacar | E interactuar | Q usar | X descartar | rueda elegir | 2-3 habilidades | Esc pausa",
                20, 100);
        lote.end();
    }

    private static Color colorObjeto(String id) {
        return switch (id) {
            case "bebida_energetica" -> Color.valueOf("f0d040");
            case "cafe_politico" -> Color.valueOf("8a5a2a");
            case "herramienta_laboratorio" -> Color.valueOf("a0e0ff");
            default -> Color.WHITE;
        };
    }

    private void centrado(String texto, float y, Color color) {
        if (texto.isEmpty()) {
            return;
        }
        medida.setText(fuente, texto);
        fuente.setColor(color);
        fuente.draw(lote, texto, (PrototipoNivel.ANCHO - medida.width) / 2, y);
    }

    private void rect(Rectangle r) {
        figuras.rect(r.x, r.y, r.width, r.height);
    }

    private void barra(float x, float y, float ancho, float alto, float porcentaje, Color color) {
        figuras.setColor(0.1f, 0.1f, 0.1f, 1);
        figuras.rect(x, y, ancho, alto);
        figuras.setColor(color);
        figuras.rect(x, y, ancho * porcentaje, alto);
    }

    @Override
    public void resize(int ancho, int alto) {
        vista.update(ancho, alto, true);
    }

    @Override
    public void dispose() {
        figuras.dispose();
        lote.dispose();
        fuente.dispose();
    }
}
