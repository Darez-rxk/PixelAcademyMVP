package pixelacademy.misiones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

class GestorGuardadoTest {
    @TempDir
    Path carpeta;

    private GestorMisiones gestor;
    private Progreso progreso;
    private GestorGuardado guardado;
    private Path archivo;

    @BeforeEach
    void preparar() {
        gestor = new GestorMisiones();
        gestor.cargarCatalogo(GestorMisionesTest.CATALOGO);
        for (TipoRecompensa tipo : TipoRecompensa.values()) {
            gestor.registrarReceptor(tipo, new ReceptorFalso());
        }
        progreso = new Progreso();
        guardado = new GestorGuardado(gestor, progreso);
        archivo = carpeta.resolve("progreso_Andres.json");
    }

    private void jugarUnPoco() {
        gestor.activarMision("MIS-001");
        for (int i = 0; i < 3; i++) {
            gestor.recibirEvento(Fabrica.rivalDerrotado());
        }
        gestor.activarMision("MIS-002");
        gestor.recibirEvento(new EventoJuego(TipoEvento.ENEMIGO_DERROTADO, "ayudante_catedra"));
        progreso.calcular(List.of(new NivelFalso(true, false)), gestor.misiones());
    }

    @Test
    void guardarYCargarRestauraElEstado() {
        jugarUnPoco();
        assertTrue(guardado.guardar(archivo.toString()));
        assertTrue(gestor.tomarNotificaciones().contains(GestorGuardado.MSG_GUARDADO));

        GestorMisiones otro = new GestorMisiones();
        otro.cargarCatalogo(GestorMisionesTest.CATALOGO);
        Progreso otroProgreso = new Progreso();
        assertTrue(new GestorGuardado(otro, otroProgreso).cargar(archivo.toString()));

        assertEquals(EstadoMision.RECLAMADA, otro.buscar("MIS-001").estado());
        assertEquals(EstadoMision.ACTIVA, otro.buscar("MIS-002").estado());
        assertEquals(List.of(1, 0), otro.buscar("MIS-002").progresosObjetivos());
        assertEquals(List.of(true, true), otro.buscar("MIS-001").entregasRecompensas());
        assertEquals(3, otro.buscarLogro("LOG-001").progresoActual());
        assertEquals(progreso.getPorcentajeGlobal(), otroProgreso.getPorcentajeGlobal());
        assertTrue(otro.tomarNotificaciones().contains(GestorGuardado.MSG_CARGADO));
    }

    @Test
    void archivoInexistenteIniciaDesdeCero() {
        jugarUnPoco();
        assertFalse(guardado.cargar(archivo.toString()));
        assertEquals(EstadoMision.DISPONIBLE, gestor.buscar("MIS-001").estado());
        assertTrue(gestor.tomarNotificaciones().contains(GestorGuardado.MSG_SIN_PARTIDA));
    }

    @Test
    void archivoAlteradoUsaElRespaldo() throws IOException {
        gestor.activarMision("MIS-001");
        guardado.guardar(archivo.toString());          // primer guardado: MIS-001 activa
        jugarUnPoco();
        guardado.guardar(archivo.toString());          // segundo: el primero pasa a .bak

        String contenido = Files.readString(archivo).replace("\"RECLAMADA\"", "\"ACTIVA\"");
        Files.writeString(archivo, contenido);          // alguien editó el archivo a mano

        assertTrue(guardado.cargar(archivo.toString()));
        assertTrue(gestor.tomarNotificaciones().contains(GestorGuardado.MSG_DANADO));
        assertEquals(EstadoMision.ACTIVA, gestor.buscar("MIS-001").estado());
        assertEquals(List.of(0), gestor.buscar("MIS-001").progresosObjetivos());
    }

    @Test
    void archivoYRespaldoDanadosDejanEstadoLimpio() throws IOException {
        jugarUnPoco();
        guardado.guardar(archivo.toString());
        Files.writeString(archivo, "{ no es json");
        assertFalse(guardado.cargar(archivo.toString()));
        assertEquals(EstadoMision.DISPONIBLE, gestor.buscar("MIS-001").estado());
        assertEquals(0f, progreso.getPorcentajeGlobal());
    }

    @Test
    void rutaConAliasInvalidoNoSeGuarda() {
        assertFalse(guardado.guardar(carpeta.resolve("progreso_ab.json").toString()));
        assertFalse(guardado.guardar(carpeta.resolve("partida.json").toString()));
        assertTrue(gestor.tomarNotificaciones().contains(GestorGuardado.MSG_ERROR_GUARDAR));
    }

    @Test
    void noQuedanArchivosTemporales() throws IOException {
        guardado.guardar(archivo.toString());
        try (var archivos = Files.list(carpeta)) {
            assertTrue(archivos.noneMatch(p -> p.toString().endsWith(".tmp")));
        }
    }
}
