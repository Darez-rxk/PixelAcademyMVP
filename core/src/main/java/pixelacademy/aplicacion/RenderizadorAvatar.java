package pixelacademy.aplicacion;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import pixelacademy.personajes.Apariencia;

/**
 * Renderiza el avatar del personaje de forma procedural según su {@link Apariencia},
 * tanto en la vista previa del creador como en los íconos y en el escenario de juego.
 */
public final class RenderizadorAvatar {

    private RenderizadorAvatar() {
    }

    /**
     * Dibuja la vista previa completa con isla flotante y animación de flotación.
     */
    public static void dibujarVistaPrevia(ShapeRenderer sr, Apariencia apariencia,
                                          float cx, float cy, float escala,
                                          float tiempo, boolean conSombrero) {
        float flotacion = (float) Math.sin(tiempo * 2.4f) * 4f * escala;

        // Sombra bajo la isla
        sr.setColor(0f, 0f, 0f, 0.35f);
        sr.ellipse(cx - 58f * escala, cy - 88f * escala, 116f * escala, 20f * escala);

        // Isla flotante (tierra + roca + césped)
        float iy = cy - 48f * escala + flotacion * 0.5f;
        sr.setColor(Color.valueOf("6B4423"));
        sr.triangle(cx - 54f * escala, iy, cx + 54f * escala, iy, cx, iy - 34f * escala);
        sr.setColor(Color.valueOf("8A5A32"));
        sr.rect(cx - 54f * escala, iy - 8f * escala, 108f * escala, 12f * escala);
        sr.setColor(Color.valueOf("3A8E3D"));
        sr.rect(cx - 58f * escala, iy + 2f * escala, 116f * escala, 10f * escala);
        sr.setColor(Color.valueOf("52B756"));
        sr.rect(cx - 54f * escala, iy + 8f * escala, 108f * escala, 5f * escala);

        // Pequeños detalles de pasto
        sr.setColor(Color.valueOf("6BD46E"));
        sr.triangle(cx - 42f * escala, iy + 13f * escala, cx - 36f * escala, iy + 13f * escala, cx - 39f * escala, iy + 22f * escala);
        sr.triangle(cx + 32f * escala, iy + 13f * escala, cx + 38f * escala, iy + 13f * escala, cx + 35f * escala, iy + 21f * escala);

        // Personaje sobre la isla
        dibujarPersonaje(sr, apariencia, cx, iy + 13f * escala + flotacion * 0.5f, escala, conSombrero);
    }

    /**
     * Dibuja al personaje centrado horizontalmente en (cx, baseY) hacia arriba.
     */
    public static void dibujarPersonaje(ShapeRenderer sr, Apariencia apariencia,
                                        float cx, float baseY, float escala, boolean conSombrero) {
        Apariencia ap = apariencia != null ? apariencia : new Apariencia("Castaño", "Esmeralda", "Cálida", "Explorador");
        Color piel = colorPiel(ap.getColorPiel());
        Color cabello = colorCabello(ap.getColorCabello());
        Color ojos = colorOjos(ap.getColorOjos());
        String vestimenta = ap.getEstiloVestimenta();

        Color ropaPrincipal = colorRopaPrincipal(vestimenta);
        Color ropaSecundaria = colorRopaSecundaria(vestimenta);
        Color pantalon = Color.valueOf("334155");
        Color bota = Color.valueOf("4A2E1B");

        // Botas
        sr.setColor(bota);
        sr.rect(cx - 12f * escala, baseY, 9f * escala, 7f * escala);
        sr.rect(cx + 3f * escala, baseY, 9f * escala, 7f * escala);

        // Piernas
        sr.setColor(pantalon);
        sr.rect(cx - 11f * escala, baseY + 7f * escala, 8f * escala, 14f * escala);
        sr.rect(cx + 3f * escala, baseY + 7f * escala, 8f * escala, 14f * escala);

        // Mochila o capa trasera
        sr.setColor(ropaSecundaria);
        sr.rect(cx - 18f * escala, baseY + 21f * escala, 36f * escala, 22f * escala);

        // Torso / Vestimenta
        sr.setColor(ropaPrincipal);
        sr.rect(cx - 14f * escala, baseY + 20f * escala, 28f * escala, 26f * escala);

        // Detalle del traje (chaleco, bufanda o cinturón)
        sr.setColor(ropaSecundaria);
        sr.rect(cx - 14f * escala, baseY + 20f * escala, 28f * escala, 5f * escala);
        if (vestimenta.toLowerCase().contains("abrigo")) {
            sr.setColor(Color.valueOf("E2E8F0"));
            sr.rect(cx - 15f * escala, baseY + 41f * escala, 30f * escala, 6f * escala);
        } else {
            sr.setColor(Color.valueOf("D97706"));
            sr.rect(cx - 3f * escala, baseY + 20f * escala, 6f * escala, 5f * escala);
        }

        // Brazos y manos
        sr.setColor(ropaPrincipal);
        sr.rect(cx - 20f * escala, baseY + 27f * escala, 6f * escala, 16f * escala);
        sr.rect(cx + 14f * escala, baseY + 27f * escala, 6f * escala, 16f * escala);
        sr.setColor(piel);
        sr.rect(cx - 20f * escala, baseY + 22f * escala, 6f * escala, 6f * escala);
        sr.rect(cx + 14f * escala, baseY + 22f * escala, 6f * escala, 6f * escala);

        // Cabeza
        float headY = baseY + 46f * escala;
        sr.setColor(piel);
        sr.rect(cx - 14f * escala, headY, 28f * escala, 26f * escala);

        // Rubor suave
        sr.setColor(1f, 0.55f, 0.55f, 0.45f);
        sr.rect(cx - 11f * escala, headY + 6f * escala, 4f * escala, 3f * escala);
        sr.rect(cx + 7f * escala, headY + 6f * escala, 4f * escala, 3f * escala);

        // Ojos
        sr.setColor(Color.WHITE);
        sr.rect(cx - 9f * escala, headY + 10f * escala, 6f * escala, 7f * escala);
        sr.rect(cx + 3f * escala, headY + 10f * escala, 6f * escala, 7f * escala);
        sr.setColor(ojos);
        sr.rect(cx - 7f * escala, headY + 10f * escala, 4f * escala, 6f * escala);
        sr.rect(cx + 4f * escala, headY + 10f * escala, 4f * escala, 6f * escala);
        sr.setColor(Color.WHITE);
        sr.rect(cx - 6f * escala, headY + 14f * escala, 1.5f * escala, 1.5f * escala);
        sr.rect(cx + 5f * escala, headY + 14f * escala, 1.5f * escala, 1.5f * escala);

        // Sonrisa
        sr.setColor(Color.valueOf("7C2D12"));
        sr.rect(cx - 4f * escala, headY + 4f * escala, 8f * escala, 2f * escala);

        // Cabello
        sr.setColor(cabello);
        sr.rect(cx - 15f * escala, headY + 21f * escala, 30f * escala, 8f * escala);
        sr.rect(cx - 16f * escala, headY + 12f * escala, 4f * escala, 14f * escala);
        sr.rect(cx + 12f * escala, headY + 12f * escala, 4f * escala, 14f * escala);
        sr.triangle(cx - 10f * escala, headY + 21f * escala, cx - 2f * escala, headY + 21f * escala, cx - 6f * escala, headY + 16f * escala);
        sr.triangle(cx + 1f * escala, headY + 21f * escala, cx + 10f * escala, headY + 21f * escala, cx + 5f * escala, headY + 17f * escala);

        // Sombrero según vestimenta
        if (conSombrero) {
            if (vestimenta.toLowerCase().contains("guardabosques")) {
                sr.setColor(Color.valueOf("15803D"));
                sr.triangle(cx - 19f * escala, headY + 26f * escala, cx + 19f * escala, headY + 26f * escala, cx, headY + 42f * escala);
            } else if (vestimenta.toLowerCase().contains("abrigo")) {
                sr.setColor(Color.valueOf("1D4ED8"));
                sr.rect(cx - 15f * escala, headY + 25f * escala, 30f * escala, 10f * escala);
                sr.setColor(Color.WHITE);
                sr.circle(cx, headY + 37f * escala, 4.5f * escala);
            } else {
                // Sombrero de explorador clásico
                sr.setColor(Color.valueOf("B68D58"));
                sr.rect(cx - 21f * escala, headY + 25f * escala, 42f * escala, 4.5f * escala);
                sr.setColor(Color.valueOf("C9A26D"));
                sr.rect(cx - 13f * escala, headY + 29f * escala, 26f * escala, 10f * escala);
                sr.setColor(Color.valueOf("7C4D25"));
                sr.rect(cx - 13f * escala, headY + 29f * escala, 26f * escala, 3f * escala);
            }
        }
    }

    public static Color colorCabello(String nombre) {
        String n = nombre.toLowerCase();
        if (n.contains("dorado") || n.contains("rubio")) return Color.valueOf("EAB308");
        if (n.contains("negro")) return Color.valueOf("1E293B");
        if (n.contains("rojo")) return Color.valueOf("B91C1C");
        return Color.valueOf("7C4A26"); // Castaño
    }

    public static Color colorOjos(String nombre) {
        String n = nombre.toLowerCase();
        if (n.contains("azul")) return Color.valueOf("38BDF8");
        if (n.contains("ambar") || n.contains("ámbar")) return Color.valueOf("F59E0B");
        if (n.contains("oscuro") || n.contains("cafe")) return Color.valueOf("451A03");
        return Color.valueOf("10B981"); // Esmeralda
    }

    public static Color colorPiel(String nombre) {
        String n = nombre.toLowerCase();
        if (n.contains("clara")) return Color.valueOf("FDE2C8");
        if (n.contains("trigue")) return Color.valueOf("D99B66");
        if (n.contains("morena")) return Color.valueOf("8D5524");
        return Color.valueOf("F5C29B"); // Cálida
    }

    public static Color colorRopaPrincipal(String vestimenta) {
        String n = vestimenta.toLowerCase();
        if (n.contains("guardabosques")) return Color.valueOf("2E7D32");
        if (n.contains("abrigo")) return Color.valueOf("2563EB");
        return Color.valueOf("84A968"); // Explorador
    }

    public static Color colorRopaSecundaria(String vestimenta) {
        String n = vestimenta.toLowerCase();
        if (n.contains("guardabosques")) return Color.valueOf("5D4037");
        if (n.contains("abrigo")) return Color.valueOf("1E3A8A");
        return Color.valueOf("6B4F35"); // Explorador
    }
}
