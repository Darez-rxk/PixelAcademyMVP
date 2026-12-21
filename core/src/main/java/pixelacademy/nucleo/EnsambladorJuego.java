package pixelacademy.nucleo;

import com.badlogic.gdx.math.Vector2;

import java.util.List;
import java.util.Map;

import pixelacademy.combate.CatalogoEnemigos;
import pixelacademy.combate.Jefe;
import pixelacademy.combate.SistemaCombate;
import pixelacademy.inventario.CatalogoObjetos;
import pixelacademy.misiones.GestorGuardado;
import pixelacademy.misiones.GestorMisiones;
import pixelacademy.misiones.Progreso;
import pixelacademy.mundo.Facultad;
import pixelacademy.mundo.Mundo;

/**
 * Raíz de composición: el único lugar donde se crean y conectan los servicios
 * de los cinco módulos (contrato v4, punto 3 y "Armar Juego al final").
 *
 * <p>Decisión de diseño: separar "construir" de "usar". Juego recibe todo
 * hecho y no conoce constructores ni catálogos; si mañana cambia cómo se crea
 * un jefe, solo cambia esta clase.</p>
 */
public final class EnsambladorJuego {
    /** Rutas relativas a la carpeta assets (directorio de trabajo del juego). */
    public static final String CATALOGO_OBJETOS = "datos/catalogo_objetos.properties";
    public static final String CATALOGO_MISIONES = "datos/catalogo_misiones.json";

    private EnsambladorJuego() {
    }

    public static Juego crear(String carpetaAssets) {
        BusEventos bus = new BusEventos();

        // Punto 3: Juego crea los 3 jefes (Anexo D.1) y se los da a Mundo y a Combate.
        Jefe jefe1 = CatalogoEnemigos.crearJefe("profesor_programacion", new Vector2(600, 240), false, bus);
        Jefe jefe2 = CatalogoEnemigos.crearJefe("ingeniero_experto", new Vector2(600, 240), false, bus);
        Jefe jefe3 = CatalogoEnemigos.crearJefe("director_universidad", new Vector2(600, 240), false, bus);
        Mundo mundo = new Mundo(bus, Map.of(1, jefe1, 2, jefe2, 3, jefe3), Map.of());
        mundo.crear();
        List<Facultad> niveles = mundo.obtenerFacultades();   // Facultad = nivel
        SistemaCombate combate = new SistemaCombate(List.of(jefe1, jefe2, jefe3));

        CatalogoObjetos catalogo = new CatalogoObjetos();
        catalogo.cargar(carpetaAssets + "/" + CATALOGO_OBJETOS);

        GestorMisiones misiones = new GestorMisiones();
        misiones.cargarCatalogo(carpetaAssets + "/" + CATALOGO_MISIONES);
        misiones.activarMision("MIS-001");   // primera misión del Nivel 1 (catálogo de M5)
        Progreso progreso = new Progreso();
        GestorGuardado guardado = new GestorGuardado(misiones, progreso);

        return new Juego(bus, niveles, combate, misiones, progreso, guardado, catalogo);
    }
}
