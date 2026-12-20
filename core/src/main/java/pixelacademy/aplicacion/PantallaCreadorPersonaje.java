package pixelacademy.aplicacion;

import java.util.ArrayList;
import java.util.List;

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
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import pixelacademy.nucleo.Juego;
import pixelacademy.nucleo.Jugador;
import pixelacademy.personajes.Apariencia;
import pixelacademy.personajes.CarreraVeloz;
import pixelacademy.personajes.DobleSalto;
import pixelacademy.personajes.GestorHabilidades;
import pixelacademy.personajes.Personaje;
import pixelacademy.personajes.RegeneracionMana;

/**
 * Pantalla del Módulo 1: Creador y Selector de Personajes.
 * Permite personalizar apariencia en vivo, elegir habilidades iniciales,
 * seleccionar personajes guardados e iniciar la partida.
 */
public final class PantallaCreadorPersonaje extends ScreenAdapter {
    private static final float ANCHO = 1280f;
    private static final float ALTO = 720f;

    private static final String[] CABELLOS = {"Castaño", "Dorado", "Negro", "Rojo"};
    private static final String[] OJOS = {"Esmeralda", "Azul", "Ámbar", "Oscuros"};
    private static final String[] PIELES = {"Cálida", "Clara", "Trigueña", "Morena"};
    private static final String[] VESTIMENTAS = {"Explorador", "Guardabosques", "Abrigo Invierno"};
    private static final String[] IDS_HABILIDADES = {DobleSalto.ID, CarreraVeloz.ID, RegeneracionMana.ID};
    private static final String[] NOMBRES_HABILIDADES = {"Doble Salto", "Carrera Veloz", "Regeneración de Maná"};

    private final Game aplicacion;
    private final Juego juego;
    private final Jugador jugador;

    private final OrthographicCamera camara = new OrthographicCamera();
    private final Viewport vista = new FitViewport(ANCHO, ALTO, camara);
    private final ShapeRenderer figuras = new ShapeRenderer();
    private final SpriteBatch lote = new SpriteBatch();
    private final BitmapFont fuente = TemaVisual.crearFuente();
    private final GlyphLayout medida = new GlyphLayout();
    private final Vector3 punteroMundo = new Vector3();

    // Estado de personalización actual
    private int idxCabello = 0;
    private int idxOjos = 0;
    private int idxPiel = 0;
    private int idxVestimenta = 0;
    private boolean conSombrero = true;
    private final boolean[] habilidadesEquipadas = {true, true, false};
    private StringBuilder nombreInput = new StringBuilder("KaiExplorador");
    private boolean campoNombreActivo = true;
    private String mensajeError = "";
    private float tiempo;

    // Personajes guardados / predefinidos
    private final List<PerfilGuardado> guardados = new ArrayList<>();
    private int indiceGuardadoSeleccionado = 0;

    // Áreas clicables
    private final Rectangle[] btnCabello = new Rectangle[4];
    private final Rectangle btnOjos = new Rectangle(42, 424, 168, 38);
    private final Rectangle btnPiel = new Rectangle(218, 424, 168, 38);
    private final Rectangle[] btnVestimenta = new Rectangle[4];
    private final Rectangle[] btnGuardado = new Rectangle[3];
    private final Rectangle[] btnHabilidad = new Rectangle[3];
    private final Rectangle btnAtras = new Rectangle(24, 22, 136, 46);
    private final Rectangle cajaNombre = new Rectangle(430, 22, 420, 46);
    private final Rectangle btnJugar = new Rectangle(1046, 22, 210, 46);

    public PantallaCreadorPersonaje(Game aplicacion, Juego juego, Jugador jugador) {
        this.aplicacion = aplicacion;
        this.juego = juego;
        this.jugador = jugador;
        camara.position.set(ANCHO / 2f, ALTO / 2f, 0);
        inicializarBotones();
        inicializarPerfiles();
    }

    private void inicializarBotones() {
        for (int i = 0; i < 4; i++) {
            btnCabello[i] = new Rectangle(42 + i * 87f, 520, 80, 34);
        }
        btnVestimenta[0] = new Rectangle(42, 316, 168, 40);
        btnVestimenta[1] = new Rectangle(218, 316, 168, 40);
        btnVestimenta[2] = new Rectangle(42, 266, 168, 40);
        btnVestimenta[3] = new Rectangle(218, 266, 168, 40);
        for (int i = 0; i < 3; i++) {
            btnGuardado[i] = new Rectangle(878, 492 - i * 102f, 360, 88);
            btnHabilidad[i] = new Rectangle(510 + i * 246f, 108, 232, 68);
        }
    }

    private void inicializarPerfiles() {
        guardados.add(new PerfilGuardado("KaiExplorador", "Facultad Nivel 1 · 3/3 Habilidades",
                4, 240, 180, 200, 45, 50, 0, 0, 0, 0, true, new boolean[]{true, true, true}));
        guardados.add(new PerfilGuardado("LyraBosques", "Bosque Antiguo · Arco ligero",
                2, 120, 130, 140, 30, 35, 3, 0, 1, 1, true, new boolean[]{true, false, true}));
        guardados.add(new PerfilGuardado("NikoPolar", "Abrigo de Invierno · Nuevo",
                1, 40, 100, 100, 20, 20, 1, 1, 1, 2, true, new boolean[]{false, true, false}));
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (button != Input.Buttons.LEFT) {
                    return false;
                }
                punteroMundo.set(screenX, screenY, 0);
                vista.unproject(punteroMundo);
                manejarClic(punteroMundo.x, punteroMundo.y);
                return true;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.ENTER) {
                    iniciarPartida();
                    return true;
                }
                if (campoNombreActivo && keycode == Input.Keys.BACKSPACE && nombreInput.length() > 0) {
                    nombreInput.deleteCharAt(nombreInput.length() - 1);
                    mensajeError = "";
                    return true;
                }
                return false;
            }

            @Override
            public boolean keyTyped(char character) {
                if (!campoNombreActivo) {
                    return false;
                }
                if (Character.isLetterOrDigit(character) && nombreInput.length() < 20) {
                    nombreInput.append(character);
                    mensajeError = "";
                    return true;
                }
                return false;
            }
        });
    }

    private void manejarClic(float x, float y) {
        campoNombreActivo = cajaNombre.contains(x, y);

        for (int i = 0; i < 4; i++) {
            if (btnCabello[i].contains(x, y)) {
                idxCabello = i;
                return;
            }
        }
        if (btnOjos.contains(x, y)) {
            idxOjos = (idxOjos + 1) % OJOS.length;
            return;
        }
        if (btnPiel.contains(x, y)) {
            idxPiel = (idxPiel + 1) % PIELES.length;
            return;
        }
        for (int i = 0; i < 3; i++) {
            if (btnVestimenta[i].contains(x, y)) {
                idxVestimenta = i;
                return;
            }
        }
        if (btnVestimenta[3].contains(x, y)) {
            conSombrero = !conSombrero;
            return;
        }
        for (int i = 0; i < guardados.size() && i < 3; i++) {
            if (btnGuardado[i].contains(x, y)) {
                aplicarPerfil(i);
                return;
            }
        }
        for (int i = 0; i < 3; i++) {
            if (btnHabilidad[i].contains(x, y)) {
                habilidadesEquipadas[i] = !habilidadesEquipadas[i];
                return;
            }
        }
        if (btnAtras.contains(x, y)) {
            indiceGuardadoSeleccionado = -1;
            idxCabello = 0;
            idxOjos = 0;
            idxPiel = 0;
            idxVestimenta = 0;
            conSombrero = true;
            nombreInput = new StringBuilder("Heroe01");
            mensajeError = "";
            return;
        }
        if (btnJugar.contains(x, y)) {
            iniciarPartida();
        }
    }

    private void aplicarPerfil(int indice) {
        indiceGuardadoSeleccionado = indice;
        PerfilGuardado p = guardados.get(indice);
        idxCabello = p.cabello;
        idxOjos = p.ojos;
        idxPiel = p.piel;
        idxVestimenta = p.vestimenta;
        conSombrero = p.sombrero;
        System.arraycopy(p.habilidades, 0, habilidadesEquipadas, 0, 3);
        nombreInput = new StringBuilder(p.nombre);
        mensajeError = "";
    }

    private void iniciarPartida() {
        String nombre = nombreInput.toString().trim();
        Apariencia apariencia = aparienciaActual();
        Personaje personaje = juego.getPersonajeActivo();
        if (personaje == null || !personaje.getNombre().equals(nombre)) {
            jugador.solicitarSeleccionarPersonaje(nombre);
            personaje = juego.getPersonajeActivo();
            if (personaje == null || !personaje.getNombre().equals(nombre)) {
                jugador.solicitarCrearPersonaje(nombre, apariencia);
                jugador.solicitarSeleccionarPersonaje(nombre);
                personaje = juego.getPersonajeActivo();
                if (personaje == null || !personaje.getNombre().equals(nombre)) {
                    mensajeError = juego.consultarMensaje();
                    return;
                }
            } else {
                personaje.personalizarApariencia(apariencia);
            }
        } else {
            personaje.personalizarApariencia(apariencia);
        }

        configurarHabilidades(personaje);
        jugador.solicitarIniciarNivel(1);
        aplicacion.setScreen(new PantallaJuego(aplicacion, juego, jugador));
    }

    private void configurarHabilidades(Personaje personaje) {
        GestorHabilidades gestor = personaje.getGestorHabilidades();
        gestor.desbloquear(new DobleSalto());
        gestor.desbloquear(new CarreraVeloz());
        gestor.desbloquear(new RegeneracionMana());
        for (int ranura = 1; ranura <= 3; ranura++) {
            gestor.desequipar(ranura);
        }
        int ranura = 1;
        for (int i = 0; i < 3; i++) {
            if (habilidadesEquipadas[i]) {
                personaje.equiparHabilidad(IDS_HABILIDADES[i], ranura++);
            }
        }
    }

    private Apariencia aparienciaActual() {
        return new Apariencia(CABELLOS[idxCabello], OJOS[idxOjos], PIELES[idxPiel], VESTIMENTAS[idxVestimenta]);
    }

    @Override
    public void render(float delta) {
        tiempo += delta;
        ScreenUtils.clear(TemaVisual.FONDO_OSCURO);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        vista.apply();
        figuras.setProjectionMatrix(camara.combined);
        lote.setProjectionMatrix(camara.combined);

        dibujarPanelesYBotones();
        dibujarTextos();
    }

    private void dibujarPanelesYBotones() {
        Apariencia actual = aparienciaActual();
        PerfilGuardado perfil = indiceGuardadoSeleccionado >= 0 ? guardados.get(indiceGuardadoSeleccionado) : null;

        figuras.begin(ShapeType.Filled);
        // Header
        TemaVisual.dibujarCaja(figuras, 24, 654, ANCHO - 48, 48, TemaVisual.PANEL_FONDO, TemaVisual.BORDE_SUTIL);
        TemaVisual.dibujarCaja(figuras, 1108, 663, 134, 30, Color.valueOf("1E3A8A"), TemaVisual.AZUL_ACTIVO);

        // 3 Columnas principales
        TemaVisual.dibujarCaja(figuras, 24, 224, 380, 414, TemaVisual.PANEL_FONDO, TemaVisual.BORDE_SUTIL);
        TemaVisual.dibujarCaja(figuras, 420, 224, 424, 414, TemaVisual.PANEL_FONDO, TemaVisual.DORADO_SUAVE);
        TemaVisual.dibujarCaja(figuras, 860, 224, 396, 414, TemaVisual.PANEL_FONDO, TemaVisual.BORDE_SUTIL);

        // Caja interna de vista previa
        TemaVisual.dibujarCaja(figuras, 444, 290, 376, 290, TemaVisual.PANEL_INTERIOR, TemaVisual.BORDE_SUTIL);
        TemaVisual.dibujarCaja(figuras, 444, 240, 376, 38, TemaVisual.PANEL_INTERIOR, TemaVisual.BORDE_SUTIL);
        TemaVisual.dibujarCaja(figuras, 694, 594, 126, 28, Color.valueOf("14532D"), TemaVisual.VERDE_EXITO);

        // Botones de Cabello
        for (int i = 0; i < 4; i++) {
            boolean sel = (i == idxCabello);
            Color relleno = RenderizadorAvatar.colorCabello(CABELLOS[i]).cpy().mul(sel ? 0.85f : 0.45f, sel ? 0.85f : 0.45f, sel ? 0.85f : 0.45f, 1f);
            TemaVisual.dibujarCaja(figuras, btnCabello[i].x, btnCabello[i].y, btnCabello[i].width, btnCabello[i].height,
                    relleno, sel ? TemaVisual.DORADO : TemaVisual.BORDE_SUTIL);
        }

        // Botones Ojos y Piel
        TemaVisual.dibujarCaja(figuras, btnOjos.x, btnOjos.y, btnOjos.width, btnOjos.height,
                TemaVisual.BOTON_NORMAL, TemaVisual.VERDE_EXITO);
        TemaVisual.dibujarCaja(figuras, btnPiel.x, btnPiel.y, btnPiel.width, btnPiel.height,
                TemaVisual.BOTON_NORMAL, TemaVisual.DORADO_SUAVE);

        // Botones Vestimenta y Sombrero
        for (int i = 0; i < 3; i++) {
            boolean sel = (i == idxVestimenta);
            TemaVisual.dibujarCaja(figuras, btnVestimenta[i].x, btnVestimenta[i].y, btnVestimenta[i].width, btnVestimenta[i].height,
                    sel ? TemaVisual.AZUL_ACTIVO : TemaVisual.BOTON_NORMAL,
                    sel ? Color.valueOf("60A5FA") : TemaVisual.BORDE_SUTIL);
        }
        TemaVisual.dibujarCaja(figuras, btnVestimenta[3].x, btnVestimenta[3].y, btnVestimenta[3].width, btnVestimenta[3].height,
                conSombrero ? Color.valueOf("334155") : TemaVisual.BOTON_NORMAL,
                conSombrero ? TemaVisual.DORADO : TemaVisual.BORDE_SUTIL);

        // Vista previa en vivo del avatar
        RenderizadorAvatar.dibujarVistaPrevia(figuras, actual, 632f, 432f, 1.55f, tiempo, conSombrero);

        // Personajes guardados
        for (int i = 0; i < guardados.size() && i < 3; i++) {
            boolean sel = (i == indiceGuardadoSeleccionado);
            Rectangle r = btnGuardado[i];
            TemaVisual.dibujarCaja(figuras, r.x, r.y, r.width, r.height,
                    TemaVisual.PANEL_INTERIOR, sel ? TemaVisual.DORADO : TemaVisual.BORDE_SUTIL);
            TemaVisual.dibujarCaja(figuras, r.x + 12, r.y + 14, 56, 58, TemaVisual.FONDO_OSCURO, TemaVisual.BORDE_SUTIL);
            PerfilGuardado g = guardados.get(i);
            Apariencia apG = new Apariencia(CABELLOS[g.cabello], OJOS[g.ojos], PIELES[g.piel], VESTIMENTAS[g.vestimenta]);
            RenderizadorAvatar.dibujarPersonaje(figuras, apG, r.x + 40, r.y + 18, 0.56f, g.sombrero);
        }

        // Panel inferior: Atributos y Habilidades
        TemaVisual.dibujarCaja(figuras, 24, 88, ANCHO - 48, 120, TemaVisual.PANEL_FONDO, TemaVisual.BORDE_SUTIL);
        int hp = perfil != null ? perfil.salud : 100;
        int hpMax = perfil != null ? perfil.saludMax : 100;
        int mp = perfil != null ? perfil.mana : 20;
        int mpMax = perfil != null ? perfil.manaMax : 20;
        TemaVisual.dibujarBarra(figuras, 46, 146, 420, 12, hp / (float) hpMax, TemaVisual.SALUD_COLOR);
        TemaVisual.dibujarBarra(figuras, 46, 108, 420, 12, mp / (float) mpMax, TemaVisual.MANA_COLOR);

        for (int i = 0; i < 3; i++) {
            boolean eq = habilidadesEquipadas[i];
            Rectangle r = btnHabilidad[i];
            TemaVisual.dibujarCaja(figuras, r.x, r.y, r.width, r.height,
                    TemaVisual.PANEL_INTERIOR, eq ? TemaVisual.DORADO : TemaVisual.BORDE_SUTIL);
        }

        // Footer
        TemaVisual.dibujarCaja(figuras, 24, 14, ANCHO - 48, 62, TemaVisual.PANEL_FONDO, TemaVisual.BORDE_SUTIL);
        TemaVisual.dibujarCaja(figuras, btnAtras.x, btnAtras.y, btnAtras.width, btnAtras.height,
                TemaVisual.BOTON_NORMAL, TemaVisual.BORDE_SUTIL);
        TemaVisual.dibujarCaja(figuras, cajaNombre.x, cajaNombre.y, cajaNombre.width, cajaNombre.height,
                TemaVisual.FONDO_OSCURO, campoNombreActivo ? TemaVisual.DORADO : TemaVisual.BORDE_SUTIL);
        TemaVisual.dibujarCaja(figuras, btnJugar.x, btnJugar.y, btnJugar.width, btnJugar.height,
                TemaVisual.DORADO, Color.valueOf("FBBF24"));
        figuras.end();
    }

    private void dibujarTextos() {
        PerfilGuardado perfil = indiceGuardadoSeleccionado >= 0 ? guardados.get(indiceGuardadoSeleccionado) : null;

        lote.begin();
        // Header
        fuente.getData().setScale(1.25f);
        fuente.setColor(TemaVisual.TEXTO_PRINCIPAL);
        fuente.draw(lote, "MÓDULO 1: PERSONAJES + CREADOR", 44, 686);
        fuente.getData().setScale(0.95f);
        centradoEn("PIXEL ACADEMY", 1108, 683, 134, TemaVisual.TEXTO_PRINCIPAL);

        // Columna Izquierda: Apariencia
        fuente.getData().setScale(1.05f);
        fuente.setColor(TemaVisual.TEXTO_PRINCIPAL);
        fuente.draw(lote, "APARIENCIA", 42, 620);

        fuente.getData().setScale(0.85f);
        fuente.setColor(TemaVisual.TEXTO_SECUNDARIO);
        fuente.draw(lote, "COLOR DE CABELLO", 42, 574);
        for (int i = 0; i < 4; i++) {
            centradoEn(CABELLOS[i], btnCabello[i].x, btnCabello[i].y + 22, btnCabello[i].width, TemaVisual.TEXTO_PRINCIPAL);
        }

        fuente.setColor(TemaVisual.TEXTO_SECUNDARIO);
        fuente.draw(lote, "OJOS Y PIEL", 42, 482);
        centradoEn("Ojos: " + OJOS[idxOjos], btnOjos.x, btnOjos.y + 24, btnOjos.width, TemaVisual.TEXTO_PRINCIPAL);
        centradoEn("Piel: " + PIELES[idxPiel], btnPiel.x, btnPiel.y + 24, btnPiel.width, TemaVisual.TEXTO_PRINCIPAL);

        fuente.setColor(TemaVisual.TEXTO_SECUNDARIO);
        fuente.draw(lote, "VESTIMENTA Y SOMBREROS", 42, 376);
        for (int i = 0; i < 3; i++) {
            centradoEn(VESTIMENTAS[i], btnVestimenta[i].x, btnVestimenta[i].y + 25, btnVestimenta[i].width, TemaVisual.TEXTO_PRINCIPAL);
        }
        centradoEn(conSombrero ? "Sombrero: Sí" : "Sombrero: No", btnVestimenta[3].x, btnVestimenta[3].y + 25, btnVestimenta[3].width, TemaVisual.TEXTO_PRINCIPAL);

        // Columna Centro: Vista previa
        fuente.getData().setScale(1.0f);
        fuente.setColor(TemaVisual.TEXTO_SECUNDARIO);
        fuente.draw(lote, "VISTA PREVIA EN VIVO", 444, 616);
        fuente.getData().setScale(0.85f);
        String badge = perfil != null ? "NV. " + perfil.nivel + " · EXP " + perfil.exp : "NV. 1 · NUEVO";
        centradoEn(badge, 694, 613, 126, Color.valueOf("86EFAC"));

        fuente.getData().setScale(0.95f);
        fuente.setColor(TemaVisual.TEXTO_PRINCIPAL);
        fuente.draw(lote, "Traje: " + VESTIMENTAS[idxVestimenta], 458, 264);
        fuente.setColor(TemaVisual.DORADO);
        fuente.draw(lote, "LISTO", 764, 264);

        // Columna Derecha: Personajes guardados
        fuente.getData().setScale(1.05f);
        fuente.setColor(TemaVisual.TEXTO_PRINCIPAL);
        fuente.draw(lote, "PERSONAJES GUARDADOS", 878, 620);
        for (int i = 0; i < guardados.size() && i < 3; i++) {
            PerfilGuardado g = guardados.get(i);
            Rectangle r = btnGuardado[i];
            fuente.getData().setScale(1.0f);
            fuente.setColor(TemaVisual.TEXTO_PRINCIPAL);
            fuente.draw(lote, g.nombre, r.x + 80, r.y + 66);
            fuente.getData().setScale(0.82f);
            fuente.setColor(TemaVisual.TEXTO_SECUNDARIO);
            fuente.draw(lote, g.subtitulo, r.x + 80, r.y + 40);
            fuente.setColor(i == indiceGuardadoSeleccionado ? TemaVisual.DORADO : TemaVisual.VERDE_EXITO);
            fuente.draw(lote, "NV. " + g.nivel, r.x + 306, r.y + 66);
        }

        // Atributos y Habilidades
        fuente.getData().setScale(1.0f);
        fuente.setColor(TemaVisual.DORADO);
        fuente.draw(lote, "ATRIBUTOS Y HABILIDADES", 46, 194);

        int hp = perfil != null ? perfil.salud : 100;
        int hpMax = perfil != null ? perfil.saludMax : 100;
        int mp = perfil != null ? perfil.mana : 20;
        int mpMax = perfil != null ? perfil.manaMax : 20;
        fuente.getData().setScale(0.85f);
        fuente.setColor(TemaVisual.TEXTO_PRINCIPAL);
        fuente.draw(lote, "SALUD", 46, 173);
        fuente.draw(lote, hp + " / " + hpMax, 408, 173);
        fuente.draw(lote, "MANÁ", 46, 134);
        fuente.draw(lote, mp + " / " + mpMax, 418, 134);

        for (int i = 0; i < 3; i++) {
            Rectangle r = btnHabilidad[i];
            centradoEn(NOMBRES_HABILIDADES[i], r.x, r.y + 48, r.width, TemaVisual.TEXTO_PRINCIPAL);
            centradoEn(habilidadesEquipadas[i] ? "EQUIPADA" : "DISPONIBLE",
                    r.x, r.y + 24, r.width,
                    habilidadesEquipadas[i] ? TemaVisual.VERDE_EXITO : TemaVisual.DORADO);
        }

        // Footer
        fuente.getData().setScale(0.95f);
        centradoEn("<- ATRÁS", btnAtras.x, btnAtras.y + 29, btnAtras.width, TemaVisual.TEXTO_PRINCIPAL);
        fuente.setColor(TemaVisual.TEXTO_SECUNDARIO);
        fuente.draw(lote, "NOMBRE:", 350, 50);
        String cursor = (campoNombreActivo && ((int) (tiempo * 2f) % 2 == 0)) ? "|" : "";
        fuente.setColor(TemaVisual.TEXTO_PRINCIPAL);
        fuente.draw(lote, nombreInput.toString() + cursor, cajaNombre.x + 14, cajaNombre.y + 29);

        if (!mensajeError.isEmpty()) {
            fuente.getData().setScale(0.82f);
            fuente.setColor(TemaVisual.SALUD_COLOR);
            fuente.draw(lote, mensajeError, cajaNombre.x, cajaNombre.y + 60);
        }

        fuente.getData().setScale(1.0f);
        centradoEn("CREAR / JUGAR", btnJugar.x, btnJugar.y + 30, btnJugar.width, TemaVisual.FONDO_OSCURO);
        fuente.getData().setScale(1f);
        lote.end();
    }

    private void centradoEn(String texto, float x, float y, float ancho, Color color) {
        medida.setText(fuente, texto);
        fuente.setColor(color);
        fuente.draw(lote, texto, x + (ancho - medida.width) / 2f, y);
    }

    @Override
    public void resize(int width, int height) {
        vista.update(width, height, false);
    }

    @Override
    public void dispose() {
        figuras.dispose();
        lote.dispose();
        fuente.dispose();
    }

    private static final class PerfilGuardado {
        final String nombre;
        final String subtitulo;
        final int nivel;
        final int exp;
        final int salud;
        final int saludMax;
        final int mana;
        final int manaMax;
        final int cabello;
        final int ojos;
        final int piel;
        final int vestimenta;
        final boolean sombrero;
        final boolean[] habilidades;

        PerfilGuardado(String nombre, String subtitulo, int nivel, int exp,
                       int salud, int saludMax, int mana, int manaMax,
                       int cabello, int ojos, int piel, int vestimenta,
                       boolean sombrero, boolean[] habilidades) {
            this.nombre = nombre;
            this.subtitulo = subtitulo;
            this.nivel = nivel;
            this.exp = exp;
            this.salud = salud;
            this.saludMax = saludMax;
            this.mana = mana;
            this.manaMax = manaMax;
            this.cabello = cabello;
            this.ojos = ojos;
            this.piel = piel;
            this.vestimenta = vestimenta;
            this.sombrero = sombrero;
            this.habilidades = habilidades;
        }
    }
}
