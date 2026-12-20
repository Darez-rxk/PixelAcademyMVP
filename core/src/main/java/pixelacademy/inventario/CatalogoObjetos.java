package pixelacademy.inventario;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;

import pixelacademy.personajes.TipoAtributo;

/**
 * Catálogo de objetos (Anexo C.2). Es la única fábrica de objetos: centraliza
 * "qué es cada id" para que Inventario no dependa de las clases concretas
 * (responsabilidad única y abierto/cerrado: un objeto nuevo es una línea del archivo).
 *
 * definiciones guarda id → línea de definición; el objeto se construye al pedirlo.
 */
public class CatalogoObjetos {
    private static final Pattern FORMATO_ID = Pattern.compile("[a-z0-9]+(_[a-z0-9]+)*");   // Anexo E.1.2
    private static final int LONGITUD_MAXIMA_ID = 40;
    private static final String SEPARADOR = "\\|";

    private final Map<String, String> definiciones = new HashMap<>();

    /**
     * Carga el catálogo desde un archivo; si no existe en disco, lo busca en el
     * classpath. Falla rápido ante una línea mal formada.
     */
    public void cargar(String ruta) {
        Properties propiedades = new Properties();
        try (Reader lector = abrir(ruta)) {
            propiedades.load(lector);
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo leer el catálogo: " + ruta, e);
        }
        Map<String, String> nuevas = new HashMap<>();
        for (String id : propiedades.stringPropertyNames()) {
            String definicion = propiedades.getProperty(id).trim();
            validarId(id);
            construir(id, definicion);   // valida la línea antes de aceptarla
            nuevas.put(id, definicion);
        }
        definiciones.clear();
        definiciones.putAll(nuevas);
    }

    public Objeto crearObjeto(String id) {
        String definicion = definiciones.get(id);
        if (definicion == null) {
            throw new IllegalArgumentException("Objeto no registrado en el catálogo: " + id);
        }
        return construir(id, definicion);
    }

    public boolean verificarExistencia(String id) {
        return id != null && definiciones.containsKey(id);
    }

    private static Reader abrir(String ruta) throws IOException {
        Path archivo = Path.of(ruta);
        if (Files.isRegularFile(archivo)) {
            return Files.newBufferedReader(archivo, StandardCharsets.UTF_8);
        }
        InputStream recurso = CatalogoObjetos.class.getClassLoader().getResourceAsStream(ruta);
        if (recurso == null) {
            throw new IOException("No existe: " + ruta);
        }
        return new InputStreamReader(recurso, StandardCharsets.UTF_8);
    }

    private static void validarId(String id) {
        if (id.length() > LONGITUD_MAXIMA_ID || !FORMATO_ID.matcher(id).matches()) {
            throw new IllegalArgumentException("Identificador inválido (Anexo E.1.2): " + id);
        }
    }

    private static Objeto construir(String id, String definicion) {
        String[] c = definicion.split(SEPARADOR);
        for (int i = 0; i < c.length; i++) {
            c[i] = c[i].trim();
        }
        try {
            String tipo = c[0];
            String nombre = c[1];
            String funcion = c[2];
            return switch (tipo) {
                case "CONSUMIBLE" -> new Consumible(id, nombre, funcion,
                        TipoAtributo.valueOf(c[3]), Integer.parseInt(c[4]));
                case "CONSUMIBLE_EVOLUCION" -> new ConsumibleEvolucion(id, nombre, funcion,
                        TipoAtributo.valueOf(c[3]), Integer.parseInt(c[4]));
                case "ARMA" -> new Arma(id, nombre, funcion,
                        Integer.parseInt(c[3]), Float.parseFloat(c[4]), Float.parseFloat(c[5]));
                case "HERRAMIENTA" -> new Herramienta(id, nombre, funcion, c[3]);
                case "LLAVE" -> new Llave(id, nombre, funcion,
                        c[3], Boolean.parseBoolean(c[4]), Boolean.parseBoolean(c[5]));
                case "ESPECIAL" -> new ObjetoEspecial(id, nombre, funcion, Boolean.parseBoolean(c[3]));
                default -> throw new IllegalArgumentException("Tipo desconocido: " + tipo);
            };
        } catch (ArrayIndexOutOfBoundsException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Definición inválida para " + id + ": " + definicion, e);
        }
    }
}
