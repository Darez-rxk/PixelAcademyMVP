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
            assertTrue(muro.bloqueaPaso(v(120, 110)));
            assertFalse(muro.bloqueaPaso(v(99, 110)));
        }

        @Test
        void detectaCercaniaPorElBorde() {
            Muro muro = new Muro("muro", v(100, 100), 50, 20);
            assertTrue(muro.verificarCercania(v(170, 110)));    // 20 px del borde
            assertFalse(muro.verificarCercania(v(200, 110)));   // 50 px del borde
        }

        @Test
        void rechazaIdVacio() {
            assertThrows(IllegalArgumentException.class, () -> new Muro(" ", v(0, 0), 1, 1));
        }
    }

    @Nested
    class PuertaTest {
        @Test
        void sinCerraduraSeAbreAlInteractuar_rfeic16() {
            Puerta puerta = new Puerta("puerta", v(0, 0), 40, 10, false);
            assertTrue(puerta.bloqueaPaso(v(10, 5)));
            puerta.interactuar(personaje);
            assertFalse(puerta.bloqueaPaso(v(10, 5)));
        }

        @Test
        void conCerraduraMuestraPuertaBloqueada() {
            Puerta puerta = new Puerta("puerta", v(0, 0), 40, 10, true);
            puerta.interactuar(personaje);
            assertTrue(puerta.bloqueaPaso(v(10, 5)));
            assertEquals("Puerta bloqueada", puerta.getUltimoMensaje());
        }

        @Test
        void seAbreSoloConSuLlave_punto5() {
            Puerta puerta = new Puerta("puerta_x", v(0, 0), 40, 10, true);
            assertFalse(puerta.recibirObjeto(new ObjetoDoble("otra_puerta")));
            assertTrue(puerta.bloqueaPaso(v(10, 5)));
            assertTrue(puerta.recibirObjeto(new ObjetoDoble("puerta_x")));
            assertFalse(puerta.bloqueaPaso(v(10, 5)));
        }

        @Test
        void unaPuertaYaAbiertaNoConsumeOtraLlave() {
            Puerta puerta = new Puerta("puerta_x", v(0, 0), 40, 10, true);
            puerta.recibirObjeto(new ObjetoDoble("puerta_x"));
            assertFalse(puerta.recibirObjeto(new ObjetoDoble("puerta_x")));
        }

        @Test
        void sinCerraduraNoRecibeObjetos() {
            Puerta puerta = new Puerta("puerta_x", v(0, 0), 40, 10, false);
            assertFalse(puerta.recibirObjeto(new ObjetoDoble("puerta_x")));
        }

        @Test
        void seCierraAlReiniciarElNivel_rfmn11() {
            Puerta puerta = new Puerta("puerta", v(0, 0), 40, 10, false);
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
            assertTrue(barricada.bloqueaPaso(v(5, 5)));
            assertTrue(bus.publicados.isEmpty());
            barricada.recibirGolpe();
            assertFalse(barricada.bloqueaPaso(v(5, 5)));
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
            assertFalse(barricada.recibirObjeto(new ObjetoDoble("otra")));
            assertTrue(barricada.recibirObjeto(new ObjetoDoble("barricada_a")));
            assertFalse(barricada.bloqueaPaso(v(5, 5)));
            assertEquals(1, bus.publicados.size());
            assertFalse(barricada.recibirObjeto(new ObjetoDoble("barricada_a")));
        }

        @Test
        void vuelveATenerTresGolpesAlReiniciar() {
            Barricada barricada = new Barricada("barricada_a", v(0, 0), 20, 40, bus);
            barricada.recibirObjeto(new ObjetoDoble("barricada_a"));
            barricada.restablecer();
            barricada.recibirGolpe();
            barricada.recibirGolpe();
            assertTrue(barricada.bloqueaPaso(v(5, 5)));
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
        void entregaSuContenidoAlPersonajeConIdUnico_rfeic17_punto6() {
            Casillero casillero = new Casillero("casillero_aula_n1", v(0, 0), 30, 40,
                    List.of("herramienta_laboratorio", "tonico_vitalidad"));
            casillero.interactuar(personaje);
            assertEquals("Casillero abierto", casillero.getUltimoMensaje());
            assertEquals(List.of("entrega_casillero_aula_n1=[herramienta_laboratorio, tonico_vitalidad]"),
                    personaje.entregas);
            casillero.interactuar(personaje);
            assertEquals(1, personaje.entregas.size());
        }

        @Test
        void siElInventarioRechazaSigueCerrado_RN13() {
            Casillero casillero = new Casillero("casillero", v(0, 0), 30, 40, List.of("esencia_mana"));
            personaje.aceptaEntregas = false;
            casillero.interactuar(personaje);
            assertNotEquals("Casillero abierto", casillero.getUltimoMensaje());
            personaje.aceptaEntregas = true;
            casillero.interactuar(personaje);
            assertEquals("Casillero abierto", casillero.getUltimoMensaje());
        }
    }

    @Nested
    class NPCTest {
        @Test
        void muestraSuDialogoConSuNombre_rfeic18() {
            NPC npc = new NPC("npc", v(0, 0), 20, 30, "Guía", List.of("Hola"));
            npc.interactuar(personaje);
            assertEquals("Guía: Hola", npc.getUltimoMensaje());
        }

        @Test
        void sinDialogoAvisa() {
            NPC npc = new NPC("npc", v(0, 0), 20, 30, "Guía", List.of());
            npc.interactuar(personaje);
            assertEquals("Este personaje no tiene nada que decir", npc.getUltimoMensaje());
        }
    }

    @Nested
    class ObstaculoPeligrosoTest {
        @Test
        void pideAPersonajeElDanioPorcentual_rfeic20_RN08() {
            ObstaculoPeligroso derrame = new ObstaculoPeligroso("derrame", v(0, 0), 20, 20,
                    TipoObstaculo.DERRAME_QUIMICOS.porcentajeDanio());
            derrame.alColisionar(personaje);
            assertEquals(List.of(0.15f), personaje.danioPorcentual);
        }

        @Test
        void noEsSolido() {
            ObstaculoPeligroso pinchos = new ObstaculoPeligroso("pinchos", v(0, 0), 20, 20, 0.05f);
            assertFalse(pinchos.bloqueaPaso(v(5, 5)));
        }

        @Test
        void tablaDelAnexoB3() {
            assertEquals(0.15f, TipoObstaculo.DERRAME_QUIMICOS.porcentajeDanio());
            assertEquals(0.10f, TipoObstaculo.CABLE_ELECTRICO_EXPUESTO.porcentajeDanio());
            assertEquals(0.08f, TipoObstaculo.VIDRIOS_ROTOS.porcentajeDanio());
            assertEquals(0.07f, TipoObstaculo.TRAMPA.porcentajeDanio());
            assertEquals(0.05f, TipoObstaculo.PINCHOS.porcentajeDanio());
        }

        @Test
        void rechazaPorcentajesFueraDeRango() {
            assertThrows(IllegalArgumentException.class,
                    () -> new ObstaculoPeligroso("x", v(0, 0), 1, 1, 15f));
        }
    }
}
