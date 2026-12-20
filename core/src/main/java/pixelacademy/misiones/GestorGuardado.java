package pixelacademy.misiones;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Guardado y carga local del progreso (rfmp11, rfmp12, Anexo E.1.3).
 * SRP: solo persiste; el estado lo pide a GestorMisiones y Progreso con métodos del paquete.
 * Escritura atómica (archivo temporal y reemplazo) y respaldo .bak del último guardado válido.
 */
public class GestorGuardado {
    static final String MSG_GUARDADO = "Progreso guardado correctamente";
    static final String MSG_ERROR_GUARDAR = "Error al guardar el progreso: verifique permisos o espacio disponible";
    static final String MSG_CARGADO = "Progreso cargado exitosamente";
    static final String MSG_SIN_PARTIDA = "No se encontró una partida guardada previa; iniciando progreso desde cero";
    static final String MSG_DANADO = "Archivo de progreso dañado: se restaurará el respaldo válido o un estado inicial limpio";

    private static final int LONGITUD_MAXIMA_RUTA = 260;
    private static final Pattern NOMBRE_ARCHIVO = Pattern.compile("progreso_([A-Za-z0-9]{3,20})\\.json");
    private static final String EXTENSION_RESPALDO = ".bak";
    private static final String EXTENSION_TEMPORAL = ".tmp";

    private final GestorMisiones gestorMisiones;   // asociación 1
    private final Progreso progreso;               // asociación 1
    private final Gson gson = new Gson();

    public GestorGuardado(GestorMisiones gestorMisiones, Progreso progreso) {
        this.gestorMisiones = Objects.requireNonNull(gestorMisiones, "gestorMisiones");
        this.progreso = Objects.requireNonNull(progreso, "progreso");
    }

    /** rfmp11. La ruta debe ser progreso_<alias>.json, con alias alfanumérico de 3 a 20 caracteres. */
    public boolean guardar(String ruta) {
        String alias = aliasDe(ruta);
        if (alias == null) {
            gestorMisiones.notificar(MSG_ERROR_GUARDAR);
            return false;
        }
        String datos = gson.toJson(capturarEstado(alias));
        JsonObject archivo = new JsonObject();
        archivo.add("datos", JsonParser.parseString(datos));
        archivo.addProperty("checksum", generarCodigoIntegridad(datos));
        try {
            escribirAtomico(Path.of(ruta), gson.toJson(archivo));
        } catch (IOException | RuntimeException e) {
            gestorMisiones.notificar(MSG_ERROR_GUARDAR);
            return false;
        }
        gestorMisiones.notificar(MSG_GUARDADO);
        return true;
    }

    /** rfmp12. Devuelve true si se restauró una partida (la del archivo o su respaldo válido). */
    public boolean cargar(String ruta) {
        String alias = aliasDe(ruta);
        Path archivo = alias == null ? null : Path.of(ruta);
        if (archivo == null || !Files.exists(archivo)) {
            gestorMisiones.reiniciarProgreso();
            gestorMisiones.notificar(MSG_SIN_PARTIDA);
            return false;
        }
        EstadoGuardado estado = leerVerificado(archivo, alias);
        if (estado != null) {
            aplicar(estado);
            gestorMisiones.notificar(MSG_CARGADO);
            return true;
        }
        gestorMisiones.notificar(MSG_DANADO);
        EstadoGuardado respaldo = leerVerificado(respaldoDe(archivo), alias);
        if (respaldo != null) {
            aplicar(respaldo);
            return true;
        }
        gestorMisiones.reiniciarProgreso();
        progreso.restaurar(0f, 0f);
        return false;
    }

    /** SHA-256 en hexadecimal del contenido (Anexo E.1.3). */
    private String generarCodigoIntegridad(String json) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha.digest(json.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    // --- Privados ---

    private String aliasDe(String ruta) {
        if (ruta == null || ruta.isBlank() || ruta.length() > LONGITUD_MAXIMA_RUTA) {
            return null;
        }
        Path nombre = Path.of(ruta).getFileName();
        if (nombre == null) {
            return null;
        }
        Matcher m = NOMBRE_ARCHIVO.matcher(nombre.toString());
        return m.matches() ? m.group(1) : null;
    }

    private void escribirAtomico(Path destino, String contenido) throws IOException {
        Path carpeta = destino.toAbsolutePath().getParent();
        if (carpeta != null) {
            Files.createDirectories(carpeta);
        }
        Path temporal = destino.resolveSibling(destino.getFileName() + EXTENSION_TEMPORAL);
        Files.writeString(temporal, contenido, StandardCharsets.UTF_8);
        if (Files.exists(destino)) {
            Files.copy(destino, respaldoDe(destino), StandardCopyOption.REPLACE_EXISTING);
        }
        try {
            Files.move(temporal, destino, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private Path respaldoDe(Path archivo) {
        return archivo.resolveSibling(archivo.getFileName() + EXTENSION_RESPALDO);
    }

    private EstadoGuardado leerVerificado(Path archivo, String alias) {
        if (!Files.isRegularFile(archivo)) {
            return null;
        }
        try {
            JsonObject raiz = JsonParser.parseString(Files.readString(archivo, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonElement datos = raiz.get("datos");
            JsonElement checksum = raiz.get("checksum");
            if (datos == null || !datos.isJsonObject() || checksum == null || !checksum.isJsonPrimitive()) {
                return null;
            }
            String contenido = gson.toJson(datos);
            if (!generarCodigoIntegridad(contenido).equals(checksum.getAsString())) {
                return null;
            }
            EstadoGuardado estado = gson.fromJson(contenido, EstadoGuardado.class);
            if (estado == null || !alias.equals(estado.alias) || estado.misiones == null || estado.logros == null) {
                return null;
            }
            return estado;
        } catch (IOException | RuntimeException e) {   // JsonParseException, IllegalStateException, etc.
            return null;
        }
    }

    private EstadoGuardado capturarEstado(String alias) {
        EstadoGuardado estado = new EstadoGuardado();
        estado.alias = alias;
        estado.porcentajeNivel = progreso.getPorcentajeNivel();
        estado.porcentajeGlobal = progreso.getPorcentajeGlobal();
        for (Mision mision : gestorMisiones.misiones()) {
            EstadoGuardado.MisionGuardada m = new EstadoGuardado.MisionGuardada();
            m.id = mision.id();
            m.estado = mision.estado().name();
            m.fechaCumplimiento = mision.fechaCumplimiento() == null ? null : mision.fechaCumplimiento().toString();
            m.progresos = new ArrayList<>(mision.progresosObjetivos());
            m.recompensasEntregadas = new ArrayList<>(mision.entregasRecompensas());
            estado.misiones.add(m);
        }
        for (Logro logro : gestorMisiones.logros()) {
            EstadoGuardado.LogroGuardado l = new EstadoGuardado.LogroGuardado();
            l.id = logro.id();
            l.progreso = logro.progresoActual();
            l.desbloqueado = logro.estaDesbloqueado();
            l.fechaDesbloqueo = logro.fechaDesbloqueo() == null ? null : logro.fechaDesbloqueo().toString();
            l.recompensaEntregada = logro.recompensaEntregada();
            estado.logros.add(l);
        }
        return estado;
    }

    private void aplicar(EstadoGuardado estado) {
        gestorMisiones.reiniciarProgreso();
        for (EstadoGuardado.MisionGuardada m : estado.misiones) {
            Mision mision = gestorMisiones.buscar(m.id);
            if (mision != null) {   // misiones que ya no están en el catálogo se ignoran
                mision.restaurar(EstadoMision.valueOf(m.estado), fecha(m.fechaCumplimiento),
                        m.progresos == null ? List.of() : m.progresos,
                        m.recompensasEntregadas == null ? List.of() : m.recompensasEntregadas);
            }
        }
        for (EstadoGuardado.LogroGuardado l : estado.logros) {
            Logro logro = gestorMisiones.buscarLogro(l.id);
            if (logro != null) {
                logro.restaurar(l.progreso, l.desbloqueado, fecha(l.fechaDesbloqueo), l.recompensaEntregada);
            }
        }
        progreso.restaurar(estado.porcentajeNivel, estado.porcentajeGlobal);
    }

    private static LocalDateTime fecha(String texto) {
        return texto == null ? null : LocalDateTime.parse(texto);
    }

    /** Estructura privada del archivo progreso_<alias>.json (solo datos, para Gson). */
    private static final class EstadoGuardado {
        String alias;
        float porcentajeNivel;
        float porcentajeGlobal;
        List<MisionGuardada> misiones = new ArrayList<>();
        List<LogroGuardado> logros = new ArrayList<>();

        private static final class MisionGuardada {
            String id;
            String estado;
            String fechaCumplimiento;
            List<Integer> progresos;
            List<Boolean> recompensasEntregadas;
        }

        private static final class LogroGuardado {
            String id;
            int progreso;
            boolean desbloqueado;
            String fechaDesbloqueo;
            boolean recompensaEntregada;
        }
    }
}
