# Módulo 0 · Núcleo e integración: reporte y registro

## Registro de integración (19/12/2026)

**Contrato vigente:** versión 4 (`docs/contrato_integracion_v4.md`).

| Módulo | Estado | Pruebas | Integrado en el repo |
| --- | --- | --- | --- |
| M0 Núcleo | Juego, Jugador, BusEventos, EventoJuego, TipoEvento, ObservadorEventos, ReceptorRecompensa, AccionJugador, MapaControles, EnsambladorJuego; pantallas PantallaJuego y prototipo | sí | sí |
| M1 Personajes | Terminado según v4 | sí | sí |
| M2 Mundo | Nivel 1 completo; niveles 2 y 3 con escenarios vacíos | sí | sí |
| M3 Inventario | Terminado según v4 | sí | sí |
| M4 Combate | Terminado según v4 (refuerzos del director y efectos de estado pendientes) | sí | sí |
| M5 Misiones | Lógica terminada; HUD de ayuda (F1) e historial (J) pendientes | sí | sí |

Total: 381 pruebas JUnit 5 en verde (`gradlew test`).

| Punto | Estado |
| --- | --- |
| 1 Personaje hereda de Combatiente | Listo: super(100, 10, 5, inicio, 0.40f) |
| 2 Personaje contiene Inventario | Listo: calcularAtaque y estaEnAlcanceDeAtaque usan el arma |
| 3 Escenario contiene Enemigo; Nivel conoce a su Jefe | Listo: FabricaNiveles + CatalogoEnemigos; Juego crea los jefes (EnsambladorJuego) |
| 4 SistemaCombate consulta Escenario | Listo: Juego llama a actualizar y procesarAtaquePersonaje con el escenario en curso |
| 5 Inventario usa un ReceptorDeObjeto | Listo: Juego busca el elemento cercano y llama a usarObjetoSeleccionado |
| 6 Casillero y Enemigo entregan objetos | Listo: Personaje.recibirEntrega y recogerBotin |
| 7 Progreso lee niveles y misiones | Listo: GestorMisiones.calcularProgreso(progreso, niveles) tras la victoria |
| 8 BusEventos | Listo: tabla de idReferencia en el contrato v4 |
| 9 ReceptorRecompensa | Listo: HABILITAR_JEFE fijo, DESBLOQUEO_ZONA al iniciar el nivel, el resto con Personaje.registrarReceptores |

## Decisiones de diseño del núcleo (para exponer)

- **Observador (BusEventos):** quien publica no conoce a quien escucha. Combate publica ENEMIGO_DERROTADO sin saber que
  Misiones existe; agregar un nuevo oyente no cambia a nadie (abierto/cerrado).
- **Juego orquesta, no decide reglas (SRP):** daño, colisiones, misiones e inventario viven en su módulo. Juego solo
  pide acciones: `nivel.evaluarVictoria()`, `personaje.calcularSiguientePosicion(...)`, `escenario.hayObstaculoSolido(...)`.
- **Inyección de dependencias (DIP):** Juego recibe sus partes por constructor; `EnsambladorJuego` es el único lugar que
  conoce constructores y catálogos (raíz de composición). Por eso las pruebas de Juego usan dobles.
- **Jugador traduce, Juego ejecuta:** las teclas se convierten en `AccionJugador` con `MapaControles` (tabla única del
  ERS 3.1.4, sin teclas repetidas). Cambiar un control no toca Juego.
- **Movimiento validado:** Personaje propone la siguiente posición, Escenario la valida (rfmn1, rfmn2) y Personaje se
  ubica. Ninguno de los dos conoce al otro más de lo necesario.
- **EventoJuego inmutable y validado:** un id mal escrito falla en las pruebas del módulo que lo publica, no en Misiones.
- **Dominio sin LibGDX gráfico:** solo `aplicacion` y `prototipo` usan `Gdx.*`; el resto se prueba sin ventana.

## REPORTE DE INTEGRACIÓN

```
REPORTE DE INTEGRACIÓN
Módulo: 0 · Núcleo e integración (Juego)
Fecha: 19/12/2026
Contrato base: versión 4
Estado:
  Terminadas: BusEventos, EventoJuego, TipoEvento, ObservadorEventos, ReceptorRecompensa, Juego, Jugador,
    AccionJugador, MapaControles, EnsambladorJuego, PixelAcademyApp, PantallaJuego.
  En curso: pantalla de juego con sprites y Scene2D (hoy figuras simples).
  Pendientes: pantallas de creación/selección de personaje (M1), lista de niveles (M2), ayuda F1 e historial J (M5),
    guardado y carga de partida.
Cambios en firmas públicas o protegidas:
  - Todos los de la sección "Cambios de la versión 4" del contrato.
  - EventoJuego.coincideCon(tipo, null) coincide con cualquier entidad del tipo.
  - +Juego(bus, niveles, sistemaCombate, gestorMisiones, progreso, gestorGuardado, catalogo: CatalogoObjetos).
  - +Juego.ejecutarAccion(accion), +seleccionarObjeto(indice), +consultarMensaje(), +estaEnPausa(),
    +describirMisiones(), +tomarNotificaciones(), +getPersonajeActivo(), +getNivelActual() (pantalla).
Cambios que pido a otros módulos:
  - M2, Nivel.reubicar(personaje): usar personaje.ubicarEn(punto) si no está derrotado (rfmn4); hoy solo reaparecer.
Puntos de integración listos para probar: 1, 2, 3, 4, 5, 6, 7, 8, 9.
Supuestos o dudas sobre el ERS:
  1. Un nombre de personaje repetido se rechaza (el nombre es el alias del archivo de progreso, Anexo E.1.3).
  2. Mientras no exista la pantalla de creación (M1), el juego crea el personaje "Andres" y entra al Nivel 1.
  3. Velocidad de movimiento, tamaños de dibujo y el tamaño de escenario 800x480 no están en el ERS.
  4. Dudas abiertas del contrato v4 (objetos esenciales, ids de puertas, lugares bloqueados, guardado).
```
