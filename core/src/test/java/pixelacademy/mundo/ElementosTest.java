package pixelacademy.mundo;

import static org.junit.jupiter.api.Assertions.*;
import static pixelacademy.mundo.Dobles.v;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pixelacademy.mundo.Dobles.BusEventosDoble;
import pixelacademy.mundo.Dobles.ObjetoDoble;
import pixelacademy.mundo.Dobles.PersonajeDoble;

class ElementosTest {
    private PersonajeDoble personaje;
    private BusEventosDoble bus;

    @BeforeEach
    void preparar() {
        personaje = new PersonajeDoble();
        bus = new BusEventosDoble();
    }

    @Nested
    class MuroTest {
        @Test
        void bloqueaElPasoDentroDeSuArea_rfmn2() {
            Muro muro = new Muro("muro", v(100, 100), 50, 20);
            assertTrue(muro.colisionar(v(120, 110)));
            assertFalse(muro.colisionar(v(99, 110)));
        }

        @Test
        void detectaCercaniaPorElBorde() {
            Muro muro = new Muro("muro", "mesa", v(100, 100), 50, 20);
            assertTrue(muro.verificarCercania(v(170, 110)));    // 20 px del borde
            assertFalse(muro.verificarCercania(v(200, 110)));   // 50 px del borde
            assertEquals("mesa", muro.getTipo());
        }

        @Test
        void rechazaIdVacio() {
            assertThrows(IllegalArgumentException.class, () -> new Muro(" ", v(0, 0), 1, 1));
        }
    }

    @Nested
    class PuertaTest {
        @Test
        void sinLlaveSeAbreAlInteractuar_rfeic16() {
            Puerta puerta = new Puerta("puerta", v(0, 0), 40, 10);
            assertTrue(puerta.bloqueaPaso(v(10, 5)));
            puerta.interactuar(personaje);
            assertFalse(puerta.bloqueaPaso(v(10, 5)));
            assertTrue(puerta.verificarCondicion());
        }

        @Test
        void conLlaveRequeridaMuestraPuertaBloqueada() {
            Puerta puerta = new Puerta("puerta", v(0, 0), 40, 10, "llave_aula", "");
            puerta.interactuar(personaje);
            assertTrue(puerta.bloqueaPaso(v(10, 5)));
            assertFalse(puerta.verificarCondicion());
            assertEquals("Puerta bloqueada", puerta.getUltimoMensaje());
        }

        @Test
        void muestraSuCondicionDeAperturaSiLaTiene() {
            Puerta puerta = new Puerta("puerta", v(0, 0), 40, 10, "llave_aula", "Necesitas la llave del aula");
            puerta.interactuar(personaje);
            assertEquals("Necesitas la llave del aula", puerta.getUltimoMensaje());
        }

        @Test
        void seAbreSoloConSuLlave_punto5() {
            Puerta puerta = new Puerta("puerta_x", v(0, 0), 40, 10, "llave_x", "");
            assertFalse(puerta.recibirObjeto(new ObjetoDoble("otra_puerta")));
            assertTrue(puerta.bloqueaPaso(v(10, 5)));
            assertTrue(puerta.recibirObjeto(new ObjetoDoble("puerta_x")));
            assertFalse(puerta.bloqueaPaso(v(10, 5)));
        }

        @Test
        void unaPuertaYaAbiertaNoConsumeOtraLlave() {
            Puerta puerta = new Puerta("puerta_x", v(0, 0), 40, 10, "llave_x", "");
            puerta.recibirObjeto(new ObjetoDoble("puerta_x"));
            assertFalse(puerta.recibirObjeto(new ObjetoDoble("puerta_x")));
        }

        @Test
        void sinCerraduraNoRecibeObjetos() {
            Puerta puerta = new Puerta("puerta_x", v(0, 0), 40, 10);
            assertFalse(puerta.recibirObjeto(new ObjetoDoble("puerta_x")));
        }

        @Test
        void seCierraAlReiniciarElNivel_rfmn11() {
            Puerta puerta = new Puerta("puerta", v(0, 0), 40, 10);
            puerta.interactuar(personaje);
            puerta.restablecer();
            assertTrue(puerta.bloqueaPaso(v(10, 5)));
        }
    }

    @Nested
    class BarricadaTest {
        @Test
        void seRompeAlTercerGolpe_RN09_RN28() {
            Barricada barricada = new Barricada("barricada_a", v(0, 0), 20, 40, bus);
            barricada.recibirGolpe();
            barricada.recibirGolpe();
            assertTrue(barricada.colisionar(v(5, 5)));
            assertEquals(2, barricada.getGolpesRecibidos());
            assertTrue(bus.publicados.isEmpty());
            barricada.recibirGolpe();
            assertFalse(barricada.colisionar(v(5, 5)));
            assertTrue(barricada.estaRota());
            assertEquals(1, bus.publicados.size());
        }

        @Test
        void publicaElDesafioUnaSolaVez_rfeic21() {
            Barricada barricada = new Barricada("barricada_a", v(0, 0), 20, 40, bus);
            for (int i = 0; i < 5; i++) {
                barricada.recibirGolpe();
            }
            assertEquals(1, bus.publicados.size());
        }

        @Test
        void seRompeDeUnaVezConLaHerramientaCompatible() {
            Barricada barricada = new Barricada("barricada_a", v(0, 0), 20, 40, bus);
            assertFalse(barricada.romperConHerramienta(new ObjetoDoble("otra")));
            assertTrue(barricada.romperConHerramienta(new ObjetoDoble("barricada_a")));
            assertFalse(barricada.colisionar(v(5, 5)));
            assertEquals(1, bus.publicados.size());
            assertFalse(barricada.romperConHerramienta(new ObjetoDoble("barricada_a")));
        }

        @Test
        void inventarioLaRompePorReceptorDeObjeto_punto5() {
            Barricada barricada = new Barricada("barricada_a", v(0, 0), 20, 40, bus);
            ReceptorDeObjeto receptor = barricada;
            assertTrue(receptor.recibirObjeto(new ObjetoDoble("barricada_a")));
            assertTrue(barricada.estaRota());
        }

        @Test
        void vuelveATenerTresGolpesAlReiniciar() {
            Barricada barricada = new Barricada("barricada_a", v(0, 0), 20, 40, bus);
            barricada.recibirObjeto(new ObjetoDoble("barricada_a"));
            barricada.restablecer();
            barricada.recibirGolpe();
            barricada.recibirGolpe();
            assertTrue(barricada.colisionar(v(5, 5)));
        }
    }

    @Nested
    class CasilleroTest {
        @Test
        void entregaUnaSolaVez_RN12() {
            Casillero casillero = new Casillero("casillero", v(0, 0), 30, 40, List.of());
            casillero.interactuar(personaje);
            assertEquals("Casillero abierto", casillero.getUltimoMensaje());
            casillero.interactuar(personaje);
            assertEquals("El casillero ya está abierto", casillero.getUltimoMensaje());
        }

        @Test
        void usaUnIdDeEntregaUnicoPorCasillero_punto6() {
            Casillero a = new Casillero("casillero_a", v(0, 0), 30, 40, List.of("esencia_mana"));
            Casillero b = new Casillero("casillero_b", v(0, 0), 30, 40, List.of("esencia_mana"));
            assertNotEquals(a.idEntrega(), b.idEntrega());
        }

        @Test
        void entregaSusObjetosAlPersonajeConIdUnico_rfeic17_punto6() {
            Casillero casillero = new Casillero("casillero_aula_n1", v(0, 0), 30, 40,
                    List.of("herramienta_laboratorio", "tonico_vitalidad"));
            casillero.interactuar(personaje);
            assertEquals("Casillero abierto", casillero.getUltimoMensaje());
            assertEquals(List.of("entrega_casillero_aula_n1=[herramienta_laboratorio, tonico_vitalidad]"),
                    personaje.entregas);
            casillero.interactuar(personaje);
            assertEquals(1, personaje.entregas.size());
            assertFalse(casillero.entregarObjetos(personaje));
        }

        @Test
        void siElInventarioRechazaSigueCerrado_RN13() {
            Casillero casillero = new Casillero("casillero", v(0, 0), 30, 40, List.of("esencia_mana"));
            personaje.aceptaEntregas = false;
            casillero.interactuar(personaje);
            assertFalse(casillero.estaAbierto());
            personaje.aceptaEntregas = true;
            casillero.interactuar(personaje);
            assertEquals("Casillero abierto", casillero.getUltimoMensaje());
        }
    }

    @Nested
    class NPCTest {
        @Test
        void muestraSuDialogoConSuNombre_rfeic18() {
            NPC npc = new NPC("npc", v(0, 0), 20, 30, "Guía", "Hola");
            assertEquals("Guía: Hola", npc.iniciarDialogo());
            npc.interactuar(personaje);
            assertEquals("Guía: Hola", npc.getUltimoMensaje());
        }

        @Test
        void sinDialogoAvisa() {
            NPC npc = new NPC("npc", v(0, 0), 20, 30, "Guía", "");
            npc.interactuar(personaje);
            assertEquals("Este personaje no tiene nada que decir", npc.getUltimoMensaje());
        }
    }

    @Nested
    class ElementosPeligrososTest {
        @Test
        void pideAPersonajeElDanioPorcentual_rfeic20_RN08() {
            new DerrameQuimicos("derrame", v(0, 0), 20, 20).causarDanio(personaje);
            assertEquals(List.of(0.15f), personaje.danioPorcentual);
        }

        @Test
        void tablaDelAnexoB3() {
            assertEquals(15, new DerrameQuimicos("a", v(0, 0), 1, 1).getPorcentajeDanio());
            assertEquals(10, new CableElectrico("b", v(0, 0), 1, 1).getPorcentajeDanio());
            assertEquals(8, new VidriosRotos("c", v(0, 0), 1, 1).getPorcentajeDanio());
            assertEquals(7, new Trampa("d", v(0, 0), 1, 1).getPorcentajeDanio());
            assertEquals(5, new Pinchos("e", v(0, 0), 1, 1).getPorcentajeDanio());
        }

        @Test
        void sinPersonajeNoFalla() {
            assertDoesNotThrow(() -> new Pinchos("p", v(0, 0), 1, 1).causarDanio(null));
        }
    }

    @Nested
    class EstadoElementoTest {
        @Test
        void guardaYConsultaPorId_rfef12() {
            EstadoElemento estado = new EstadoElemento();
            assertEquals("", estado.consultarEstado("puerta"));
            estado.guardarEstado("puerta", "abierta");
            assertEquals("abierta", estado.consultarEstado("puerta"));
            estado.limpiar();
            assertEquals("", estado.consultarEstado("puerta"));
        }
    }
}
