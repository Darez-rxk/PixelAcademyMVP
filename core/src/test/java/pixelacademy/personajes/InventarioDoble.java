package pixelacademy.personajes;

import java.util.ArrayList;
import java.util.List;

import pixelacademy.inventario.CatalogoObjetos;
import pixelacademy.inventario.Inventario;
import pixelacademy.mundo.ReceptorDeObjeto;
import pixelacademy.nucleo.BusEventos;

/**
 * Doble de Inventario (Módulo 3): simula un arma con bono fijo y anota qué le pidió
 * Personaje, para comprobar las delegaciones del contrato v4.
 */
class InventarioDoble extends Inventario {
    private final int bonoArma;
    private int ultimoAtaqueBaseRecibido = -1;
    private final List<String> pedidos = new ArrayList<>();

    InventarioDoble(int bonoArma) {
        super(new CatalogoObjetos(), new BusEventos());
        this.bonoArma = bonoArma;
    }

    @Override
    public int calcularAtaqueConArma(int ataqueBase) {
        ultimoAtaqueBaseRecibido = ataqueBase;
        return ataqueBase + bonoArma;
    }

    @Override
    public boolean recibirEntrega(String idEntrega, List<String> idsObjetos) {
        pedidos.add("recibirEntrega:" + idEntrega + ":" + idsObjetos.size());
        return true;
    }

    @Override
    public void seleccionarSlot(int indice) {
        pedidos.add("seleccionarSlot:" + indice);
    }

    @Override
    public boolean usarSobrePersonaje(Personaje personaje) {
        pedidos.add("usarSobrePersonaje");
        return true;
    }

    @Override
    public boolean usarSobreElemento(Personaje personaje, ReceptorDeObjeto receptor) {
        pedidos.add("usarSobreElemento");
        return true;
    }

    @Override
    public boolean descartarSeleccionado() {
        pedidos.add("descartarSeleccionado");
        return true;
    }

    @Override
    public void registrarEstadoDeIngreso() {
        pedidos.add("registrarEstadoDeIngreso");
    }

    @Override
    public void restablecerEstadoDeIngreso() {
        pedidos.add("restablecerEstadoDeIngreso");
    }

    @Override
    public boolean estaEnAlcanceConArma(float distancia, float alcanceBase) {
        return distancia <= alcanceBase + bonoArma;
    }

    @Override
    public float calcularRecargaConArma(float recargaBase) {
        return recargaBase * 1.5f;
    }

    int ultimoAtaqueBaseRecibido() {
        return ultimoAtaqueBaseRecibido;
    }

    List<String> pedidos() {
        return pedidos;
    }
}
