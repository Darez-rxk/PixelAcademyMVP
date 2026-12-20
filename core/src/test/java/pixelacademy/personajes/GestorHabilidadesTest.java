package pixelacademy.personajes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pixelacademy.misiones.Recompensa;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.nucleo.TipoEvento;

@DisplayName("GestorHabilidades (rfh12, rfh13, rfep20, RN-07)")
class GestorHabilidadesTest {
    private BusEventosEspia bus;
    private GestorHabilidades gestor;

    @BeforeEach
    void crear() {
        bus = new BusEventosEspia();
        gestor = new GestorHabilidades(bus);
    }

    private static Recompensa poder(String idHabilidad) {
        return new Recompensa("rec_" + idHabilidad, TipoRecompensa.PODER, idHabilidad, 1);
    }

    @Test
    void noSeEquipaUnaHabilidadQueNoEstaDesbloqueada() {
        assertFalse(gestor.equipar(new DobleSalto(), 1));
    }

    @Test
    void seEquipaUnaHabilidadDesbloqueadaEnUnaRanuraLibre() {
        gestor.desbloquear(new DobleSalto());
        assertTrue(gestor.equipar(new DobleSalto(), 1));
    }

    @Test
    void noSeEquipaDosVeces() {
        gestor.desbloquear(new DobleSalto());
        assertTrue(gestor.equipar(new DobleSalto(), 1));
        assertFalse(gestor.equipar(new DobleSalto(), 2), "La habilidad ya está equipada");
    }

    @Test
    void soloExistenLasRanurasUnoDosYTres() {
        gestor.desbloquear(new DobleSalto());
        assertFalse(gestor.equipar(new DobleSalto(), 0));
        assertFalse(gestor.equipar(new DobleSalto(), 4));
    }

    @Test
    void unaRanuraOcupadaNoSeReemplaza() {
        gestor.desbloquear(new DobleSalto());
        gestor.desbloquear(new CarreraVeloz());
        gestor.equipar(new DobleSalto(), 1);
        assertFalse(gestor.equipar(new CarreraVeloz(), 1));
        assertTrue(gestor.equipar(new CarreraVeloz(), 2));
    }

    @Test
    void desbloquearDosVecesNoDuplica() {
        gestor.desbloquear(new DobleSalto());
        gestor.desbloquear(new DobleSalto());
        gestor.equipar(new DobleSalto(), 1);
        assertFalse(gestor.equipar(new DobleSalto(), 2));
    }

    @Test
    void activarUnaRanuraVaciaDevuelveFalse() {
        Personaje personaje = new Personaje(new InventarioDoble(0), "Lia", null, bus);
        assertFalse(gestor.activar(1, personaje));
        assertFalse(gestor.activar(7, personaje));
    }

    @Test
    void unPoderDesbloqueaLaHabilidadYPublicaElEvento() {
        assertTrue(gestor.recibirRecompensa(poder(CarreraVeloz.ID)));
        assertEquals(1, bus.vecesPublicado(TipoEvento.PODER_DESBLOQUEADO, CarreraVeloz.ID));
        assertTrue(gestor.equipar(CarreraVeloz.ID, 3));
    }

    @Test
    void unPoderRepetidoSeConfirmaSinDuplicarNiRepublicar() {
        gestor.recibirRecompensa(poder(DobleSalto.ID));
        assertTrue(gestor.recibirRecompensa(poder(DobleSalto.ID)));
        assertEquals(1, bus.totalPublicados());
    }

    @Test
    void unPoderDesconocidoOUnaRecompensaDeOtroTipoSeRechazan() {
        assertFalse(gestor.recibirRecompensa(poder("volar")));
        assertFalse(gestor.recibirRecompensa(new Recompensa("r1", TipoRecompensa.EXPERIENCIA, "", 50)));
        assertFalse(gestor.recibirRecompensa(null));
        assertEquals(0, bus.totalPublicados());
    }
}
