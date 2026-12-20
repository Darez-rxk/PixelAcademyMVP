package pixelacademy.personajes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import com.badlogic.gdx.math.Vector2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pixelacademy.misiones.Recompensa;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.nucleo.TipoEvento;

class PersonajeTest {
    private static final float FOTOGRAMA = 1f / 60f;

    private BusEventosEspia bus;
    private InventarioDoble inventario;
    private Personaje personaje;

    @BeforeEach
    void crearPersonaje() {
        bus = new BusEventosEspia();
        inventario = new InventarioDoble(7);
        personaje = new Personaje(inventario, "Andres01", new Apariencia("negro", "cafe", "trigueña", "uniforme"), bus);
    }

    /** Deja pasar el tiempo en fotogramas de 1/60 s, como lo haría el bucle del juego. */
    private void avanzar(float segundos) {
        int fotogramas = Math.round(segundos / FOTOGRAMA);
        for (int i = 0; i < fotogramas; i++) {
            personaje.actualizarRecarga(FOTOGRAMA);
        }
    }

    private void derrotar() {
        personaje.recibirDanio(1000);
    }

    @Nested
    @DisplayName("Creación (rfcp4, RN-01)")
    class Creacion {
        @Test
        void iniciaConManaVeinteYAccionesHabilitadas() {
            assertEquals(20, personaje.getManaActual());
            assertEquals(20, personaje.getManaMaximo());
            assertTrue(personaje.puedeActuar());
            assertEquals("Andres01", personaje.getNombre());
        }

        @Test
        void iniciaConSaludCienAguantaNoventaYNueveDeDanio() {
            personaje.recibirDanio(99);
            assertTrue(personaje.puedeActuar());
            avanzar(Personaje.INVULNERABILIDAD_TRAS_IMPACTO);
            personaje.recibirDanio(1);
            assertFalse(personaje.puedeActuar());
        }

        @Test
        void lasFabricasDelDiagramaCreanPersonajeYApariencia() {
            Apariencia apariencia = Apariencia.crearApariencia("rojo", null, "clara", "deportiva");
            assertTrue(apariencia.tieneRasgos("rojo", Apariencia.POR_DEFECTO, "clara", "deportiva"));
            Personaje creado = Personaje.crearPersonaje("Lia", apariencia, bus, null);
            assertEquals("Lia", creado.getNombre());
            assertEquals(20, creado.getManaActual());
        }

        @Test
        void sinAparienciaUsaLaPorDefecto() {
            Personaje sinApariencia = new Personaje(inventario, "Sofia", null, bus);
            assertTrue(sinApariencia.puedeActuar());
        }
    }

    @Nested
    @DisplayName("Daño y derrota (rfa5, rfa7, rfa8, RN-24, RN-25)")
    class DanioYDerrota {
        @Test
        void alLlegarACeroQuedaDerrotadoYLoPublicaUnaSolaVez() {
            derrotar();
            derrotar();
            assertFalse(personaje.verificarVida());
            assertFalse(personaje.puedeActuar());
            assertEquals(1, bus.vecesPublicado(TipoEvento.PERSONAJE_DERROTADO, "andres01"));
        }

        @Test
        void tras_un_impacto_ignora_danio_durante_0_60_segundos() {
            personaje.recibirDanio(50);
            personaje.recibirDanio(50);
            assertTrue(personaje.puedeActuar(), "el segundo golpe llegó durante la invulnerabilidad");
            avanzar(0.60f);
            personaje.recibirDanio(50);
            assertFalse(personaje.puedeActuar());
        }

        @Test
        void danioCeroONegativoNoActivaInvulnerabilidad() {
            personaje.recibirDanio(0);
            personaje.recibirDanio(-5);
            assertFalse(personaje.estaInvulnerable());
        }

        @Test
        void derrotadoNoPuedeMoverseNiSaltarNiInteractuar() {
            Vector2 antes = personaje.getPosicion();
            InteractuableEspia puerta = new InteractuableEspia();
            derrotar();
            personaje.mover(Direccion.DERECHA, 1f);
            personaje.saltar();
            personaje.interactuar(puerta);
            assertEquals(antes, personaje.getPosicion());
            assertFalse(personaje.estaEnElAire());
            assertEquals(0, puerta.interacciones());
        }
    }

    @Nested
    @DisplayName("Recuperación (rfa6, rfa10)")
    class Recuperacion {
        @Test
        void conSaludLlenaNoSeAplicaLaCuracion() {
            assertFalse(personaje.recuperar(TipoAtributo.SALUD, 25));
        }

        @Test
        void conSaludBajaSeAplicaLaCuracion() {
            personaje.recibirDanio(30);
            assertTrue(personaje.recuperar(TipoAtributo.SALUD, 25));
        }

        @Test
        void derrotadoNoSeCura() {
            derrotar();
            assertFalse(personaje.recuperar(TipoAtributo.SALUD, 25));
        }

        @Test
        void conManaLlenoNoSeAplica() {
            assertFalse(personaje.recuperar(TipoAtributo.MANA, 5));
        }

        @Test
        void elManaRecuperadoNoSuperaElMaximo() {
            personaje.consumirMana(3);
            assertTrue(personaje.recuperar(TipoAtributo.MANA, 10));
            assertEquals(20, personaje.getManaActual());
        }

        @Test
        void cantidadNoPositivaSeRechaza() {
            personaje.consumirMana(10);
            assertFalse(personaje.recuperar(TipoAtributo.MANA, 0));
            assertFalse(personaje.recuperar(null, 5));
        }
    }

    @Nested
    @DisplayName("Evolución (rfep16, rfep17, rfep19, RN-06)")
    class MejorasPermanentes {
        @Test
        void tonicoDeVitalidadSubeLaSaludMaximaHastaDoscientos() {
            for (int i = 0; i < 5; i++) {
                assertTrue(personaje.aplicarEvolucion(TipoAtributo.SALUD, 20), "mejora " + (i + 1));
            }
            assertFalse(personaje.aplicarEvolucion(TipoAtributo.SALUD, 20), "200 es el tope");
        }

        @Test
        void conSaludMaximaMejoradaSePuedeCurarHastaElNuevoMaximo() {
            personaje.aplicarEvolucion(TipoAtributo.SALUD, 20);   // máximo 120, actual 100
            assertTrue(personaje.recuperar(TipoAtributo.SALUD, 50));
            avanzar(Personaje.INVULNERABILIDAD_TRAS_IMPACTO);
            personaje.recibirDanio(119);
            assertTrue(personaje.puedeActuar(), "la salud actual llegó a 120");
        }

        @Test
        void esenciaDeManaSubeElManaMaximoHastaCincuenta() {
            for (int i = 0; i < 6; i++) {
                assertTrue(personaje.aplicarEvolucion(TipoAtributo.MANA, 5));
            }
            assertEquals(50, personaje.getManaMaximo());
            assertFalse(personaje.aplicarEvolucion(TipoAtributo.MANA, 5));
            assertEquals(50, personaje.getManaMaximo());
        }
    }

    @Nested
    @DisplayName("Maná para habilidades (rfh15, RN-03)")
    class ConsumoDeMana {
        @Test
        void descuentaCuandoAlcanza() {
            assertTrue(personaje.consumirMana(20));
            assertEquals(0, personaje.getManaActual());
        }

        @Test
        void conManaInsuficienteNoModificaElMana() {
            assertFalse(personaje.consumirMana(21));
            assertEquals(20, personaje.getManaActual());
        }

        @Test
        void derrotadoNoConsume() {
            derrotar();
            assertFalse(personaje.consumirMana(1));
        }
    }

    @Nested
    @DisplayName("Reaparición (rfa9, RN-41)")
    class Reaparicion {
        @Test
        void derrotadoReapareceConSaludYManaLlenosEnElPuntoDeInicio() {
            personaje.consumirMana(15);
            derrotar();
            Vector2 inicio = new Vector2(64, 32);
            personaje.reaparecer(inicio);
            assertTrue(personaje.puedeActuar());
            assertEquals(20, personaje.getManaActual());
            assertEquals(inicio, personaje.getPosicion());
            personaje.recibirDanio(99);
            assertTrue(personaje.puedeActuar(), "la salud volvió a 100");
        }

        @Test
        void sinParametroReapareceEnElUltimoPuntoDeInicio() {
            derrotar();
            personaje.reaparecer(new Vector2(64, 32));
            personaje.ubicarEn(new Vector2(300, 300));
            avanzar(Personaje.INVULNERABILIDAD_TRAS_IMPACTO);
            derrotar();
            personaje.reaparecer();
            assertTrue(personaje.puedeActuar());
            assertEquals(new Vector2(64, 32), personaje.getPosicion());
        }

        @Test
        void sinDerrotaNoCambiaNada() {
            personaje.consumirMana(15);
            personaje.reaparecer(new Vector2(64, 32));
            assertEquals(5, personaje.getManaActual());
            assertEquals(new Vector2(), personaje.getPosicion());
        }

        @Test
        void conservaLasMejorasYPuedeVolverASerDerrotadoYNotificado() {
            personaje.aplicarEvolucion(TipoAtributo.MANA, 5);
            derrotar();
            personaje.reaparecer(new Vector2());
            assertEquals(25, personaje.getManaActual());
            derrotar();
            assertEquals(2, bus.vecesPublicado(TipoEvento.PERSONAJE_DERROTADO, "andres01"));
        }
    }

    @Nested
    @DisplayName("Movimiento y salto (MVP)")
    class Movimiento {
        @Test
        void avanzaLaVelocidadBasePorSegundoEnCadaDireccion() {
            personaje.mover(Direccion.DERECHA, 1f);
            assertEquals(new Vector2(150, 0), personaje.getPosicion());
            personaje.mover(Direccion.ARRIBA, 0.5f);
            assertEquals(new Vector2(150, 75), personaje.getPosicion());
            personaje.mover(Direccion.IZQUIERDA, 1f);
            personaje.mover(Direccion.ABAJO, 0.5f);
            assertEquals(new Vector2(0, 0), personaje.getPosicion());
        }

        @Test
        void deltaNoPositivoNoMueve() {
            personaje.mover(Direccion.DERECHA, 0f);
            personaje.mover(Direccion.DERECHA, -1f);
            personaje.mover(null, 1f);
            assertEquals(new Vector2(), personaje.getPosicion());
        }

        @Test
        void calcularSiguientePosicionNoMueveAlPersonaje() {
            Vector2 siguiente = personaje.calcularSiguientePosicion(Direccion.ARRIBA, 0.5f);
            assertEquals(new Vector2(0, 75), siguiente);
            assertEquals(new Vector2(), personaje.getPosicion());
        }

        @Test
        void derrotadoSuSiguientePosicionEsLaActual() {
            derrotar();
            assertEquals(new Vector2(), personaje.calcularSiguientePosicion(Direccion.DERECHA, 1f));
        }

        @Test
        void ubicarEnMueveSinTocarSaludNiMana() {
            personaje.consumirMana(5);
            personaje.recibirDanio(40);
            personaje.ubicarEn(new Vector2(320, 96));
            assertTrue(new Vector2(320, 96).epsilonEquals(personaje.getPosicion(), 0.001f));
            assertEquals(15, personaje.getManaActual());
            assertEquals(60, personaje.getSaludActual());
        }

        @Test
        void derrotadoNoSeUbica() {
            derrotar();
            personaje.ubicarEn(new Vector2(10, 10));
            assertEquals(new Vector2(), personaje.getPosicion());
        }

        @Test
        void saltaYAterrizaTrasLaDuracionDelSalto() {
            personaje.saltar();
            assertTrue(personaje.estaEnElAire());
            avanzar(Personaje.DURACION_SALTO);
            assertFalse(personaje.estaEnElAire());
        }
    }

    @Nested
    @DisplayName("Habilidades desde el personaje (rfh12 a rfh14, rfep20)")
    class Habilidades {
        private void desbloquearYEquipar(String id, int ranura) {
            Recompensa poder = new Recompensa("rec_" + id, TipoRecompensa.PODER, id, 1);
            GestorMisionesEspia misiones = new GestorMisionesEspia();
            personaje.registrarReceptores(misiones);
            assertTrue(poder.entregarA(misiones.receptorDe(TipoRecompensa.PODER)));
            assertTrue(personaje.equiparHabilidad(id, ranura));
        }

        @Test
        void sinHabilidadEquipadaNoHaceNada() {
            assertFalse(personaje.usarHabilidad(1));
            assertEquals(20, personaje.getManaActual());
        }

        @Test
        void carreraVelozCuestaSeisYMultiplicaLaVelocidadPorTresSegundos() {
            desbloquearYEquipar(CarreraVeloz.ID, 1);
            assertTrue(personaje.usarHabilidad(1));
            assertEquals(14, personaje.getManaActual());
            assertTrue(personaje.estaInvulnerable(), "RN-29: 0,25 s de invulnerabilidad");
            personaje.mover(Direccion.DERECHA, 1f);
            assertEquals(new Vector2(225, 0), personaje.getPosicion());
            avanzar(3f);
            personaje.mover(Direccion.DERECHA, 1f);
            assertEquals(new Vector2(375, 0), personaje.getPosicion());
        }

        @Test
        void dobleSaltoDaUnSaltoAdicionalEnElAire() {
            desbloquearYEquipar(DobleSalto.ID, 2);
            personaje.saltar();
            avanzar(0.4f);
            assertTrue(personaje.usarHabilidad(2));
            avanzar(0.4f);
            assertTrue(personaje.estaEnElAire(), "el segundo salto extendió el tiempo en el aire");
            assertEquals(16, personaje.getManaActual());
        }

        @Test
        void regeneracionRecuperaDiezDeManaEnCincoSegundos() {
            desbloquearYEquipar(RegeneracionMana.ID, 3);
            personaje.aplicarEvolucion(TipoAtributo.MANA, 5);   // máximo 25
            personaje.consumirMana(15);                           // maná 20/25 -> 5/25
            assertTrue(personaje.usarHabilidad(3));               // cuesta 2: queda 3
            avanzar(5f);
            assertEquals(13, personaje.getManaActual());
            avanzar(5f);
            assertEquals(13, personaje.getManaActual(), "el efecto terminó");
        }

        @Test
        void laRegeneracionNoSuperaElManaMaximo() {
            desbloquearYEquipar(RegeneracionMana.ID, 1);
            personaje.consumirMana(4);
            personaje.usarHabilidad(1);
            avanzar(5f);
            assertEquals(20, personaje.getManaActual());
        }

        @Test
        void derrotadoNoUsaHabilidades() {
            desbloquearYEquipar(CarreraVeloz.ID, 1);
            derrotar();
            assertFalse(personaje.usarHabilidad(1));
        }
    }

    @Nested
    @DisplayName("Integración con otros módulos (puntos 2 y 9)")
    class Integracion {
        @Test
        void elAtaqueLoCompletaElInventarioConElBonoDelArma() {
            assertEquals(17, personaje.calcularAtaque());
            assertEquals(10, inventario.ultimoAtaqueBaseRecibido());
        }

        @Test
        void elAlcanceDelAtaqueLoDecideElInventarioConBaseDe48() {
            assertTrue(personaje.estaEnAlcanceDeAtaque(55f));    // doble: 48 + bono 7
            assertFalse(personaje.estaEnAlcanceDeAtaque(56f));
        }

        @Test
        void laRecargaDelAtaqueLaDecideElInventarioConBaseDe040() {
            assertEquals(0.60f, personaje.calcularRecargaDeAtaque(), 0.0001f);   // doble: 0,40 × 1,5
        }

        @Test
        void sinArmaLaRecargaEsDe040() {
            Personaje tester = new Personaje("tester", null, new BusEventosEspia(), null);
            assertEquals(0.40f, tester.calcularRecargaDeAtaque(), 0.0001f);
        }

        @Test
        void seCreaConAparienciaYCatalogoNulos() {
            Personaje tester = new Personaje("tester", null, new BusEventosEspia(), null);
            assertTrue(tester.puedeActuar());
            assertTrue(tester.estaEnAlcanceDeAtaque(40f), "sin arma alcanza 48 px");
            assertFalse(tester.estaEnAlcanceDeAtaque(60f));
        }

        @Test
        void interactuarLePideAlElementoQueReaccione() {
            InteractuableEspia casillero = new InteractuableEspia();
            personaje.interactuar(casillero);
            assertEquals(1, casillero.interacciones());
        }

        @Test
        void registraUnReceptorParaExperienciaYOtroParaPoder() {
            GestorMisionesEspia misiones = new GestorMisionesEspia();
            personaje.registrarReceptores(misiones);
            assertTrue(misiones.receptorDe(TipoRecompensa.EXPERIENCIA) instanceof Evolucion);
            assertTrue(misiones.receptorDe(TipoRecompensa.PODER) instanceof GestorHabilidades);
            assertSame(inventario, misiones.receptorDe(TipoRecompensa.OBJETO));
            assertSame(null, misiones.receptorDe(TipoRecompensa.HABILITAR_JEFE));
        }

        @Test
        void delegaLasAccionesDelInventario() {
            assertTrue(personaje.recibirEntrega("entrega_casillero_n1", List.of("bebida_energetica", "apuntes")));
            personaje.seleccionarObjeto(2);
            assertTrue(personaje.usarObjetoSeleccionado(null));
            assertTrue(personaje.usarObjetoSeleccionado(new ReceptorDeObjetoDoble()));
            assertTrue(personaje.descartarObjetoSeleccionado());
            personaje.registrarEstadoDeIngreso();
            personaje.restablecerEstadoDeIngreso();
            assertEquals(List.of("recibirEntrega:entrega_casillero_n1:2", "seleccionarSlot:2", "usarSobrePersonaje",
                    "usarSobreElemento", "descartarSeleccionado", "registrarEstadoDeIngreso",
                    "restablecerEstadoDeIngreso"), inventario.pedidos());
        }

        @Test
        void derrotadoNoUsaObjetos() {
            derrotar();
            assertFalse(personaje.usarObjetoSeleccionado(null));
            assertTrue(inventario.pedidos().isEmpty());
        }

        @Test
        void sinEnemigoNoHayBotin() {
            assertFalse(personaje.recogerBotin(null));
        }
    }
}
