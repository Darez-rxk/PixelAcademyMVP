# Pixel Academy

Videojuego 2D en Java 21 con LibGDX (curso GR2SW 2026-B, Quantum Games).
Documentos que mandan: ERS v1.4 y `docs/contrato_integracion_v4.md`.

## Cómo ejecutarlo

Requisito: JDK 21. No hace falta instalar Gradle: el proyecto trae `gradlew`.

```
gradlew lwjgl3:run      # abre el juego (en Windows: gradlew.bat lwjgl3:run)
gradlew test            # corre todas las pruebas JUnit 5
gradlew lwjgl3:jar      # genera lwjgl3/build/libs/PixelAcademy.jar ejecutable
```

En IntelliJ IDEA: *File > Open*, elegir la carpeta del proyecto y aceptar "Load Gradle project".
Para jugar desde el IDE, ejecutar `pixelacademy.lwjgl3.Lwjgl3Launcher` con el directorio de trabajo en `assets/`.

Controles (ERS 3.1.4): WASD o flechas mover · K o clic atacar · E interactuar · Q usar objeto · X descartar ·
rueda del mouse elegir espacio · 1, 2, 3 habilidades · M o Tab plegar misiones · Esc pausa.

## Estructura

```
core/src/main/java/pixelacademy/
  nucleo/       M0  Juego, Jugador, BusEventos, EventoJuego, TipoEvento, ObservadorEventos, ReceptorRecompensa, AccionJugador, MapaControles
  personajes/   M1  Personaje, Apariencia, habilidades, evolución
  mundo/        M2  Nivel, Escenario, elementos del escenario
  inventario/   M3  Inventario, Slot, CatalogoObjetos, objetos
  combate/      M4  Combatiente, Enemigo, Jefe, SistemaCombate
  misiones/     M5  GestorMisiones, Mision, Objetivo, Logro, Recompensa, Progreso, GestorGuardado
  aplicacion/   M0  PixelAcademyApp (arranque de LibGDX)
  prototipo/    M0  prototipo del MVP (temporal, se borra cuando los módulos estén conectados)
core/src/test/java/pixelacademy/<modulo>/   pruebas JUnit 5 de cada módulo
assets/datos/                               catálogos (objetos, misiones)
lwjgl3/                                     lanzador de escritorio
```

Regla de oro: cada módulo trabaja solo en su paquete. Los cambios en firmas públicas se piden al chat de integración (M0)
con un REPORTE DE INTEGRACIÓN y quedan en el contrato.

## LibGDX en 5 minutos (para el equipo)

LibGDX es una biblioteca para hacer juegos en Java. No es un motor con editor visual: todo se escribe en código.

1. **El bucle del juego.** Un juego no espera clics como una app normal: unas 60 veces por segundo LibGDX llama a
   `render(delta)`. En cada llamada se lee el teclado, se actualiza la lógica y se dibuja toda la pantalla de nuevo.
   `delta` es el tiempo en segundos desde el fotograma anterior (unos 0,016 s); por eso las velocidades se multiplican
   por delta: `x += velocidad * delta` mueve igual en una PC rápida o lenta.
2. **Game y Screen.** `PixelAcademyApp extends Game` es la aplicación; cada pantalla (menú, creación de personaje,
   juego) es un `Screen` con `show()`, `render(delta)`, `resize()` y `dispose()`. Se cambia de pantalla con `setScreen(...)`.
3. **Lanzador.** `Lwjgl3Launcher` (módulo `lwjgl3`) solo abre la ventana de Windows y arranca `PixelAcademyApp`.
   Todo el juego vive en `core`, que no depende de la plataforma.
4. **Dibujar.** `SpriteBatch` dibuja imágenes y texto (`BitmapFont`); `ShapeRenderer` dibuja rectángulos y círculos
   (lo usa el prototipo mientras no hay sprites). Todo dibujo va entre `begin()` y `end()`.
5. **Cámara y viewport.** `OrthographicCamera` + `FitViewport(960, 540)`: el juego se diseña en 960×540 "unidades" y
   LibGDX lo escala a la ventana (1366×768 mínimo según el ERS) sin deformarlo. El origen (0,0) está abajo a la izquierda.
6. **Entrada.** Para teclas mantenidas (mover) se consulta `Gdx.input.isKeyPressed(Keys.W)` en cada fotograma; para
   pulsaciones (atacar, usar) se usa un `InputAdapter` con `keyDown`. Las teclas son números de `Input.Keys`.
7. **Recursos.** Imágenes, sonidos y catálogos van en `assets/` y se leen con `Gdx.files.internal("datos/archivo")`.
   Las texturas y fuentes se liberan con `dispose()`.
8. **Matemática útil.** `Vector2` (posiciones), `Rectangle` (colisiones con `overlaps`), `MathUtils`.
9. **Interfaz (HUD y menús).** El ERS pide Scene2D: `Stage` + `Table` + `Label`/`TextButton`. Se usará para las
   pantallas de creación de personaje, misiones e inventario.

Las clases del dominio (Juego, Personaje, Inventario...) **no** usan `Gdx.*`: así se prueban con JUnit sin abrir ventana.
Solo las pantallas tocan LibGDX gráfico.
