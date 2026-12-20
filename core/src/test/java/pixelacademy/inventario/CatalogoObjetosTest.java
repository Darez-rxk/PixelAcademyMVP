package pixelacademy.inventario;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CatalogoObjetosTest {

    @Test
    void cargaLosCatorceObjetosDelAnexoC2() {
        CatalogoObjetos catalogo = Catalogos.real();
        String[] ids = {"bebida_energetica", "cafe_politico", "llave_mecanica", "manual_algoritmos",
            "kit_reparacion_rapida", "guia_termodinamica", "llave_administrativa", "herramienta_laser",
            "botiquin_campus", "elixir_concentracion", "sello_excelencia_epn", "tonico_vitalidad",
            "esencia_mana", "herramienta_laboratorio"};
        for (String id : ids) {
            assertTrue(catalogo.verificarExistencia(id), id);
            assertNotNull(catalogo.crearObjeto(id), id);
        }
    }

    @Test
    void creaElTipoCorrecto() {
        CatalogoObjetos catalogo = Catalogos.real();
        assertInstanceOf(Consumible.class, catalogo.crearObjeto("botiquin_campus"));
        assertInstanceOf(ConsumibleEvolucion.class, catalogo.crearObjeto("tonico_vitalidad"));
        assertInstanceOf(Arma.class, catalogo.crearObjeto("herramienta_laser"));
        assertInstanceOf(Herramienta.class, catalogo.crearObjeto("herramienta_laboratorio"));
        assertInstanceOf(Llave.class, catalogo.crearObjeto("llave_administrativa"));
        assertInstanceOf(ObjetoEspecial.class, catalogo.crearObjeto("sello_excelencia_epn"));
    }

    @Test
    void cadaLlamadaCreaUnaInstanciaNueva() {
        CatalogoObjetos catalogo = Catalogos.real();
        assertNotSame(catalogo.crearObjeto("manual_algoritmos"), catalogo.crearObjeto("manual_algoritmos"));
    }

    @Test
    void idDesconocido() {
        CatalogoObjetos catalogo = Catalogos.real();
        assertFalse(catalogo.verificarExistencia("espada_magica"));
        assertFalse(catalogo.verificarExistencia(null));
        assertThrows(IllegalArgumentException.class, () -> catalogo.crearObjeto("espada_magica"));
    }

    @Test
    void rechazaIdentificadoresFueraDelAnexoE12(@TempDir Path dir) throws IOException {
        Path archivo = escribir(dir, "Bebida_Energetica = CONSUMIBLE | B | R | SALUD | 20");
        assertThrows(IllegalArgumentException.class, () -> new CatalogoObjetos().cargar(archivo.toString()));
    }

    @Test
    void rechazaDefinicionesMalFormadas(@TempDir Path dir) throws IOException {
        Path archivo = escribir(dir, "bebida = CONSUMIBLE | Bebida | Recupera | SALUD");
        assertThrows(IllegalArgumentException.class, () -> new CatalogoObjetos().cargar(archivo.toString()));
    }

    @Test
    void rutaInexistente() {
        assertThrows(IllegalArgumentException.class, () -> new CatalogoObjetos().cargar("no_existe.properties"));
    }

    private static Path escribir(Path dir, String linea) throws IOException {
        Path archivo = dir.resolve("catalogo.properties");
        Files.writeString(archivo, linea + "\n", StandardCharsets.UTF_8);
        return archivo;
    }
}
