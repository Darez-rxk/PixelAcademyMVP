# Plan v5: llevar el diagrama "Pixel_Academy_Diagrama_General_final1.0" al código

Fecha: 20/12/2026 · Responsable de integración: M0 (Andrés)
Base: rama `main` en el commit 20dca56 (PR #8): 382 tests en verde y el MVP jugable.

## 1. Qué cambió en el diagrama final 1.0 (comparado con el diagrama general anterior)

Se comparó clase por clase con un script. **No se quitó ninguna clase.** Los cambios son de tres tipos:

1. **Convención de nombres** (en todos los módulos). Las consultas que devuelven `boolean` empiezan con
   `verificar…`, los getters pasan a `obtener…` y el observador usa `recibirEvento`.
   Ejemplos: `estaVacio` → `verificarVacio`, `coincideCon` → `verificarCoincidencia`, `alRecibirEvento` → `recibirEvento`.
2. **Personajes reestructurado.**
   - Clase nueva **MovimientoPersonaje**: mover, saltar, velocidad y saltos.
   - **AtributoVital** deja de ser enum y pasa a ser clase: `tipo`, `valorActual`, `valorMaximo`, con
     `consumir`, `recuperar`, `aumentarMaximo` y `verificarAgotado`.
   - Enum nuevo **TipoAtributo** con SALUD y MANA.
   - `Combatiente.salud` y `Personaje.mana` pasan a ser `AtributoVital`.
   - Personaje se simplifica y delega en sus partes. **Evolucion** solo conserva `aplicarEvolucion`.
3. **Núcleo.** Juego agrega `iniciarJuego()` y `finalizarJuego()`, que también resuelven la inconsistencia 12
   del documento de integración: no había un estado de fin de juego.

Lo demás de Combate, Inventario y Mundo (controladores, Facultad, Evento*…) queda **igual que en el diagrama
anterior**. Ya estaba aceptado con su correspondencia en el código (documento de integración, sección 2), así que
**no se reescriben esos módulos**: se mantienen las clases actuales y el MVP.

## 2. Reglas de esta ronda

- Cada PR mantiene **todos los tests en verde** y el MVP (`./gradlew lwjgl3:run`) jugable.
- Si un PR renombra un método **de su propio módulo**, también actualiza las llamadas en otros paquetes y en los
  tests. Es un cambio mecánico, no de lógica, y se dice en la descripción del PR.
- Atributos privados, nada de get/set en el diagrama, pedir acciones y JUnit 5 con dobles de prueba.
- Cada PR lleva su sección de **historial de cambios** (qué clase, qué cambió, por qué) para el documento final.

## 3. Firmas compartidas nuevas o cambiadas (contrato v5) — las pone el PR del Núcleo

| Firma v4 | Firma v5 | Dueño | Lo usan |
|---|---|---|---|
| `ObservadorEventos.alRecibirEvento(EventoJuego)` | `ObservadorEventos.recibirEvento(EventoJuego)` | Núcleo | Juego, SistemaCombate, GestorMisiones, prototipo |
| `EventoJuego.coincideCon(TipoEvento, String)` | `EventoJuego.verificarCoincidencia(TipoEvento, String)` | Núcleo | Misiones, Combate, Juego |
| `enum AtributoVital {SALUD, MANA}` | `enum TipoAtributo {SALUD, MANA}` | Personajes (lo adelanta el Núcleo) | Inventario (Consumible, CatalogoObjetos), Personajes |
| — | `class AtributoVital(tipo: TipoAtributo, valorMaximo: int)` con `+consumir(cantidad: int): int`, `+recuperar(cantidad: int): int`, `+aumentarMaximo(cantidad: int): void`, `+verificarAgotado(): boolean` | Personajes (lo adelanta el Núcleo) | Combate (Combatiente.salud), Personajes (Personaje.mana) |
| — | `Juego.iniciarJuego(): void`, `Juego.finalizarJuego(): void` | Núcleo | PantallaJuego |

El Núcleo adelanta TipoAtributo y AtributoVital porque Combate y Personajes los necesitan los dos. Así ninguno
espera al otro.

## 4. Cambios por módulo (cada hilo hace su PR)

### PR 1 · Núcleo (M0, lo hago yo)
- Las firmas de la tabla 3, con todas sus llamadas actualizadas.
- `Juego.iniciarJuego()`: deja el juego en el estado inicial (nivel 1 desbloqueado, sin pausa ni mensaje).
- `Juego.finalizarJuego()`: se llama cuando se completa el nivel 3; marca el juego como terminado, muestra el
  mensaje final y recalcula el progreso.
- `docs/contrato_integracion_v5.md` y el historial de cambios del Núcleo.

### PR 2 · Combate y enemigos (después del PR 1)
- `Combatiente`: `saludActual/saludMaxima` → `salud: AtributoVital`; `estaDerrotado()` → `verificarVida()`
  (devuelve lo contrario); `curar(cantidad): int` público y `alSerDerrotado()` → `#derrotar()`;
  `recibirDanio(cantidad): int` devuelve el daño aplicado.
- Actualizar el override de `derrotar()` en Personaje, Enemigo y Jefe (mecánico).
- `Jefe.verificarFaseDos()`, `HabilidadEnemigo.estaDisponible()` → `verificarRecarga()`.

### PR 3 · Inventario y objetos (después del PR 2)
- `Objeto.puedeApilarseCon` → `verificarApilamiento`, `puedeDescartarse` → `verificarDescarte`, `id()` → `obtenerId()`.
- `Slot.estaVacio` → `verificarVacio`, `puedeApilar` → `verificarApilamiento`.
- `UtilizableEnEscenario`, `Herramienta`, `Llave`: `esCompatibleCon` → `verificarCompatibilidad`,
  `seConsumeAlUsar` → `verificarConsumo`. Actualizar las llamadas en Puerta y Barricada.
- `Equipable`/`Arma`: `estaEnAlcance` → `verificarAlcance`. `CatalogoObjetos.existe` → `verificarExistencia`.
- `Inventario.hayCapacidad` → `verificarCapacidad`.

### PR 4 · Personajes (después del PR 3)
- `MovimientoPersonaje` nuevo, con la lógica de mover, saltar y velocidad que hoy está en Personaje.
  DobleSalto sube `saltosMaximos` a 2 y CarreraVeloz usa `modificarVelocidad`.
- `Personaje.mana: AtributoVital`, delegación en MovimientoPersonaje y `derrotar()`.
  Personaje **mantiene** sus métodos públicos actuales (mover, saltar…), que delegan. Así Juego y Combate no cambian.
- `EvolucionPersonaje` → `Evolucion`, con `aplicarEvolucion(atributo: TipoAtributo, cantidad: int)`.
- `Habilidad.estaDisponible` → `verificarDisponibilidad`.
- `Apariencia.crearApariencia(...)` y `Personaje.crearPersonaje(...)`: en Java el constructor se llama como la
  clase. Se agregan como **métodos de fábrica estáticos** y el constructor se mantiene.

### PR 5 · Mundo y escenarios (después del PR 4)
- `PuntoConexion.puedeCruzar` → `verificarAcceso`, `Nivel.puedeIniciarse` → `verificarIngreso`.
- Los demás `es…/esta…/puede…` públicos del módulo pasan a `verificar…`.

### PR 6 · Misiones y progreso (después del PR 5)
- `Mision.puedeActivarse` → `verificarActivacion`, `estaCompleta` → `verificarCompletitud`;
  `Objetivo.estaCumplido` → `verificarCumplimiento`.
- Los demás `es…/esta…` públicos del módulo pasan a `verificar…`.

## 5. Orden de los PR y por qué

`Núcleo → Combate → Inventario → Personajes → Mundo → Misiones`, uno tras otro, y cada uno parte del `main`
con el anterior ya fusionado.

- Combate va antes que Personajes porque Personaje hereda de Combatiente: `derrotar()` y `salud` cambian ahí.
- Inventario va antes que Personajes y Mundo porque los dos llaman a sus métodos renombrados.
- Mundo y Misiones solo renombran lo suyo: van al final y casi no chocan con nadie.

## 6. Puntos del diagrama que no se pueden copiar tal cual en Java (se resuelven así)

| Diagrama | Problema | Solución |
|---|---|---|
| `Personaje.crearPersonaje(...)`, `Apariencia.crearApariencia(...)` como constructores | En Java el constructor se llama como la clase | Método de fábrica estático con ese nombre |
| `Personaje.reaparecer()` sin parámetro | Nivel lo llama con el punto de inicio | Se mantiene `reaparecer(puntoInicio)` y se agrega la versión sin parámetro, que usa el último punto |
| `Evolucion.aplicarEvolucion(atributo: AtributoVital, …)` | AtributoVital ahora es clase | Recibe `TipoAtributo` |
| Combatiente con atributos `#` y `posX/posY` | El contrato pide privados y `Vector2` | Se mantiene lo del código (decisión del 20/12: el diagrama sigue al código) |
| Controladores, Facultad, Evento* | Ya tienen correspondencia en el código | Sin cambios en esta ronda (documento de integración, secciones 2 y 9) |
