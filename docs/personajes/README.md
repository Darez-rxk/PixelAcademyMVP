# Módulo 1 · Personajes (`pixelacademy.personajes`)

Basado en el ERS v1.4, el contrato v5 y el diagrama final 1.0 (historial en `docs/integracion/HISTORIAL_v5.md`). Diagrama del módulo: [`diagrama_personajes.puml`](diagrama_personajes.puml) (PlantUML). Código en `core/src/main/java/pixelacademy/personajes/`.

## 1. Revisión de las clases contra el ERS

| Requisito / regla | Dónde se cumple |
| --- | --- |
| rfcp1 nombre de 3 a 20 alfanuméricos | Lo valida `Juego.validarNombre` (M0). `Personaje` recibe el nombre ya validado. |
| rfcp2 apariencia, rasgos por defecto | `Apariencia`: un rasgo nulo o vacío toma el valor por defecto. |
| rfcp3 seleccionar personaje | `Juego.seleccionarPersonaje` (M0), que guarda a cada personaje por su nombre. |
| rfcp4, RN-01 salud 100, maná 20, ataque 10, defensa 5 | Constructor de `Personaje` + `inicializarAtributosBase`. |
| rfa5 daño sin bajar de cero; RN-25 invulnerabilidad 0,60 s | `Personaje.recibirDanio`. |
| rfa6 / rfa10 recuperar salud o maná sin superar el máximo | `Personaje.recuperar` (devuelve true solo si se aplicó). |
| rfa7, rfa8, RN-04, RN-24 derrota declarada solo por Personajes | `alSerDerrotado` publica `PERSONAJE_DERROTADO` una sola vez; `puedeActuar` = no derrotado. |
| rfa9, RN-41 reaparición | `Personaje.reaparecer(puntoInicio)`: salud y maná al máximo; conserva mejoras, experiencia y habilidades. |
| rfa11, RN-05 conservar estado al cambiar de nivel | El mismo objeto `Personaje` pasa de un nivel a otro; no se reinicia nada. |
| rfh12, rfh13, RN-07 desbloquear y equipar (máx. 3, sin duplicados) | `GestorHabilidades.desbloquear` / `equipar`. |
| rfh14, rfh15, RN-03 ejecutar con validación de maná | `Habilidad.ejecutar` → `Personaje.consumirMana`. |
| Anexo A.3 costos, duración y recarga | `DobleSalto` (4, instantánea, 1 s), `CarreraVeloz` (6, 3 s, 5 s, +50 %, 0,25 s invulnerable), `RegeneracionMana` (2, 5 s, 15 s, 2 maná/s). |
| rfep16, rfep17, rfep19, RN-06 mejoras con tope 200 / 50 | `Personaje.aplicarEvolucion` + `EvolucionPersonaje.autorizarMejora`. |
| rfep18 contar mejoras | `EvolucionPersonaje` (contador privado). |
| rfep20 recompensas EXPERIENCIA y PODER | `EvolucionPersonaje.recibirRecompensa` y `GestorHabilidades.recibirRecompensa` (publica `PODER_DESBLOQUEADO`). |

Lo que faltaba en el contrato v3 (constructor de Combatiente, lectura de Recompensa, bus en Personaje, equipar y registrar receptores, movimiento validado) quedó resuelto en la v4.

**Qué sobra:** nada. Todas las clases del módulo cubren algún requisito.

## 2. Decisiones de diseño (para exponer)

- **Herencia (punto 1):** `Personaje extends Combatiente`. Salud, ataque, defensa y posición viven en Combatiente; Personaje agrega solo lo suyo (maná, invulnerabilidad, movimiento, habilidades). Sobrescribe `recibirDanio` para la invulnerabilidad y `alSerDerrotado` porque la derrota la declara Personajes (RN-24).
- **Responsabilidad única (S):** `Personaje` coordina, `GestorHabilidades` decide qué habilidad hay en cada ranura, `EvolucionPersonaje` conoce los topes y la experiencia, `Apariencia` solo guarda rasgos.
- **Abierto/cerrado (O) con Método Plantilla:** `Habilidad.ejecutar()` fija los pasos comunes (recarga → validar y descontar maná → efecto → iniciar recarga). Cada subclase solo escribe `aplicarEfecto`. Una habilidad nueva no cambia `Habilidad` ni `GestorHabilidades` (solo se agrega al catálogo).
- **Sustitución (L):** cualquier `Habilidad` sirve en cualquier ranura; ninguna puede saltarse la validación de maná porque `ejecutar` no se sobrescribe.
- **Segregación de interfaces (I):** Misiones ve a `EvolucionPersonaje` y a `GestorHabilidades` solo como `ReceptorRecompensa`; Mundo ve elementos como `Interactuable`.
- **Inversión de dependencias (D):** Personaje publica en `BusEventos` sin conocer a quién escucha (Juego, Combate, Misiones).
- **Pedir acciones, no datos:** Inventario no lee la salud; llama a `recuperar` o `aplicarEvolucion` y Personaje responde true/false. `Direccion` sabe hacia dónde mueve, así `mover` no necesita un `switch`.
- **Efectos sostenidos:** Carrera veloz y Regeneración de maná duran varios segundos. Personaje lleva esos temporizadores en atributos privados y los avanza en `actualizarRecarga(delta)` (redefinido de Combatiente), que también avanza la invulnerabilidad, el salto y las recargas de las habilidades.
- **Métodos de paquete:** las habilidades piden su efecto a Personaje con métodos sin modificador (`acelerar`, `regenerarMana`, `saltarEnElAire`), que no forman parte de la API pública.

## 3. Pruebas

`core/src/test/java/pixelacademy/personajes/` (JUnit 5): 68 pruebas para `Personaje`, `GestorHabilidades`, `Habilidad`, `EvolucionPersonaje` y `Apariencia`.

Dobles de otros módulos (solo en `test`): `BusEventosEspia` (M0), `InventarioDoble` (M3), `InteractuableEspia` y `ReceptorDeObjetoDoble` (M2), `GestorMisionesEspia` (M5).

Las 68 pasan compiladas contra el código real de Combate, Inventario, Misiones y Mundo de `/mnt/project-files/codigo/`. El núcleo (`BusEventos`, `EventoJuego`) está simulado hasta que M0 lo entregue.

## 4. REPORTE DE INTEGRACIÓN (sesión 2, contrato v4)

```
REPORTE DE INTEGRACIÓN
Módulo: 1 · Personajes
Fecha: 19/12/2026
Contrato base: versión 4
Estado:
  Terminadas: Personaje, EvolucionPersonaje, Apariencia, GestorHabilidades, Habilidad,
    DobleSalto, CarreraVeloz, RegeneracionMana, Direccion, AtributoVital (68 pruebas JUnit 5, pasan contra el código real de M2, M3, M4 y M5).
  En curso: ninguna.
  Pendientes: compilar contra el núcleo real (M0).
Cambios en firmas públicas o protegidas: ninguno fuera de lo aprobado en la v4.
  Aplicado: constructor (nombre, apariencia, bus, catalogo) con super(100, 10, 5, (0,0), 0.40f);
  equiparHabilidad; registrarReceptores (EXPERIENCIA, PODER y OBJETO); actualizarRecarga
  redefinido; calcularSiguientePosicion y ubicarEn; recibirEntrega, recogerBotin,
  seleccionarObjeto, usarObjetoSeleccionado, descartarObjetoSeleccionado, mostrarInventarioEn,
  registrarEstadoDeIngreso y restablecerEstadoDeIngreso; gets de pantalla;
  estaEnAlcanceDeAtaque(distancia) con 48 px sin arma (pedido de M4).
  +calcularRecargaDeAtaque(): float = inventario.calcularRecargaConArma(0.40f) (pedido de M4, PR 7).
  Motivo: el contrato v4 dice que Personaje aplica la recarga del arma, pero la recarga de
  Combatiente es privada y fija desde su constructor (clase congelada), así que Personaje no
  puede cambiarla. Combate debe usar este valor al iniciar la recarga tras cada ataque.
  El constructor acepta apariencia null (apariencia por defecto) y catálogo null (catálogo
  vacío), y si el bus es null crea uno propio para el Inventario.
  Retirado: tieneNombre (rechazado). PERSONAJE_DERROTADO usa el nombre en minúsculas.
Cambios que pido a otros módulos:
  - M4: ya se puede borrar el #Combatiente() vacío; Personaje llama a super(...) de 5 parámetros.
    Combatiente tiene un ubicarEn(Vector2) de paquete y Personaje uno público con la misma firma;
    no se pisan (paquetes distintos), pero conviene saberlo.
  - M3: su doble PersonajeFalso (pruebas) usa el constructor viejo Personaje(nombre, apariencia);
    debe pasar a new Personaje("prueba", apariencia, bus, catalogo) o (…, null, null).
  - M4: su Dobles.InventarioDoble hace super(null, bus), pero Inventario exige catálogo no nulo
    (requireNonNull): 3 pruebas de EnemigoTest fallan con NullPointerException. Usar new CatalogoObjetos().
  - M0: llamar una vez por fotograma a personaje.actualizarRecarga(delta) (y que SistemaCombate
    no lo llame también). El punto de inicio del nivel se fija con personaje.ubicarEn(punto).
Puntos de integración listos para probar: 1 (con el Combatiente real), 2, 6, 8 y 9 (con dobles).
Supuestos o dudas sobre el ERS (siguen abiertas):
  1. Velocidad del personaje: 150 px/s provisional (no está en el ERS).
  2. Duración del salto: 0,5 s provisional (no está en el ERS).
  3. "Incapacidad" (rfa7) no está definida: puedeActuar = no derrotado.
  4. Opciones y valores por defecto de la apariencia (Anexo A.1) no están listados.
  5. Doble salto usado en el suelo = salto normal. Sin desequipar habilidades (no está en el ERS).
  6. ¿La salud actual sube con tonico_vitalidad? Hoy solo sube la máxima.
```
