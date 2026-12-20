package pixelacademy.aplicacion;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Paleta de colores y utilidades de dibujo compartidas por las pantallas del juego.
 */
public final class TemaVisual {
    public static final Color FONDO_OSCURO = Color.valueOf("0D111A");
    public static final Color PANEL_FONDO = Color.valueOf("151C28");
    public static final Color PANEL_INTERIOR = Color.valueOf("1B2434");
    public static final Color BOTON_NORMAL = Color.valueOf("1E293B");
    public static final Color BOTON_HOVER = Color.valueOf("283548");
    public static final Color BORDE_SUTIL = Color.valueOf("2E3B52");
    public static final Color DORADO = Color.valueOf("E88B28");
    public static final Color DORADO_SUAVE = Color.valueOf("B4691E");
    public static final Color AZUL_ACTIVO = Color.valueOf("2563EB");
    public static final Color VERDE_EXITO = Color.valueOf("16A34A");
    public static final Color SALUD_COLOR = Color.valueOf("F87171");
    public static final Color MANA_COLOR = Color.valueOf("3B82F6");
    public static final Color TEXTO_PRINCIPAL = Color.valueOf("F1F5F9");
    public static final Color TEXTO_SECUNDARIO = Color.valueOf("94A3B8");

    private TemaVisual() {
    }

    public static BitmapFont crearFuente() {
        BitmapFont fuente = new BitmapFont();
        fuente.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return fuente;
    }

    /** Dibuja un rectángulo relleno con borde de 1.5 px (requiere ShapeRenderer en Filled o alternar). */
    public static void dibujarCaja(ShapeRenderer sr, float x, float y, float w, float h,
                                   Color relleno, Color borde) {
        sr.setColor(borde);
        sr.rect(x, y, w, h);
        sr.setColor(relleno);
        sr.rect(x + 1.5f, y + 1.5f, w - 3f, h - 3f);
    }

    public static void dibujarBarra(ShapeRenderer sr, float x, float y, float w, float h,
                                    float porcentaje, Color colorRelleno) {
        float p = Math.max(0f, Math.min(1f, porcentaje));
        sr.setColor(Color.valueOf("0B0F17"));
        sr.rect(x, y, w, h);
        sr.setColor(colorRelleno);
        sr.rect(x + 1f, y + 1f, Math.max(0f, (w - 2f) * p), h - 2f);
    }
}
