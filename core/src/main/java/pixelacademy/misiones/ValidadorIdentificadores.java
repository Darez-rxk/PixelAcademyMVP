package pixelacademy.misiones;

import java.util.regex.Pattern;

/**
 * Clase auxiliar del paquete (no pública): validaciones de identificadores del Anexo E.1.
 * SRP: concentra en un solo lugar las reglas de formato para que Mision, Logro y
 * el lector del catálogo no las repitan.
 */
final class ValidadorIdentificadores {

    static final String PREFIJO_MISION = "MIS";
    static final String PREFIJO_LOGRO = "LOG";
    private static final int LONGITUD_CODIGO = 7;
    private static final int LONGITUD_MAXIMA_ENTIDAD = 40;
    private static final Pattern PATRON_ENTIDAD = Pattern.compile("[a-z0-9]+(_[a-z0-9]+)*");

    private ValidadorIdentificadores() {
    }

    /** E.1.1: PRE-NNN, con PRE = MIS o LOG y NNN entre 001 y 999. */
    static boolean esCodigoValido(String id, String prefijo) {
        if (id == null || id.isBlank() || id.chars().anyMatch(Character::isWhitespace)) {
            return false;
        }
        if (id.length() != LONGITUD_CODIGO || !id.startsWith(prefijo) || id.charAt(3) != '-') {
            return false;
        }
        String digitos = id.substring(4);
        if (!digitos.chars().allMatch(c -> c >= '0' && c <= '9')) {
            return false;
        }
        return Integer.parseInt(digitos) >= 1;
    }

    /** E.1.2: minúsculas, dígitos y guion bajo; 1 a 40 caracteres; sin "_" al inicio, al final ni repetido. */
    static boolean esEntidadValida(String id) {
        if (id == null || id.isEmpty() || id.length() > LONGITUD_MAXIMA_ENTIDAD) {
            return false;
        }
        return PATRON_ENTIDAD.matcher(id).matches();
    }
}
