package pixelacademy.personajes;

import java.util.Objects;

/**
 * Contrato v5 (diagrama final 1.0): un atributo vital con valor actual y máximo.
 * Lo usan Combatiente (salud) y Personaje (maná), así la regla "nunca baja de 0 ni pasa
 * del máximo" vive en un solo lugar (DRY, SRP). Quien lo usa pide acciones
 * (consumir, recuperar) en vez de leer y escribir el número.
 */
public final class AtributoVital {

    private final TipoAtributo tipo;
    private int valorActual;
    private int valorMaximo;

    /** Empieza lleno: valor actual = máximo. */
    public AtributoVital(TipoAtributo tipo, int valorMaximo) {
        this.tipo = Objects.requireNonNull(tipo, "El atributo necesita un tipo");
        if (valorMaximo <= 0) {
            throw new IllegalArgumentException("El máximo debe ser positivo: " + valorMaximo);
        }
        this.valorMaximo = valorMaximo;
        this.valorActual = valorMaximo;
    }

    /** Resta hasta llegar a 0 y devuelve cuánto se restó de verdad (0 si la cantidad no es positiva). */
    public int consumir(int cantidad) {
        if (cantidad <= 0) return 0;
        int aplicado = Math.min(cantidad, valorActual);
        valorActual -= aplicado;
        return aplicado;
    }

    /** Suma sin pasar del máximo y devuelve cuánto se sumó de verdad. */
    public int recuperar(int cantidad) {
        if (cantidad <= 0) return 0;
        int aplicado = Math.min(cantidad, valorMaximo - valorActual);
        valorActual += aplicado;
        return aplicado;
    }

    /** Mejora permanente del máximo; el valor actual no cambia. Los topes los valida Evolucion. */
    public void aumentarMaximo(int cantidad) {
        if (cantidad > 0) valorMaximo += cantidad;
    }

    /** true cuando el valor actual llegó a 0. */
    public boolean verificarAgotado() {
        return valorActual == 0;
    }

    /** Vuelve a llenarlo (reaparición o reinicio de nivel). */
    public void restablecer() {
        valorActual = valorMaximo;
    }

    /** true si alcanza para pagar ese costo (habilidades). */
    public boolean verificarSuficiente(int costo) {
        return costo >= 0 && valorActual >= costo;
    }

    public boolean verificarTipo(TipoAtributo otro) {
        return tipo == otro;
    }

    /** Para el HUD y los tests. */
    public int obtenerValorActual() {
        return valorActual;
    }

    public int obtenerValorMaximo() {
        return valorMaximo;
    }
}
