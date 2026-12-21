# Pixel Academy · Mundo (M2) · v6, igual al diagrama general

Código de **Mundo (M2)** reorganizado para que tenga las mismas clases y relaciones que el bloque
**"Módulo 2 · Mundo y escenarios (diagrama nuevo)"** del diagrama general final 1.0.
Base: repositorio Darez-rxk/PixelAcademy, commit `a53b805`, el mismo código del zip anterior.

**Facultad = nivel del juego.** Juego recibe 3 `Facultad` (antes 3 `Nivel`).

## Qué cambió respecto al código anterior

| Antes (v5) | Ahora (diagrama general) |
|---|---|
| `FabricaNiveles` | `Mundo` → `Universidad.crear()` → `Facultad` |
| `Nivel` | `Facultad` (datos) + `ControladorNivel` (reglas) |
| `EstadoNivel` (enum) | `AccesoNivel` → `NIVELBloqueado` / `NIVELDesbloqueado`, más `Registro` para COMPLETADO |
| `Nivel.reiniciar()` | `ReinicioNivel.reiniciar()` / `restablecerElementos()` |
| `Nivel.reubicar()` | `ControladorNivel.reubicarJugador()` → `GestorPosicionJugador` (`ubicarEnInicio` / `reaparecer`) |
| `Nivel.getUltimoMensaje()` | `Notificador.mostrarMensaje()` |
| `Escenario` | `Escenarios` (con `Mapa`, `cargarMapa()`, `obtenerElemento()`) |
| `Escenario.aplicarColisiones` + `verificarObstaculoSolido` | `ControladorEscenarios.validarDesplazamiento()` |
| No existía | `EstadoElemento`: guarda puerta abierta, barricada rota, casillero abierto y objeto movido |
| `PuntoConexion` (una clase) | `PuntosConexion` → `Permitido` / `Restringido`, y `TransicionZona` (publica ZONA_INGRESADA) |
| `ElementoEscenario` + `Interactuable` + `Colisionable` | `ELEMENTOInteractivo`, `ELEMENTOColision`, `ELEMENTOPeligroso` |
| `ObstaculoPeligroso` + `TipoObstaculo` | `DerrameQuimicos` (15 %), `CableElectrico` (10 %), `VidriosRotos` (8 %), `Trampa` (7 %), `Pinchos` (5 %) |
| `Barricada` (recibirGolpe, recibirObjeto) | más `romperConHerramienta()` y `colisionar()` |
| `Puerta(conCerradura)` | `Puerta(llaveRequerida, condicionApertura)` + `verificarCondicion()` |
| `NPC(List<String> dialogo)` | `NPC(String dialogo)` + `iniciarDialogo()` |
| `Casillero` | más `entregarObjetos()` |

Se conservan todas las reglas: RN-08, RN-09, RN-12, RN-13, RN-27, RN-28, RN-33, RN-41, RN-42 y los rf de cada clase.

**Mejora de paso:** antes la caja (`ObjetoDesplazable`) no se podía empujar en el juego, porque Juego revisaba
"¿es sólido?" antes de avisar el choque. Ahora `validarDesplazamiento` empuja primero y luego valida.

### Detalles donde el diagrama no da el tipo

- `Posicion` del diagrama = `Vector2` de libGDX, igual que en los demás módulos.
- `Casillero.objetos` guarda los **ids** de los objetos (Anexo C.2), porque Inventario crea los `Objeto` desde su catálogo.
- `obtenerElemento(posicion)` devuelve `Object`, porque en el diagrama los tres tipos de elemento no tienen una clase padre común.
  Quien lo usa pregunta con `instanceof`.
- `Mapa` es una clase pequeña, porque el diagrama lo usa como tipo (`-mapa: Mapa`).

## Reparto sugerido

| Integrante | Clases | Responsabilidad |
|---|---|---|
| 1 | Mundo, Universidad, Facultad, ControladorNivel, AccesoNivel, NIVELBloqueado, NIVELDesbloqueado, Registro, ReinicioNivel | Niveles (facultades) y su estado |
| 2 | Escenarios, Mapa, ControladorEscenarios, EstadoElemento, GestorPosicionJugador | Escenario y movimiento validado |
| 3 | PuntosConexion, Permitido, Restringido, TransicionZona, Notificador | Paso entre escenarios y avisos |
| 4 | ELEMENTOInteractivo, Puerta, Casillero, NPC, ReceptorDeObjeto | Puertas, casilleros y NPC |
| 5 | ELEMENTOColision, Muro, Barricada, ObjetoDesplazable, ELEMENTOPeligroso y sus 5 subclases | Muros, barricadas, objetos y peligros |

## Cambios necesarios en otros módulos (ya aplicados en este proyecto)

Como cambian nombres de clases (`Nivel` pasa a `Facultad`, `Escenario` a `Escenarios`, y `Interactuable` a `ELEMENTOInteractivo`),
hay que reemplazar estos archivos de otros módulos. Son cambios mínimos de tipos y llamadas:

- `nucleo/Juego.java`: usa `Facultad`, `ControladorNivel` y `ControladorEscenarios`.
- `nucleo/EnsambladorJuego.java`: crea `Mundo` en lugar de `FabricaNiveles`.
- `personajes/Personaje.java`: `interactuar(ELEMENTOInteractivo)`.
- `combate/SistemaCombate.java`: `Escenarios` y `obtenerElemento`. En `combate/Jefe.java` solo cambia un comentario.
- `misiones/GestorMisiones.java` y `misiones/Progreso.java`: `List<Facultad>`.
- `aplicacion/PantallaJuego.java`: dibuja las 3 listas de elementos.
- Pruebas: `nucleo/DoblesModulos`, `JuegoTest`, `JugadorTest`, `misiones/NivelFalso`, `ProgresoTest`, `combate/Dobles`, `personajes/InteractuableEspia`.

Estos cambios ya están aplicados en esta copia del proyecto.

## Verificación

- Las pruebas del proyecto completo dan 412 correctas. Fallan 2 de Misiones (`GestorMisionesTest`), que ya fallaban
  antes de este cambio por el texto del catálogo de misiones del commit `a53b805`.
- Se probó el juego armado con `EnsambladorJuego`: nivel 2 bloqueado, entrar al nivel 1, cruzar al pasillo, abrir la puerta
  del aula, abrir el casillero, romper la barricada con 3 ataques, entrar al laboratorio, chocar con una mesa y reiniciar.
- Para correrlo: `./gradlew test` y `./gradlew lwjgl3:run`.
