/**
 * PROTOTIPO MVP (borrador para el hito del lunes 21). Lo mantiene el Módulo 0.
 *
 * <p>Muestra en una sola sala cómo se ven juntos los cinco módulos:
 * movimiento con colisiones (Mundo), salud y maná (Personajes), enemigos que
 * persiguen y atacan (Combate), casillero e inventario de 8 espacios
 * (Inventario) y misiones que avanzan con eventos (Misiones).</p>
 *
 * <p>Importante: estas clases son temporales y NO son las del diagrama. Lo
 * único real que usan es el núcleo: {@code BusEventos}, {@code EventoJuego},
 * {@code TipoEvento}, {@code ObservadorEventos}, {@code AccionJugador} y
 * {@code MapaControles}. Cuando cada módulo termine sus clases, la pantalla
 * pasa a usar {@code Juego} y este paquete se borra.</p>
 *
 * <p>Los valores salen del ERS (Anexos A.2, A.3, B.3, C.2, D.1 y RN-22 a
 * RN-26, RN-41). Los que el ERS no fija (velocidades, tamaños, distancia del
 * ataque) están marcados como "valor del prototipo".</p>
 */
package pixelacademy.prototipo;
