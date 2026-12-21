package pixelacademy.nucleo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import pixelacademy.misiones.GestorGuardado;
import pixelacademy.misiones.GestorMisiones;
import pixelacademy.misiones.Progreso;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.nucleo.DoblesModulos.GestorMisionesDoble;
import pixelacademy.nucleo.DoblesModulos.ControladorNivelDoble;
import pixelacademy.nucleo.DoblesModulos.NivelDoble;
import pixelacademy.nucleo.DoblesModulos.PersonajeDoble;
import pixelacademy.nucleo.DoblesModulos.SistemaCombateDoble;
import pixelacademy.personajes.Apariencia;
import pixelacademy.personajes.Direccion;

import static org.junit.jupiter.api.Assertions.*;

class JuegoTest {
    private static final Apariencia APARIENCIA = new Apariencia("negro", "cafe", "trigueno", "uniforme");

    private BusEventos bus;
    private NivelDoble nivel1;
    private NivelDoble nivel2;
    private NivelDoble nivel3;
    private SistemaCombateDoble combate;
    private GestorMisionesDoble misiones;
    private Juego juego;

    @BeforeEach
    void armarJuego() {
        bus = new BusEventos();
        ControladorNivelDoble controladorNivel = new ControladorNivelDoble();
        nivel1 = new NivelDoble(true, controladorNivel);   // Anexo B.1: al iniciar solo el Nivel 1 está desbloqueado
        nivel2 = new NivelDoble(false, controladorNivel);
        nivel3 = new NivelDoble(false, controladorNivel);
        combate = new SistemaCombateDoble();
        misiones = new GestorMisionesDoble();
        juego = new Juego(bus, List.of(nivel1, nivel2, nivel3), combate, misiones,
                new Progreso(), new GestorGuardado(new GestorMisiones(), new Progreso()), PersonajeDoble::new);
    }

    private PersonajeDoble crearYSeleccionar(String nombre) {
        PersonajeDoble p = (PersonajeDoble) juego.crearPersonaje(nombre, APARIENCIA);
        juego.seleccionarPersonaje(nombre);
        return p;
    }

    // ------------------------------------------------ conexión de módulos (puntos 8 y 9)

    @Test
    void alCrearseSuscribeACombateYMisionesAlBus() {
        EventoJuego e = new EventoJuego(TipoEvento.ENEMIGO_DERROTADO, "estudiante_rival");
        bus.publicar(e);
        assertEquals(List.of(e), combate.eventos);
        assertEquals(List.of(e), misiones.eventos);
    }

    @Test
    void registraSistemaCombateComoReceptorDeHabilitarJefe() {
        assertSame(combate, misiones.receptores.get(TipoRecompensa.HABILITAR_JEFE));
    }

    // ------------------------------------------------ rfcp1 y rfcp3

    @Test
    void creaPersonajeConNombreValido() {
        assertNotNull(juego.crearPersonaje("Andres2026", APARIENCIA));
        assertEquals("", juego.consultarMensaje());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"ab", "nombre con espacio", "Andrés", "simbolo!", "abcdefghijklmnopqrstu"})
    void rechazaNombreInvalido(String nombre) {
        assertNull(juego.crearPersonaje(nombre, APARIENCIA));
        assertEquals(Juego.MSG_NOMBRE_INVALIDO, juego.consultarMensaje());
    }

    @Test
    void rechazaNombreRepetido() {
        juego.crearPersonaje("Andres", APARIENCIA);
        assertNull(juego.crearPersonaje("Andres", APARIENCIA));
    }

    @Test
    void seleccionarUnPersonajeQueNoExisteAvisa() {
        assertNull(juego.seleccionarPersonaje("Nadie"));
        assertEquals(Juego.MSG_SELECCIONAR, juego.consultarMensaje());
    }

    // ------------------------------------------------ rfmn3, rfmn4, rfmn7

    @Test
    void noIniciaNivelSinPersonajeSeleccionado() {
        assertFalse(juego.iniciarNivel(1));
        assertEquals(Juego.MSG_SELECCIONAR, juego.consultarMensaje());
    }

    @Test
    void noIniciaNivelBloqueado() {
        crearYSeleccionar("Andres");
        assertFalse(juego.iniciarNivel(2));
        assertEquals(Juego.MSG_NIVEL_BLOQUEADO, juego.consultarMensaje());
        assertFalse(juego.iniciarNivel(4));
    }

    @Test
    void iniciaNivelDesbloqueadoYUbicaAlPersonajeEnElInicio() {
        crearYSeleccionar("Andres");
        assertTrue(juego.iniciarNivel(1));
        assertEquals(1, nivel1.vecesReubicado);
        assertSame(nivel1, misiones.receptores.get(TipoRecompensa.DESBLOQUEO_ZONA));
    }

    // ------------------------------------------------ rfmn11

    @Test
    void reiniciarSinNivelAvisa() {
        juego.reiniciarNivel();
        assertEquals(Juego.MSG_SIN_NIVEL, juego.consultarMensaje());
    }

    @Test
    void reiniciarRestableceElNivelYReubica() {
        crearYSeleccionar("Andres");
        juego.iniciarNivel(1);
        juego.reiniciarNivel();
        assertEquals(1, nivel1.vecesReiniciado);
        assertEquals(2, nivel1.vecesReubicado);
    }

    // ------------------------------------------------ rfmn8, rfmn10 (RN-41)

    @Test
    void laDerrotaMuestraMensajeYReapareceEnElInicio() {
        crearYSeleccionar("Andres");
        juego.iniciarNivel(1);
        bus.publicar(new EventoJuego(TipoEvento.PERSONAJE_DERROTADO, "andres"));
        assertEquals(Juego.MSG_DERROTA, juego.consultarMensaje());
        assertEquals(2, nivel1.vecesReubicado);
    }

    // ------------------------------------------------ rfmn5, rfmn9, RN-42

    @Test
    void jefeDerrotadoDeclaraVictoriaCompletaYDesbloqueaElSiguiente() {
        crearYSeleccionar("Andres");
        juego.iniciarNivel(1);
        nivel1.victoria = true;

        bus.publicar(new EventoJuego(TipoEvento.JEFE_DERROTADO, "profesor_programacion"));

        assertEquals(Juego.MSG_VICTORIA, juego.consultarMensaje());
        assertEquals(1, nivel1.vecesCompletado);
        assertTrue(nivel2.verificarIngreso());
        assertTrue(juego.iniciarNivel(2));
    }

    @Test
    void sinCondicionDeVictoriaNoSeDeclara() {
        crearYSeleccionar("Andres");
        juego.iniciarNivel(1);
        bus.publicar(new EventoJuego(TipoEvento.JEFE_DERROTADO, "profesor_programacion"));
        assertEquals(0, nivel1.vecesCompletado);
        assertNotEquals(Juego.MSG_VICTORIA, juego.consultarMensaje());
    }

    @Test
    void victoriaEnElUltimoNivelNoFalla() {
        nivel3.desbloquear();
        crearYSeleccionar("Andres");
        juego.iniciarNivel(3);
        nivel3.victoria = true;
        bus.publicar(new EventoJuego(TipoEvento.JEFE_DERROTADO, "director_universidad"));
        assertEquals(1, nivel3.vecesCompletado);
    }

    // ------------------------------------------------ v5: iniciarJuego y finalizarJuego

    private void ganarNivel(int numero, NivelDoble nivel, String jefe) {
        nivel.desbloquear();
        juego.iniciarNivel(numero);
        nivel.victoria = true;
        bus.publicar(new EventoJuego(TipoEvento.JEFE_DERROTADO, jefe));
    }

    @Test
    void alCompletarLosTresNivelesElJuegoTermina() {
        crearYSeleccionar("Andres");
        ganarNivel(1, nivel1, "profesor_programacion");
        assertFalse(juego.verificarTerminado());
        ganarNivel(2, nivel2, "ingeniero_experto");
        assertFalse(juego.verificarTerminado());
        ganarNivel(3, nivel3, "director_universidad");

        assertTrue(juego.verificarTerminado());
        assertEquals(Juego.MSG_FIN, juego.consultarMensaje());
    }

    @Test
    void finalizarJuegoNoHaceNadaSiFaltanNiveles() {
        crearYSeleccionar("Andres");
        ganarNivel(1, nivel1, "profesor_programacion");
        juego.finalizarJuego();
        assertFalse(juego.verificarTerminado());
        assertEquals(Juego.MSG_VICTORIA, juego.consultarMensaje());
    }

    @Test
    void conElJuegoTerminadoLasAccionesSeIgnoran() {
        PersonajeDoble p = crearYSeleccionar("Andres");
        ganarNivel(1, nivel1, "profesor_programacion");
        ganarNivel(2, nivel2, "ingeniero_experto");
        ganarNivel(3, nivel3, "director_universidad");
        int saltosAntes = p.saltos;

        juego.ejecutarAccion(AccionJugador.SALTAR);
        juego.ejecutarAccion(AccionJugador.MOVER_DERECHA);
        juego.actualizar(0.1f);

        assertEquals(saltosAntes, p.saltos);
        assertTrue(p.movimientos.isEmpty());
    }

    @Test
    void iniciarJuegoDejaUnaPartidaLimpia() {
        crearYSeleccionar("Andres");
        juego.iniciarNivel(1);
        juego.pausar();
        juego.iniciarNivel(7);   // deja el mensaje "Nivel bloqueado"

        juego.iniciarJuego();

        assertFalse(juego.estaEnPausa());
        assertFalse(juego.verificarTerminado());
        assertNull(juego.getNivelActual());
        assertEquals("", juego.consultarMensaje());
    }

    @Test
    void otrosEventosNoCambianElEstado() {
        crearYSeleccionar("Andres");
        juego.iniciarNivel(1);
        bus.publicar(new EventoJuego(TipoEvento.OBJETO_OBTENIDO, "bebida_energetica"));
        assertEquals("", juego.consultarMensaje());
    }

    // ------------------------------------------------ acciones, pausa y bucle

    @Test
    void losMovimientosSeAplicanEnActualizar() {
        PersonajeDoble p = crearYSeleccionar("Andres");
        juego.iniciarNivel(1);
        juego.ejecutarAccion(AccionJugador.MOVER_DERECHA);
        juego.ejecutarAccion(AccionJugador.MOVER_DERECHA);
        assertTrue(p.movimientos.isEmpty(), "todavía no pasó el fotograma");

        juego.actualizar(0.016f);

        assertEquals(List.of(Direccion.DERECHA), p.movimientos, "una vez por fotograma");
        assertEquals(0.016f, p.tiempoRecargas, 1e-6);
    }

    @Test
    void saltarYHabilidadesSeDelegan() {
        PersonajeDoble p = crearYSeleccionar("Andres");
        juego.iniciarNivel(1);
        juego.ejecutarAccion(AccionJugador.SALTAR);
        juego.ejecutarAccion(AccionJugador.HABILIDAD_3);
        assertEquals(1, p.saltos);
        assertEquals(List.of(3), p.habilidades);
    }

    @Test
    void enPausaNadaAvanza() {
        PersonajeDoble p = crearYSeleccionar("Andres");
        juego.iniciarNivel(1);
        juego.ejecutarAccion(AccionJugador.PAUSAR);
        assertTrue(juego.estaEnPausa());

        juego.ejecutarAccion(AccionJugador.MOVER_ARRIBA);
        juego.ejecutarAccion(AccionJugador.SALTAR);
        juego.actualizar(1f);

        assertTrue(p.movimientos.isEmpty());
        assertEquals(0, p.saltos);
        assertEquals(0f, p.tiempoRecargas);

        juego.ejecutarAccion(AccionJugador.PAUSAR);
        assertFalse(juego.estaEnPausa());
    }

    @Test
    void pausarYReanudar() {
        juego.pausar();
        assertTrue(juego.estaEnPausa());
        juego.reanudar();
        assertFalse(juego.estaEnPausa());
    }

    @Test
    void sinNivelEnCursoLasAccionesSeIgnoran() {
        PersonajeDoble p = crearYSeleccionar("Andres");
        juego.ejecutarAccion(AccionJugador.MOVER_ARRIBA);
        juego.actualizar(1f);
        assertTrue(p.movimientos.isEmpty());
    }
}
