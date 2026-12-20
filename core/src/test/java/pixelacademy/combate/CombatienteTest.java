package pixelacademy.combate;

import static org.junit.jupiter.api.Assertions.*;

import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.Test;
import pixelacademy.combate.Dobles.CombatienteDoble;

class CombatienteTest {

    private CombatienteDoble nuevo(int salud, int ataque, int defensa) {
        return new CombatienteDoble(salud, ataque, defensa, new Vector2(), 0.40f);
    }

    @Test
    void recibirAtaqueRestaDefensa_RN22() {
        CombatienteDoble c = nuevo(40, 0, 2);
        c.recibirAtaque(10);
        assertEquals(32, c.getSaludActual());
    }

    @Test
    void todoImpactoHaceAlMenosUnPunto_RN22() {
        CombatienteDoble c = nuevo(40, 0, 30);
        c.recibirAtaque(10);
        assertEquals(39, c.getSaludActual());
    }

    @Test
    void laSaludNoBajaDeCeroYLaDerrotaSeDeclaraUnaVez_RN32() {
        CombatienteDoble c = nuevo(10, 0, 0);
        c.recibirDanio(25);
        c.recibirDanio(5);
        c.recibirAtaque(50);
        assertEquals(0, c.getSaludActual());
        assertFalse(c.verificarVida());
        assertEquals(1, c.derrotas);
    }

    @Test
    void danioPorcentualUsaLaSaludMaxima_RN08() {
        CombatienteDoble c = nuevo(100, 0, 5);
        c.recibirDanioPorcentual(0.15f);
        assertEquals(85, c.getSaludActual(), "el daño porcentual no pasa por la defensa");
    }

    @Test
    void atacarRespetaLaRecarga_rfhc12() {
        CombatienteDoble atacante = nuevo(100, 10, 0);
        CombatienteDoble objetivo = nuevo(40, 0, 2);
        atacante.atacar(objetivo);
        atacante.atacar(objetivo);
        assertEquals(32, objetivo.getSaludActual(), "el segundo ataque está en recarga");
        assertFalse(atacante.puedeAtacar());
        atacante.actualizarRecarga(0.39f);
        assertFalse(atacante.puedeAtacar());
        atacante.actualizarRecarga(0.01f);
        assertTrue(atacante.puedeAtacar());
        atacante.atacar(objetivo);
        assertEquals(24, objetivo.getSaludActual());
    }

    @Test
    void unDerrotadoNoAtacaNiEsAtacado() {
        CombatienteDoble atacante = nuevo(100, 10, 0);
        CombatienteDoble objetivo = nuevo(1, 0, 0);
        objetivo.recibirDanio(1);
        atacante.atacar(objetivo);
        assertTrue(atacante.puedeAtacar(), "no gasta la recarga contra un derrotado");
        objetivo.atacar(atacante);
        assertEquals(100, atacante.getSaludActual());
    }

    @Test
    void curarSoloBajoElMaximoYNuncaLoSupera_RN02() {
        CombatienteDoble c = nuevo(100, 0, 0);
        assertEquals(0, c.curar(10), "con salud llena no cura");
        c.recibirDanio(30);
        assertEquals(30, c.curar(50), "devuelve solo lo que recuperó de verdad");
        assertEquals(100, c.getSaludActual());
        c.recibirDanio(100);
        assertEquals(0, c.curar(10), "derrotado no cura");
    }

    @Test
    void lasSubclasesVenLaMismaSaludQueUsaCombatiente_v5() {
        CombatienteDoble c = nuevo(100, 0, 0);
        c.salud().aumentarMaximo(20);
        assertEquals(120, c.getSaludMaxima());
        c.recibirDanio(30);
        assertEquals(70, c.salud().obtenerValorActual());
    }

    @Test
    void recibirDanioDevuelveElDanioAplicado_v5() {
        CombatienteDoble c = nuevo(40, 0, 0);
        assertEquals(15, c.recibirDanio(15));
        assertEquals(25, c.recibirDanio(99), "no descuenta más de lo que queda");
        assertEquals(0, c.recibirDanio(10), "derrotado ya no recibe daño");
        assertEquals(0, nuevo(40, 0, 0).recibirDanio(-3));
    }

    @Test
    void ampliarYRestablecer_rfen4() {
        CombatienteDoble c = nuevo(100, 0, 0);
        c.ampliar(20);
        assertEquals(120, c.getSaludMaxima());
        c.recibirDanio(200);
        c.restablecerEn(new Vector2(5, 6));
        assertTrue(c.verificarVida());
        assertEquals(120, c.getSaludActual());
        assertEquals(new Vector2(5, 6), c.getPosicion());
    }

    @Test
    void desplazarYDistancia() {
        CombatienteDoble a = nuevo(10, 0, 0);
        CombatienteDoble b = new CombatienteDoble(10, 0, 0, new Vector2(30, 40), 0f);
        assertEquals(50f, a.distanciaA(b), 0.001f);
        a.mover(new Vector2(3, 4), 10f);
        assertEquals(new Vector2(6, 8), a.getPosicion());
    }

    @Test
    void estaEnRangoDeUnaPosicion_v4() {
        CombatienteDoble c = new CombatienteDoble(10, 0, 0, new Vector2(30, 40), 0f);
        assertTrue(c.estaEnRango(new Vector2(), 50f));
        assertFalse(c.estaEnRango(new Vector2(), 49.9f));
        assertFalse(c.estaEnRango(null, 100f));
    }

    @Test
    void porcentajeSaludYCopiaDePosicion() {
        CombatienteDoble c = nuevo(200, 0, 0);
        c.recibirDanio(50);
        assertEquals(0.75f, c.porcentaje(), 0.0001f);
        c.getPosicion().set(999, 999);
        assertEquals(new Vector2(), c.getPosicion(), "getPosicion devuelve una copia");
    }

    @Test
    void rechazaValoresInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> nuevo(0, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> nuevo(10, -1, 1));
    }
}
