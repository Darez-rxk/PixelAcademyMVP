package pixelacademy.misiones;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import pixelacademy.nucleo.TipoEvento;

/**
 * Clase auxiliar del paquete: lee y valida el catálogo JSON (rfmp1, Anexo E.1.3).
 * SRP: GestorMisiones no sabe nada de JSON; solo recibe misiones y logros válidos.
 * Si algo no es válido se rechaza el catálogo completo, para no iniciar una partida a medias.
 */
final class LectorCatalogo {

    static final String ERROR_NO_ENCONTRADO = "Error: archivo de misiones no encontrado";
    static final String ERROR_ESTRUCTURA = "Error: estructura JSON inválida";
    static final String ERROR_DUPLICADO = "Error: identificador de misión duplicado";

    private static final int LONGITUD_MAXIMA_RUTA = 260;
    private static final int LONGITUD_MAXIMA_TITULO = 80;
    private static final int LONGITUD_MAXIMA_DESCRIPCION = 250;
    private static final int META_MAXIMA = 999;
    private static final int CANTIDAD_MAXIMA_RECOMPENSA = 9999;
    /** rfmp3: PERSONAJE_DERROTADO no es un evento de misiones. */
    private static final Set<TipoEvento> EVENTOS_DE_MISION = EnumSet.complementOf(EnumSet.of(TipoEvento.PERSONAJE_DERROTADO));

    record Catalogo(List<Mision> misiones, List<Logro> logros) {
    }

    Catalogo leer(String ruta) {
        String contenido = leerArchivo(ruta);
        JsonObject raiz;
        try {
            JsonElement elemento = JsonParser.parseString(contenido);
            if (!elemento.isJsonObject()) {
                throw invalido();
            }
            raiz = elemento.getAsJsonObject();
        } catch (JsonParseException e) {
            throw invalido();
        }
        Map<String, Mision> misiones = leerMisiones(arreglo(raiz, "misiones", true));
        List<Logro> logros = leerLogros(arreglo(raiz, "logros", false));
        return new Catalogo(new ArrayList<>(misiones.values()), logros);
    }

    private String leerArchivo(String ruta) {
        if (ruta == null || ruta.length() > LONGITUD_MAXIMA_RUTA || !ruta.endsWith(".json")) {
            throw new IllegalStateException(ERROR_NO_ENCONTRADO);
        }
        Path archivo = Path.of(ruta);
        if (!Files.isRegularFile(archivo) || !Files.isReadable(archivo)) {
            throw new IllegalStateException(ERROR_NO_ENCONTRADO);
        }
        try {
            return Files.readString(archivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(ERROR_NO_ENCONTRADO, e);
        }
    }

    private Map<String, Mision> leerMisiones(JsonArray datos) {
        if (datos.isEmpty()) {
            throw invalido();   // el diagrama exige Mision [1..*]
        }
        Map<String, Mision> misiones = new LinkedHashMap<>();
        Map<String, List<String>> prerrequisitos = new LinkedHashMap<>();
        for (JsonElement elemento : datos) {
            JsonObject json = objeto(elemento);
            String id = texto(json, "id");
            if (!ValidadorIdentificadores.esCodigoValido(id, ValidadorIdentificadores.PREFIJO_MISION)) {
                throw invalido();
            }
            if (misiones.containsKey(id)) {
                throw new IllegalStateException(ERROR_DUPLICADO);
            }
            String titulo = textoAcotado(json, "titulo", LONGITUD_MAXIMA_TITULO);
            String descripcion = textoAcotado(json, "descripcion", LONGITUD_MAXIMA_DESCRIPCION);
            boolean obligatoria = json.has("obligatoria") && booleano(json, "obligatoria");
            int nivel = json.has("nivel") ? entero(json, "nivel", 1, Integer.MAX_VALUE) : 0;
            if (obligatoria && nivel == 0) {
                throw invalido();   // una misión obligatoria debe indicar su nivel para RN-19
            }
            Mision mision = new Mision(id, titulo, descripcion, obligatoria, nivel);

            JsonArray objetivos = arreglo(json, "objetivos", true);
            if (objetivos.isEmpty()) {
                throw invalido();
            }
            for (JsonElement objetivo : objetivos) {
                mision.agregarObjetivo(leerObjetivo(objeto(objetivo)));
            }
            int indice = 1;
            for (JsonElement recompensa : arreglo(json, "recompensas", true)) {
                mision.agregarRecompensa(leerRecompensa(objeto(recompensa), idRecompensa(id, indice++)));
            }
            List<String> ids = new ArrayList<>();
            for (JsonElement prerrequisito : arreglo(json, "prerrequisitos", true)) {
                ids.add(cadena(prerrequisito));
            }
            misiones.put(id, mision);
            prerrequisitos.put(id, ids);
        }
        enlazarPrerrequisitos(misiones, prerrequisitos);
        misiones.values().forEach(Mision::reiniciar);
        return misiones;
    }

    private void enlazarPrerrequisitos(Map<String, Mision> misiones, Map<String, List<String>> prerrequisitos) {
        for (Map.Entry<String, List<String>> entrada : prerrequisitos.entrySet()) {
            Mision mision = misiones.get(entrada.getKey());
            for (String idPrevio : entrada.getValue()) {
                Mision previa = misiones.get(idPrevio);
                if (previa == null || previa == mision) {
                    throw invalido();
                }
                mision.agregarPrerrequisito(previa);
            }
        }
    }

    private Objetivo leerObjetivo(JsonObject json) {
        String descripcion = textoAcotado(json, "descripcion", LONGITUD_MAXIMA_DESCRIPCION);
        TipoEvento tipo = tipoEvento(json);
        String idReferencia = entidad(json, "idReferencia");
        int meta = entero(json, "meta", 1, META_MAXIMA);
        return new Objetivo(descripcion, tipo, idReferencia, meta);
    }

    private Recompensa leerRecompensa(JsonObject json, String id) {
        TipoRecompensa tipo;
        try {
            tipo = TipoRecompensa.valueOf(texto(json, "tipo"));
        } catch (IllegalArgumentException e) {
            throw invalido();
        }
        String idReferencia = entidad(json, "idReferencia");
        int cantidad = entero(json, "cantidad", 1, CANTIDAD_MAXIMA_RECOMPENSA);
        return new Recompensa(id, tipo, idReferencia, cantidad);
    }

    private List<Logro> leerLogros(JsonArray datos) {
        List<Logro> logros = new ArrayList<>();
        Set<String> ids = new java.util.HashSet<>();
        for (JsonElement elemento : datos) {
            JsonObject json = objeto(elemento);
            String id = texto(json, "id");
            if (!ValidadorIdentificadores.esCodigoValido(id, ValidadorIdentificadores.PREFIJO_LOGRO)) {
                throw invalido();
            }
            if (!ids.add(id)) {
                throw new IllegalStateException(ERROR_DUPLICADO);
            }
            String nombre = textoAcotado(json, "nombre", LONGITUD_MAXIMA_TITULO);
            TipoEvento tipo = tipoEvento(json);
            String idReferencia = json.has("idReferencia") && !json.get("idReferencia").isJsonNull()
                    ? entidad(json, "idReferencia") : null;
            int meta = entero(json, "meta", 1, META_MAXIMA);
            Recompensa recompensa = json.has("recompensa") && !json.get("recompensa").isJsonNull()
                    ? leerRecompensa(objeto(json.get("recompensa")), idRecompensa(id, 1)) : null;
            logros.add(new Logro(id, nombre, tipo, idReferencia, meta, recompensa));
        }
        return logros;
    }

    /** Id de recompensa con formato E.1.2 (contrato v4): MIS-001 y 2 → mis_001_2; sirve de idEntrega. */
    static String idRecompensa(String idPropietario, int indice) {
        return idPropietario.toLowerCase(java.util.Locale.ROOT).replace('-', '_') + "_" + indice;
    }

    // --- Lectura segura de campos ---

    private TipoEvento tipoEvento(JsonObject json) {
        try {
            TipoEvento tipo = TipoEvento.valueOf(texto(json, "tipoEvento"));
            if (!EVENTOS_DE_MISION.contains(tipo)) {
                throw invalido();
            }
            return tipo;
        } catch (IllegalArgumentException e) {
            throw invalido();
        }
    }

    private String entidad(JsonObject json, String campo) {
        String valor = texto(json, campo);
        if (!ValidadorIdentificadores.esEntidadValida(valor)) {
            throw invalido();
        }
        return valor;
    }

    private String textoAcotado(JsonObject json, String campo, int maximo) {
        String valor = texto(json, campo);
        if (valor.isBlank() || valor.length() > maximo) {
            throw invalido();
        }
        return valor;
    }

    private String texto(JsonObject json, String campo) {
        if (!json.has(campo)) {
            throw invalido();
        }
        return cadena(json.get(campo));
    }

    private String cadena(JsonElement elemento) {
        if (elemento == null || !elemento.isJsonPrimitive() || !elemento.getAsJsonPrimitive().isString()) {
            throw invalido();
        }
        return elemento.getAsString();
    }

    private boolean booleano(JsonObject json, String campo) {
        JsonElement valor = json.get(campo);
        if (!valor.isJsonPrimitive() || !valor.getAsJsonPrimitive().isBoolean()) {
            throw invalido();
        }
        return valor.getAsBoolean();
    }

    private int entero(JsonObject json, String campo, int minimo, int maximo) {
        JsonElement valor = json.get(campo);
        if (valor == null || !valor.isJsonPrimitive() || !valor.getAsJsonPrimitive().isNumber()) {
            throw invalido();
        }
        double numero = valor.getAsDouble();
        if (numero != Math.rint(numero) || numero < minimo || numero > maximo) {
            throw invalido();
        }
        return (int) numero;
    }

    private JsonArray arreglo(JsonObject json, String campo, boolean obligatorio) {
        if (!json.has(campo)) {
            if (obligatorio) {
                throw invalido();
            }
            return new JsonArray();
        }
        JsonElement valor = json.get(campo);
        if (!valor.isJsonArray()) {
            throw invalido();
        }
        return valor.getAsJsonArray();
    }

    private JsonObject objeto(JsonElement elemento) {
        if (elemento == null || !elemento.isJsonObject()) {
            throw invalido();
        }
        return elemento.getAsJsonObject();
    }

    private static IllegalStateException invalido() {
        return new IllegalStateException(ERROR_ESTRUCTURA);
    }
}
