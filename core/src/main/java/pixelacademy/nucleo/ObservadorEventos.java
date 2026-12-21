package pixelacademy.nucleo;

/**
 * Clase compartida congelada (contrato v3, punto 8).
 * La implementa toda clase que necesite enterarse de lo que pasa en el juego
 * sin conocer a quien lo provocó (Juego, SistemaCombate, GestorMisiones).
 */
public interface ObservadorEventos {
    void recibirEvento(EventoJuego evento);
}
