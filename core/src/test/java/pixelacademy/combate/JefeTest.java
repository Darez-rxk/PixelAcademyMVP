package pixelacademy.combate;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pixelacademy.combate.Dobles.*;

class JefeTest {
    private BusDoble bus;
    private CombatienteDoble jugador;

    @BeforeEach
    void preparar() {
        bus = new BusDoble();
        jugador = new CombatienteDoble(100, 10, 5, new Vector2(50, 0), 0.40f);
    }

    @Test
    void unJefeSinHabilitarNoRecibeDanioNiActua_RN31() {
        Jefe jefe = Dobles.profesor(bus, true);
        assertFalse(jefe.estaHabilitado());
        jefe.recibirAtaque(100);
        assertEquals(180, jefe.getSaludActual());
        jefe.actualizarComportamiento(0.016f, jugador);
        jefe.actualizarComportamiento(0.016f, jugador);
        assertEquals(100, jugador.getSaludActual());
    }

    @Test
    void habilitarLoActivaConSaludMaxima_rfjf13() {
        Jefe jefe = Dobles.profesor(bus, true);
        jefe.habilitar();
        jefe.habilitar();
        assertTrue(jefe.estaHabilitado());
        jefe.recibirAtaque(16); // 16 - 6 = 10
        assertEquals(170, jefe.getSaludActual());
    }

    @Test
    void sinMisionPreviaEstaHabilitadoDesdeElInicio() {
        assertTrue(Dobles.profesor(bus, false).estaHabilitado());
    }

    @Test
    void pasaAFase2AlLlegarAl50PorCiento_RN30() {
        Jefe jefe = Dobles.profesor(bus, false);
        jefe.recibirDanio(89);              // 91/180 = 50,6 %
        assertFalse(jefe.verificarFaseDos());
        assertEquals(1, jefe.getFase());
        jefe.recibirDanio(1);               // 90/180 = 50 %
        assertTrue(jefe.verificarFaseDos());
        assertEquals(2, jefe.getFase());
    }

    @Test
    void enFase2LaRecargaDeLaEspecialBaja25PorCiento_RN30() {
        Jefe jefe = Dobles.profesor(bus, false);
        jefe.recibirDanio(90);
        HabilidadEnemigo especial = jefe.habilidadEspecial();
        especial.activar();
        especial.actualizarRecarga(2.25f);  // 3,0 s × 0,75
        assertTrue(especial.verificarRecarga());
    }

    @Test
    void enFase2UsaLaHabilidadDefinitiva() {
        Jefe jefe = Dobles.profesor(bus, false);
        jefe.recibirDanio(90);
        assertTrue(jefe.usarHabilidadEspecial(jugador)); // definitiva: piso(16 × 1,5) - 5 = 19
        assertEquals(81, jugador.getSaludActual());
        assertTrue(jefe.usarHabilidadEspecial(jugador)); // definitiva en recarga: especial 16 - 5 = 11
        assertEquals(70, jugador.getSaludActual());
        assertFalse(jefe.usarHabilidadEspecial(jugador), "las dos en recarga");
    }

    @Test
    void enFase1NoUsaLaDefinitiva() {
        Jefe jefe = Dobles.profesor(bus, false);
        assertTrue(jefe.usarHabilidadEspecial(jugador));
        assertEquals(89, jugador.getSaludActual());     // 16 - 5
        assertFalse(jefe.usarHabilidadEspecial(jugador));
    }

    @Test
    void derrotaPublicaUnEventoYDejaElBotinCompleto_rfjf15() {
        Jefe jefe = Dobles.profesor(bus, false);
        jefe.recibirDanio(500);
        jefe.recibirDanio(500);
        assertFalse(jefe.verificarVida());
        assertEquals(1, bus.publicados.size());
        assertEquals(List.of("llave_mecanica", "manual_algoritmos"), jefe.botinPendiente());
    }

    @Test
    void unJefeDerrotadoSigueDerrotadoTrasLaReaparicion_RN33() {
        Jefe jefe = Dobles.profesor(bus, false);
        jefe.recibirDanio(500);
        jefe.reiniciar();
        assertFalse(jefe.verificarVida());
    }

    @Test
    void unJefeVivoVuelveAFase1ConSaludMaxima() {
        Jefe jefe = Dobles.profesor(bus, false);
        jefe.recibirDanio(100);
        jefe.reiniciar();
        assertEquals(1, jefe.getFase());
        assertEquals(180, jefe.getSaludActual());
    }

    @Test
    void elReinicioCompletoReviveAlJefe_RN33() {
        Jefe jefe = Dobles.profesor(bus, false);
        jefe.recibirDanio(500);
        jefe.reiniciarCompleto();
        assertTrue(jefe.verificarVida());
        assertEquals(180, jefe.getSaludActual());
        assertEquals(1, jefe.getFase());
    }
}
