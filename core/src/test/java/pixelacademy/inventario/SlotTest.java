package pixelacademy.inventario;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SlotTest {
    private final CatalogoObjetos catalogo = Catalogos.real();

    @Test
    void empiezaVacioYGuardaUnObjeto() {
        Slot slot = new Slot();
        assertTrue(slot.verificarVacio());
        assertTrue(slot.agregar(catalogo.crearObjeto("bebida_energetica")));
        assertFalse(slot.verificarVacio());
    }

    @Test
    void apilaConsumiblesDelMismoIdHastaDiez() {
        Slot slot = new Slot();
        for (int i = 0; i < 10; i++) {
            assertTrue(slot.agregar(catalogo.crearObjeto("bebida_energetica")));
        }
        assertFalse(slot.verificarApilamiento(catalogo.crearObjeto("bebida_energetica")));
        assertFalse(slot.agregar(catalogo.crearObjeto("bebida_energetica")));
    }

    @Test
    void noMezclaObjetosDistintos() {
        Slot slot = new Slot();
        slot.agregar(catalogo.crearObjeto("bebida_energetica"));
        assertFalse(slot.agregar(catalogo.crearObjeto("cafe_politico")));
    }

    @Test
    void armasHerramientasYLlavesOcupanUnEspacioPorUnidad() {
        for (String id : new String[] {"manual_algoritmos", "herramienta_laboratorio", "llave_mecanica", "sello_excelencia_epn"}) {
            Slot slot = new Slot();
            slot.agregar(catalogo.crearObjeto(id));
            assertFalse(slot.agregar(catalogo.crearObjeto(id)), id);
        }
    }

    @Test
    void quitarUnidadLiberaElEspacioAlLlegarACero() {
        Slot slot = new Slot();
        slot.agregar(catalogo.crearObjeto("bebida_energetica"));
        slot.agregar(catalogo.crearObjeto("bebida_energetica"));
        slot.quitarUnidad();
        assertFalse(slot.verificarVacio());
        slot.quitarUnidad();
        assertTrue(slot.verificarVacio());
    }

    @Test
    void vaciarEliminaTodasLasUnidades() {
        Slot slot = new Slot();
        slot.agregar(catalogo.crearObjeto("bebida_energetica"));
        slot.agregar(catalogo.crearObjeto("bebida_energetica"));
        slot.vaciar();
        assertTrue(slot.verificarVacio());
    }

    @Test
    void laCopiaNoAfectaAlOriginal() {
        Slot slot = new Slot();
        slot.agregar(catalogo.crearObjeto("bebida_energetica"));
        Slot copia = slot.copia();
        copia.vaciar();
        assertFalse(slot.verificarVacio());
    }
}
