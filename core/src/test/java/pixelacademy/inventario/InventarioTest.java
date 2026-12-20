package pixelacademy.inventario;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class InventarioTest {
    private BusEventosFalso bus;
    private Inventario inventario;
    private PersonajeFalso personaje;

    @BeforeEach
    void preparar() {
        bus = new BusEventosFalso();
        inventario = new Inventario(Catalogos.real(), bus);
        personaje = new PersonajeFalso();
    }

    private List<String> barra() {
        VistaFalsa vista = new VistaFalsa();
        inventario.mostrarEn(vista);
        return vista.espacios;
    }

    private boolean entregar(String idEntrega, String... ids) {
        return inventario.recibirEntrega(idEntrega, List.of(ids));
    }

    @Nested
    class Obtencion {   // rfao5, rfao6, rfao7, RN-13, RN-14, RN-34

        @Test
        void guardaLaEntregaYPublicaUnEventoPorUnidad() {
            assertTrue(entregar("casillero_01", "bebida_energetica", "bebida_energetica", "manual_algoritmos"));
            assertEquals("0:bebida_energeticax2", barra().get(0));
            assertEquals("1:manual_algoritmosx1", barra().get(1));
            assertEquals(3, bus.publicados.size());
        }

        @Test
        void unaEntregaRepetidaNoSeVuelveAGuardarNiPublica() {
            assertTrue(entregar("botin_rival_07", "bebida_energetica"));
            assertFalse(entregar("botin_rival_07", "bebida_energetica"));
            assertEquals("0:bebida_energeticax1", barra().get(0));
            assertEquals(1, bus.publicados.size());
        }

        @Test
        void rechazaLaEntregaCompletaSiNoCabeYMuestraInventarioLleno() {
            for (int i = 0; i < 7; i++) {
                assertTrue(entregar("arma_" + i, "manual_algoritmos"));
            }
            List<String> antes = barra();
            // 1 espacio libre: un arma y una herramienta no caben juntas
            assertFalse(entregar("cofre_x", "herramienta_laser", "herramienta_laboratorio"));
            VistaFalsa vista = new VistaFalsa();
            inventario.mostrarEn(vista);
            assertEquals(antes, vista.espacios);
            assertEquals(List.of("Inventario lleno"), vista.mensajes);
            assertEquals(7, bus.publicados.size());
        }

        @Test
        void unaEntregaRechazadaPuedeReintentarseConElMismoId() {
            for (int i = 0; i < 8; i++) {
                entregar("arma_" + i, "manual_algoritmos");
            }
            assertFalse(entregar("botin_jefe_1", "llave_mecanica"));
            inventario.seleccionarSlot(0);
            assertTrue(inventario.descartarSeleccionado());
            assertTrue(entregar("botin_jefe_1", "llave_mecanica"));
        }

        @Test
        void apilaHastaDiezYUsaOtroEspacioAlSuperarlo() {
            assertTrue(inventario.recibirEntrega("lote", Collections.nCopies(12, "botiquin_campus")));
            assertEquals("0:botiquin_campusx10", barra().get(0));
            assertEquals("1:botiquin_campusx2", barra().get(1));
        }

        @Test
        void laCapacidadCuentaLasUnidadesQueCabenEnPilasExistentes() {
            inventario.recibirEntrega("lote_a", Collections.nCopies(5, "cafe_politico"));
            for (int i = 0; i < 7; i++) {
                entregar("arma_" + i, "manual_algoritmos");
            }
            // sin espacios libres, pero la pila de café admite 5 más
            assertTrue(inventario.recibirEntrega("lote_b", Collections.nCopies(5, "cafe_politico")));
            assertFalse(entregar("lote_c", "cafe_politico"));
        }

        @Test
        void rechazaIdsFueraDelCatalogoYEntregasVacias() {
            assertFalse(entregar("x", "bebida_energetica", "espada_magica"));
            assertFalse(inventario.recibirEntrega("vacia", List.of()));
            assertFalse(inventario.recibirEntrega(null, List.of("bebida_energetica")));
            assertEquals("0:vacio", barra().get(0));
            assertTrue(bus.publicados.isEmpty());
        }

        @Test
        void recompensaDeMisionUsaUnIdDeEntregaUnico() {
            assertTrue(inventario.recibirObjetosDeRecompensa("rec_mis_001", "tonico_vitalidad", 2));
            assertFalse(inventario.recibirObjetosDeRecompensa("rec_mis_001", "tonico_vitalidad", 2));
            assertEquals("0:tonico_vitalidadx2", barra().get(0));
        }
    }

    @Nested
    class Gestion {   // rfgi1 a rfgi4, RN-38

        @Test
        void inventarioVacioMuestraOchoEspaciosVacios() {
            List<String> espacios = barra();
            assertEquals(8, espacios.size());
            assertTrue(espacios.stream().allMatch(e -> e.endsWith("vacio")));
        }

        @Test
        void seleccionarMuestraElDetalleSinEquiparNiUsar() {
            entregar("e1", "manual_algoritmos");
            inventario.seleccionarSlot(0);
            VistaFalsa vista = new VistaFalsa();
            inventario.mostrarEn(vista);
            assertEquals("0:manual_algoritmosx1:sel", vista.espacios.get(0));
            assertEquals("Manual de algoritmos|Arma|Incrementa el ataque en 12 puntos.", vista.detalle);
            assertEquals(10, inventario.calcularAtaqueConArma(10));
        }

        @Test
        void seleccionarUnEspacioVacioOFueraDeRangoQuitaLaSeleccion() {
            entregar("e1", "bebida_energetica");
            inventario.seleccionarSlot(0);
            inventario.seleccionarSlot(5);
            VistaFalsa vista = new VistaFalsa();
            inventario.mostrarEn(vista);
            assertNull(vista.detalle);
            inventario.seleccionarSlot(99);
            assertFalse(inventario.descartarSeleccionado());
        }

        @Test
        void descartaTodasLasUnidadesDelEspacio() {
            inventario.recibirEntrega("lote", Collections.nCopies(4, "bebida_energetica"));
            inventario.seleccionarSlot(0);
            assertTrue(inventario.descartarSeleccionado());
            assertEquals("0:vacio", barra().get(0));
            assertFalse(inventario.descartarSeleccionado());   // ya no hay selección
        }

        @Test
        void noDescartaObjetosEsenciales() {
            entregar("jefe_1", "llave_mecanica");
            inventario.seleccionarSlot(0);
            assertFalse(inventario.descartarSeleccionado());
            VistaFalsa vista = new VistaFalsa();
            inventario.mostrarEn(vista);
            assertEquals("0:llave_mecanicax1:sel", vista.espacios.get(0));
            assertEquals(1, vista.mensajes.size());
        }

        @Test
        void noDescartaElArmaEquipada() {
            entregar("jefe_1", "manual_algoritmos");
            inventario.equiparArma(0);
            inventario.seleccionarSlot(0);
            assertFalse(inventario.descartarSeleccionado());
            assertEquals("0:manual_algoritmosx1:sel:eq", barra().get(0));
        }

        @Test
        void elMensajeSeMuestraUnaSolaVez() {
            for (int i = 0; i < 8; i++) {
                entregar("arma_" + i, "manual_algoritmos");
            }
            entregar("extra", "bebida_energetica");
            VistaFalsa primera = new VistaFalsa();
            inventario.mostrarEn(primera);
            VistaFalsa segunda = new VistaFalsa();
            inventario.mostrarEn(segunda);
            assertEquals(1, primera.mensajes.size());
            assertTrue(segunda.mensajes.isEmpty());
        }
    }

    @Nested
    class Armas {   // rfuo8, RN-35, punto 2

        @Test
        void sinArmaSeUsaElAtaqueBase() {
            assertEquals(10, inventario.calcularAtaqueConArma(10));
            assertTrue(inventario.estaEnAlcanceConArma(48f, 48f));
            assertFalse(inventario.estaEnAlcanceConArma(49f, 48f));
            assertEquals(0.4f, inventario.calcularRecargaConArma(0.4f), 1e-6);
        }

        @Test
        void equiparYCambiarDeArmaConservaLaAnterior() {
            entregar("jefe_1", "manual_algoritmos");
            entregar("jefe_2", "herramienta_laser");
            assertTrue(inventario.equiparArma(0));
            assertEquals(22, inventario.calcularAtaqueConArma(10));
            assertTrue(inventario.equiparArma(1));
            assertEquals(32, inventario.calcularAtaqueConArma(10));
            assertTrue(inventario.estaEnAlcanceConArma(180f, 48f));
            assertEquals(0.8f, inventario.calcularRecargaConArma(0.4f), 1e-6);
            List<String> espacios = barra();
            assertEquals("0:manual_algoritmosx1", espacios.get(0));
            assertEquals("1:herramienta_laserx1:eq", espacios.get(1));
        }

        @Test
        void noEquipaLoQueNoEsArma() {
            entregar("e1", "bebida_energetica");
            assertFalse(inventario.equiparArma(0));
            assertFalse(inventario.equiparArma(3));
            assertFalse(inventario.equiparArma(-1));
            assertEquals(10, inventario.calcularAtaqueConArma(10));
        }
    }

    @Nested
    class Consumibles {   // rfuo9, rfuo12, rfuo13, RN-15, RN-16

        @Test
        void descuentaUnaUnidadCuandoPersonajesConfirma() {
            inventario.recibirEntrega("lote", Collections.nCopies(2, "bebida_energetica"));
            inventario.seleccionarSlot(0);
            assertTrue(inventario.usarSobrePersonaje(personaje));
            assertEquals("recuperar", personaje.ultimaLlamada);
            assertEquals("0:bebida_energeticax1:sel", barra().get(0));
        }

        @Test
        void retiraElConsumibleAlLlegarACero() {
            entregar("e1", "esencia_mana");
            inventario.seleccionarSlot(0);
            assertTrue(inventario.usarSobrePersonaje(personaje));
            assertEquals("aplicarEvolucion", personaje.ultimaLlamada);
            assertEquals("0:vacio", barra().get(0));
            assertFalse(inventario.usarSobrePersonaje(personaje));
        }

        @Test
        void noDescuentaSiPersonajesRechazaElEfecto() {
            entregar("e1", "tonico_vitalidad");
            personaje.aceptaEfecto = false;
            inventario.seleccionarSlot(0);
            assertFalse(inventario.usarSobrePersonaje(personaje));
            assertEquals("0:tonico_vitalidadx1:sel", barra().get(0));
        }

        @Test
        void noUsaNadaConLasAccionesDeshabilitadas() {
            entregar("e1", "bebida_energetica");
            personaje.puedeActuar = false;
            inventario.seleccionarSlot(0);
            assertFalse(inventario.usarSobrePersonaje(personaje));
            assertNull(personaje.ultimaLlamada);
        }

        @Test
        void noAplicaObjetosQueNoSonConsumibles() {
            entregar("e1", "manual_algoritmos");
            inventario.seleccionarSlot(0);
            assertFalse(inventario.usarSobrePersonaje(personaje));
            assertFalse(inventario.usarSobrePersonaje(null));
        }
    }

    @Nested
    class HerramientasYLlaves {   // rfuo10, rfuo11, rfuo13, RN-36, RN-37, punto 5

        @Test
        void laHerramientaRompeLaBarricadaYSeConserva() {
            entregar("casillero_lab", "herramienta_laboratorio");
            inventario.seleccionarSlot(0);
            ReceptorFalso barricada = new ReceptorFalso("barricada_lab_01", true);
            assertTrue(inventario.usarSobreElemento(personaje, barricada));
            assertEquals("0:herramienta_laboratoriox1:sel", barra().get(0));
        }

        @Test
        void elementoIncompatibleRechazaYNoCambiaNada() {
            entregar("casillero_lab", "herramienta_laboratorio");
            inventario.seleccionarSlot(0);
            VistaFalsa vista = new VistaFalsa();
            assertFalse(inventario.usarSobreElemento(personaje, new ReceptorFalso("puerta_nivel_2", true)));
            inventario.mostrarEn(vista);
            assertEquals("0:herramienta_laboratoriox1:sel", vista.espacios.get(0));
            assertEquals(1, vista.mensajes.size());
        }

        @Test
        void laLlaveDeNivelAbreSuPuertaYSeConserva() {
            entregar("jefe_1", "llave_mecanica");
            inventario.seleccionarSlot(0);
            assertTrue(inventario.usarSobreElemento(personaje, new ReceptorFalso("puerta_nivel_2", true)));
            assertEquals("0:llave_mecanicax1:sel", barra().get(0));
        }

        @Test
        void laLlaveSeConservaSiMundoRechazaLaApertura() {
            entregar("jefe_1", "llave_mecanica");
            inventario.seleccionarSlot(0);
            assertFalse(inventario.usarSobreElemento(personaje, new ReceptorFalso("puerta_nivel_2", false)));
            assertEquals("0:llave_mecanicax1:sel", barra().get(0));
        }

        @Test
        void unaLlaveConsumibleSeDescuentaAlConfirmarLaApertura(@TempDir Path dir) throws IOException {
            Path archivo = dir.resolve("catalogo.properties");
            Files.writeString(archivo,
                    "llave_aula = LLAVE | Llave del aula | Abre el aula. | puerta_aula_01 | true | false\n",
                    StandardCharsets.UTF_8);
            CatalogoObjetos catalogo = new CatalogoObjetos();
            catalogo.cargar(archivo.toString());
            Inventario propio = new Inventario(catalogo, bus);
            propio.recibirEntrega("e1", List.of("llave_aula"));
            propio.seleccionarSlot(0);
            assertTrue(propio.usarSobreElemento(personaje, new ReceptorFalso("puerta_aula_01", true)));
            VistaFalsa vista = new VistaFalsa();
            propio.mostrarEn(vista);
            assertEquals("0:vacio", vista.espacios.get(0));
        }

        @Test
        void sinAccionesNiSeConsultaAMundo() {
            entregar("jefe_1", "llave_mecanica");
            inventario.seleccionarSlot(0);
            personaje.puedeActuar = false;
            ReceptorFalso puerta = new ReceptorFalso("puerta_nivel_2", true);
            assertFalse(inventario.usarSobreElemento(personaje, puerta));
            assertEquals(0, puerta.solicitudes);
        }

        @Test
        void unConsumibleNoSeUsaSobreUnElemento() {
            entregar("e1", "bebida_energetica");
            inventario.seleccionarSlot(0);
            ReceptorFalso puerta = new ReceptorFalso("puerta_nivel_2", true);
            assertFalse(inventario.usarSobreElemento(personaje, puerta));
            assertEquals(0, puerta.solicitudes);
        }
    }

    @Nested
    class Conservacion {   // Anexo C.5, RN-39, RN-40

        @Test
        void elReinicioVuelveAlEstadoDeIngreso() {
            entregar("antes_1", "manual_algoritmos");
            inventario.recibirEntrega("antes_2", Collections.nCopies(3, "bebida_energetica"));
            inventario.equiparArma(0);
            inventario.registrarEstadoDeIngreso();

            entregar("durante_1", "herramienta_laser");
            inventario.equiparArma(2);
            inventario.seleccionarSlot(1);
            inventario.usarSobrePersonaje(personaje);
            inventario.restablecerEstadoDeIngreso();

            List<String> espacios = barra();
            assertEquals("0:manual_algoritmosx1:eq", espacios.get(0));
            assertEquals("1:bebida_energeticax3", espacios.get(1));
            assertEquals("2:vacio", espacios.get(2));
            assertEquals(22, inventario.calcularAtaqueConArma(10));
        }

        @Test
        void lasEntregasDelNivelReiniciadoPuedenVolverARecibirse() {
            inventario.registrarEstadoDeIngreso();
            assertTrue(entregar("botin_rival_01", "bebida_energetica"));
            inventario.restablecerEstadoDeIngreso();
            assertTrue(entregar("botin_rival_01", "bebida_energetica"));
        }

        @Test
        void elRegistroNoCambiaConLoQuePasaDespues() {
            entregar("e1", "bebida_energetica");
            inventario.registrarEstadoDeIngreso();
            inventario.seleccionarSlot(0);
            inventario.descartarSeleccionado();
            inventario.restablecerEstadoDeIngreso();
            inventario.restablecerEstadoDeIngreso();
            assertEquals("0:bebida_energeticax1", barra().get(0));
        }

        @Test
        void sinRegistroPrevioNoHaceNada() {
            entregar("e1", "bebida_energetica");
            inventario.restablecerEstadoDeIngreso();
            assertEquals("0:bebida_energeticax1", barra().get(0));
        }
    }
}
