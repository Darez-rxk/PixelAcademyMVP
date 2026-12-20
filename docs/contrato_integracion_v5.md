# Contrato de integración v5 (diagrama final 1.0)

El contrato v5 **mantiene todo el contrato v4** (`docs/contrato_integracion_v4.md`) y cambia solo lo de esta tabla.
El plan completo de la ronda, módulo por módulo, está en `docs/integracion/plan_v5.md`.

## Firmas compartidas que cambian

| v4 | v5 | Dueño | Motivo |
|---|---|---|---|
| `ObservadorEventos.alRecibirEvento(EventoJuego): void` | `ObservadorEventos.recibirEvento(EventoJuego): void` | Núcleo | Convención del diagrama final: los métodos empiezan con un verbo. |
| `EventoJuego.coincideCon(TipoEvento, String): boolean` | `EventoJuego.verificarCoincidencia(TipoEvento, String): boolean` | Núcleo | Las consultas booleanas empiezan con `verificar`. |
| `enum AtributoVital {SALUD, MANA}` | `enum TipoAtributo {SALUD, MANA}` | Personajes | El nombre AtributoVital pasa a la clase nueva. |
| — | `final class AtributoVital` (paquete `personajes`) | Personajes | Salud y maná con una sola regla de mínimo y máximo. |
| — | `Juego.iniciarJuego(): void` · `Juego.finalizarJuego(): void` · `Juego.verificarTerminado(): boolean` | Núcleo | El diagrama final agrega el inicio y el fin de la partida. |

## AtributoVital (clase)

```java
public AtributoVital(TipoAtributo tipo, int valorMaximo)   // empieza lleno
public int consumir(int cantidad)        // resta hasta 0; devuelve lo restado
public int recuperar(int cantidad)       // suma hasta el máximo; devuelve lo sumado
public void aumentarMaximo(int cantidad) // mejora permanente; el actual no cambia
public boolean verificarAgotado()        // valor actual == 0
public void restablecer()                // vuelve a llenarlo
public boolean verificarSuficiente(int costo)
public boolean verificarTipo(TipoAtributo tipo)
public int obtenerValorActual()          // solo para HUD y pruebas
public int obtenerValorMaximo()
```

## Fin de la partida

- `Juego.finalizarJuego()` solo actúa si los 3 niveles están en `EstadoNivel.COMPLETADO`. Marca la partida como
  terminada, recalcula `Progreso` y deja el mensaje `"¡Felicidades! Completaste Pixel Academy"`.
- Juego lo llama solo al declarar la victoria de un nivel. Desde ese momento `ejecutarAccion` y `actualizar` no
  hacen nada.
- `Juego.iniciarJuego()` deja la partida sin nivel en curso, sin pausa y sin mensaje. `PixelAcademyApp` lo llama al
  arrancar.

## Convención de nombres v5 (para todos los módulos)

- Las consultas `boolean` públicas empiezan con `verificar…` (`estaVacio` → `verificarVacio`, `puedeCruzar` →
  `verificarAcceso`).
- No hay `get…` en el diagrama. Si una pantalla necesita un dato, se usa `obtener…` o `consultar…`.
- Quien renombra un método de su módulo actualiza también las llamadas en otros paquetes y en los tests, en el
  mismo PR.
