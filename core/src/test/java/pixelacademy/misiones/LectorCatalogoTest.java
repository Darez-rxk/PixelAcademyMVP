package pixelacademy.misiones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LectorCatalogoTest {
    @TempDir
    Path carpeta;

    private static final String OBJETIVO =
            "{\"descripcion\":\"d\",\"tipoEvento\":\"ENEMIGO_DERROTADO\",\"idReferencia\":\"estudiante_rival\",\"meta\":1}";

    private String mision(String id, String prerrequisitos, String objetivos, String recompensas) {
        return "{\"id\":\"" + id + "\",\"titulo\":\"T\",\"descripcion\":\"D\",\"obligatoria\":true,\"nivel\":1,"
                + "\"prerrequisitos\":" + prerrequisitos + ",\"objetivos\":" + objetivos
                + ",\"recompensas\":" + recompensas + "}";
    }

    private String cargarConError(String json) throws IOException {
        Path archivo = carpeta.resolve("catalogo.json");
        Files.writeString(archivo, json);
        return assertThrows(IllegalStateException.class,
                () -> new GestorMisiones().cargarCatalogo(archivo.toString())).getMessage();
    }

    @Test
    void archivoInexistente() {
        String mensaje = assertThrows(IllegalStateException.class,
                () -> new GestorMisiones().cargarCatalogo(carpeta.resolve("no_existe.json").toString())).getMessage();
        assertEquals(LectorCatalogo.ERROR_NO_ENCONTRADO, mensaje);
    }

    @Test
    void sintaxisInvalida() throws IOException {
        assertEquals(LectorCatalogo.ERROR_ESTRUCTURA, cargarConError("{ misiones: [ "));
    }

    @Test
    void idDuplicado() throws IOException {
        String m = mision("MIS-001", "[]", "[" + OBJETIVO + "]", "[]");
        assertEquals(LectorCatalogo.ERROR_DUPLICADO, cargarConError("{\"misiones\":[" + m + "," + m + "]}"));
    }

    @Test
    void sinObjetivos() throws IOException {
        assertEquals(LectorCatalogo.ERROR_ESTRUCTURA,
                cargarConError("{\"misiones\":[" + mision("MIS-001", "[]", "[]", "[]") + "]}"));
    }

    @Test
    void metaFueraDeRango() throws IOException {
        String objetivo = OBJETIVO.replace("\"meta\":1", "\"meta\":1000");
        assertEquals(LectorCatalogo.ERROR_ESTRUCTURA,
                cargarConError("{\"misiones\":[" + mision("MIS-001", "[]", "[" + objetivo + "]", "[]") + "]}"));
    }

    @Test
    void cantidadDeRecompensaFueraDeRango() throws IOException {
        String recompensa = "[{\"tipo\":\"EXPERIENCIA\",\"idReferencia\":\"experiencia\",\"cantidad\":10000}]";
        assertEquals(LectorCatalogo.ERROR_ESTRUCTURA,
                cargarConError("{\"misiones\":[" + mision("MIS-001", "[]", "[" + OBJETIVO + "]", recompensa) + "]}"));
    }

    @Test
    void tipoDeRecompensaDesconocido() throws IOException {
        String recompensa = "[{\"tipo\":\"DINERO\",\"idReferencia\":\"monedas\",\"cantidad\":1}]";
        assertEquals(LectorCatalogo.ERROR_ESTRUCTURA,
                cargarConError("{\"misiones\":[" + mision("MIS-001", "[]", "[" + OBJETIVO + "]", recompensa) + "]}"));
    }

    @Test
    void eventoPersonajeDerrotadoNoEsObjetivo() throws IOException {
        String objetivo = OBJETIVO.replace("ENEMIGO_DERROTADO", "PERSONAJE_DERROTADO");
        assertEquals(LectorCatalogo.ERROR_ESTRUCTURA,
                cargarConError("{\"misiones\":[" + mision("MIS-001", "[]", "[" + objetivo + "]", "[]") + "]}"));
    }

    @Test
    void prerrequisitoInexistente() throws IOException {
        assertEquals(LectorCatalogo.ERROR_ESTRUCTURA, cargarConError(
                "{\"misiones\":[" + mision("MIS-001", "[\"MIS-050\"]", "[" + OBJETIVO + "]", "[]") + "]}"));
    }

    @Test
    void identificadorDeMisionMalFormado() throws IOException {
        assertEquals(LectorCatalogo.ERROR_ESTRUCTURA,
                cargarConError("{\"misiones\":[" + mision("MIS-000", "[]", "[" + OBJETIVO + "]", "[]") + "]}"));
    }

    @Test
    void catalogoInvalidoNoBorraElAnterior() throws IOException {
        GestorMisiones gestor = new GestorMisiones();
        gestor.cargarCatalogo(GestorMisionesTest.CATALOGO);
        Path malo = carpeta.resolve("malo.json");
        Files.writeString(malo, "[]");
        assertThrows(IllegalStateException.class, () -> gestor.cargarCatalogo(malo.toString()));
        assertEquals(3, gestor.misiones().size());
    }
}
