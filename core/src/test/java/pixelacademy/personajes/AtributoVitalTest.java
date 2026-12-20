package pixelacademy.personajes;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AtributoVitalTest {

    @Test
    void empiezaLleno() {
        AtributoVital salud = new AtributoVital(TipoAtributo.SALUD, 100);
        assertEquals(100, salud.obtenerValorActual());
        assertEquals(100, salud.obtenerValorMaximo());
        assertFalse(salud.verificarAgotado());
        assertTrue(salud.verificarTipo(TipoAtributo.SALUD));
    }

    @Test
    void consumirNoBajaDeCeroYDevuelveLoAplicado() {
        AtributoVital mana = new AtributoVital(TipoAtributo.MANA, 20);
        assertEquals(15, mana.consumir(15));
        assertEquals(5, mana.consumir(10));
        assertTrue(mana.verificarAgotado());
        assertEquals(0, mana.consumir(-3));
    }

    @Test
    void recuperarNoPasaDelMaximo() {
        AtributoVital salud = new AtributoVital(TipoAtributo.SALUD, 100);
        salud.consumir(30);
        assertEquals(30, salud.recuperar(50));
        assertEquals(100, salud.obtenerValorActual());
        assertEquals(0, salud.recuperar(0));
    }

    @Test
    void aumentarMaximoNoCambiaElActualYRestablecerLlena() {
        AtributoVital mana = new AtributoVital(TipoAtributo.MANA, 20);
        mana.consumir(20);
        mana.aumentarMaximo(5);
        assertEquals(25, mana.obtenerValorMaximo());
        assertEquals(0, mana.obtenerValorActual());
        mana.restablecer();
        assertEquals(25, mana.obtenerValorActual());
    }

    @Test
    void verificarSuficiente() {
        AtributoVital mana = new AtributoVital(TipoAtributo.MANA, 6);
        assertTrue(mana.verificarSuficiente(6));
        assertFalse(mana.verificarSuficiente(7));
        assertFalse(mana.verificarSuficiente(-1));
    }

    @Test
    void rechazaDatosInvalidos() {
        assertThrows(NullPointerException.class, () -> new AtributoVital(null, 10));
        assertThrows(IllegalArgumentException.class, () -> new AtributoVital(TipoAtributo.SALUD, 0));
    }
}
