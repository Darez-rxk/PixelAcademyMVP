# Historial de cambios v5 (diagrama final 1.0)

Cada PR de la ronda v5 agrega aquí su sección. Formato: clase · cambio · por qué.

## PR Núcleo (M0)

| Clase | Cambio | Por qué |
|---|---|---|
| ObservadorEventos | `alRecibirEvento` → `recibirEvento` | Diagrama final 1.0: los métodos empiezan con un verbo. Se actualizaron Juego, SistemaCombate, GestorMisiones, TableroMisionesPrototipo y los tests. |
| EventoJuego | `coincideCon` → `verificarCoincidencia` | Convención `verificar…` para consultas booleanas. Se actualizaron los usos en Misiones (Objetivo, Logro, GestorMisiones), Combate, Juego, prototipo y tests. |
| TipoAtributo (nuevo nombre) | El enum `AtributoVital {SALUD, MANA}` pasa a llamarse `TipoAtributo` | El diagrama final usa AtributoVital como clase. Se actualizaron Consumible, ConsumibleEvolucion, CatalogoObjetos, Personaje, EvolucionPersonaje y los tests. Comportamiento sin cambios. |
| AtributoVital (clase nueva) | Valor actual y máximo con `consumir`, `recuperar`, `aumentarMaximo`, `verificarAgotado`, `restablecer` | Lo usan Combatiente (salud) y Personaje (maná) en los PR de Combate y Personajes. La adelanta el Núcleo para que ninguno espere al otro. 6 pruebas nuevas. |
| Juego | `iniciarJuego()`, `finalizarJuego()` y `verificarTerminado()`; acciones y `actualizar` se ignoran con el juego terminado | Diagrama final 1.0 y la inconsistencia 12 del documento de integración: no existía el fin de la partida. 4 pruebas nuevas. |
| PixelAcademyApp | Llama a `juego.iniciarJuego()` al arrancar | Usa el inicio de partida nuevo. El MVP queda igual. |
| docs | `contrato_integracion_v5.md`, `integracion/plan_v5.md` y este historial | Referencia para los PR de los módulos. |

Resultado: 396 pruebas en verde (antes 382) y el MVP sin cambios de comportamiento.

## PR Combate y enemigos (M4)

| Clase | Cambio | Por qué |
|---|---|---|
| Combatiente | `saludActual`/`saludMaxima` → `salud: AtributoVital` | Diagrama final 1.0. La regla "no baja de 0 ni pasa del máximo" ya vive en AtributoVital y no se repite aquí (DRY, SRP). Los getters de pantalla (`getSaludActual`, `getSaludMaxima`) siguen igual y ahora leen del atributo. |
| Combatiente | `estaDerrotado()` → `verificarVida()` (devuelve lo contrario: true si sigue con vida) | Convención `verificar…`. Se actualizaron los usos en Personaje, Nivel, Escenario, PantallaJuego, SistemaCombate, Enemigo, Jefe y los tests (cambio mecánico: `!estaDerrotado()` → `verificarVida()`). |
| Combatiente | `recibirDanio(int): void` → `recibirDanio(int): int`, que devuelve el daño aplicado | Diagrama final 1.0. Sirve para mostrar el número de daño real. Se actualizaron los overrides de Personaje (invulnerabilidad) y Jefe (fases) y los dobles de prueba. |
| Combatiente | `#curar(int): boolean` → `+curar(int): int` (público, devuelve lo recuperado) | Diagrama final 1.0. Personaje.recuperar sigue devolviendo boolean (`curar(...) > 0`), así Inventario no cambia. |
| Combatiente, Personaje, Enemigo, Jefe | `alSerDerrotado()` → `#derrotar()` | Nombre del diagrama final 1.0. Misma plantilla: se llama una sola vez al llegar la salud a 0 (RN-32). |
| Combatiente | `#obtenerSalud(): AtributoVital` (protegido) | Pedido de Personajes, aprobado por integración. Coincide con `#salud` del diagrama sin hacer público el atributo: Personaje se lo pasa a Evolucion para validar el tope y llamar a `aumentarMaximo`. `ampliarSaludMaxima` se mantiene y ahora delega en `salud.aumentarMaximo`. |
| Combatiente | Se borra el constructor sin parámetros `@Deprecated` | Era de transición para el esqueleto de Personaje (v3); ya nadie lo usa. |
| Jefe | `+verificarFaseDos(): boolean` | Diagrama final 1.0. Saca la condición "salud ≤ 50 %" (RN-30) a un método con nombre; `recibirDanio` lo usa para cambiar de fase. |
| HabilidadEnemigo | `estaDisponible()` → `verificarRecarga()` | Convención `verificar…`. Se actualizaron Enemigo y los tests. |
| LEEME.md (combate) | Diagrama del paquete con las firmas v5 | Para que el líder explique el paquete con los nombres nuevos. |

No se crean los controladores, Proyectil, CalculadoraDanio, BotinSuelo, EntradaBotin, InterfazCombateHUD ni las clases Evento* del diagrama: según la sección 6 del plan v5 ya tienen su correspondencia en el código (SistemaCombate, Enemigo/Jefe, BusEventos + EventoJuego) y se mantienen para no romper el MVP.

Pruebas: 2 nuevas (`recibirDanioDevuelveElDanioAplicado_v5`, `lasSubclasesVenLaMismaSaludQueUsaCombatiente_v5`), aserciones nuevas de `verificarFaseDos` en JefeTest y `curar` en CombatienteTest; 398 en verde en total (antes 396). MVP sin cambios de comportamiento.

## PR Inventario y objetos (M3)

| Clase | Cambio | Por qué |
|---|---|---|
| Objeto | `puedeApilarseCon` → `verificarApilamiento`, `puedeDescartarse` → `verificarDescarte` | Convención `verificar…` del diagrama final 1.0 para consultas booleanas. Misma regla: una unidad por espacio y sin descartar esenciales (RN-34, RN-38). |
| Objeto | `id()` (de paquete) → `+obtenerId(): String` (público) | Diagrama final 1.0. Es el id del Anexo C.2 que viaja en OBJETO_OBTENIDO. 1 prueba nueva. |
| Slot | `estaVacio` → `verificarVacio`, `puedeApilar` → `verificarApilamiento` | Convención `verificar…`. Sin cambio de lógica. |
| UtilizableEnEscenario, Herramienta, Llave | `esCompatibleCon` → `verificarCompatibilidad`, `seConsumeAlUsar` → `verificarConsumo` | Convención `verificar…`. Se actualizaron las llamadas en Puerta, Barricada y el doble de pruebas de Mundo (cambio mecánico). |
| Equipable, Arma | `estaEnAlcance` → `verificarAlcance` | Convención `verificar…`. Inventario.estaEnAlcanceConArma la usa por dentro; Personaje y Combate no cambian. |
| CatalogoObjetos | `existe` → `verificarExistencia` | Convención `verificar…`. Solo lo usa Inventario. |
| Inventario | `-hayCapacidad` → `-verificarCapacidad` | Nombre del diagrama final 1.0 (método privado). |
| Consumible, ConsumibleEvolucion, CatalogoObjetos | `AtributoVital` → `TipoAtributo` | Lo hizo el PR del Núcleo; aquí no cambia nada más. |
| docs/modulo3_inventario | Diagrama PlantUML del paquete con las firmas v5 | Para que el líder explique el módulo con los nombres nuevos. |

No se crean ControladorObjetos, HerramientaRuptura ni CapacidadAtaque del diagrama: según la sección 6 del plan v5, los controladores ya tienen su correspondencia en el código (Inventario hace hoy lo que el diagrama reparte entre Inventario y ControladorObjetos), y se mantienen para no romper el MVP. Equipable sigue con su nombre porque el plan v5 no lo renombra.

Pruebas: 1 nueva (`obtenerIdDevuelveElIdentificadorDelCatalogo_v5`); 399 en verde en total (antes 398). MVP sin cambios de comportamiento.

## PR Personajes (M1)

| Clase | Cambio | Por qué |
|---|---|---|
| MovimientoPersonaje (clase nueva) | `velocidadBase`, `velocidadActual`, `fuerzaSalto`, `saltosMaximos = 1`, `saltosRealizados`, `enSuelo`, con `mover`, `saltar(): boolean`, `actualizar` y `modificarVelocidad(factor)` | Diagrama final 1.0. Saca de Personaje la lógica de movimiento y salto (SRP). La posición sigue en Combatiente (privada), así que `mover` **devuelve** el desplazamiento (`Vector2`) y Personaje lo aplica; con eso MovimientoPersonaje no necesita conocer a Personaje, como indica la flecha del diagrama. 7 pruebas nuevas. |
| Personaje | El movimiento delega en MovimientoPersonaje; `mover`, `calcularSiguientePosicion`, `ubicarEn`, `saltar` y `estaEnElAire` se mantienen | Así Juego, Mundo y Combate no cambian (plan v5). |
| DobleSalto | Sube `saltosMaximos` a 2 hasta aterrizar y hace el salto adicional | Plan v5. Mismo efecto del Anexo A.3: un salto adicional en el aire. |
| CarreraVeloz | Usa `modificarVelocidad(1.5)`; al terminar los 3 s, Personaje vuelve a `modificarVelocidad(1)` | Plan v5. Mismo +50 % del Anexo A.3. |
| Personaje | `manaActual`/`manaMaximo` → `mana: AtributoVital` | Diagrama final 1.0. "Nunca negativo ni mayor que el máximo" (rfh15, rfa10) vive en AtributoVital. `getManaActual`/`getManaMaximo` siguen para el HUD. |
| EvolucionPersonaje → Evolucion | Nueva firma `aplicarEvolucion(atributo: AtributoVital, cantidad: int): boolean`; `autorizarMejora` pasa a privado | Diagrama final 1.0 (firma acordada con integración). Evolucion valida el tope (200 / 50) con el máximo del propio atributo y llama a `aumentarMaximo`. Para la salud, Personaje le pasa `obtenerSalud()` de Combatiente; para el maná, su `mana`. Sigue siendo el receptor de EXPERIENCIA. |
| Habilidad | `estaDisponible` → `verificarDisponibilidad` | Convención `verificar…`. Solo lo usaban Habilidad y sus pruebas. |
| GestorHabilidades | `-estaDesbloqueada` → `-verificarDesbloqueo` | Nombre del diagrama final 1.0 (método privado). |
| Apariencia | `+crearApariencia(cabello, ojos, piel, vestimenta)` estático | En Java el constructor se llama como la clase: es un método de fábrica con el nombre del diagrama. El constructor se mantiene. |
| Personaje | `+crearPersonaje(nombre, apariencia, bus, catalogo)` estático | Igual que crearApariencia. Pide además el bus y el catálogo que necesita el constructor (contrato v4). |
| Personaje | `+reaparecer()` sin parámetro, además de `reaparecer(puntoInicio)` | Diagrama final 1.0. Usa el último punto de inicio con el que reapareció; Nivel sigue usando la versión con punto. |
| PersonajeTest | La clase anidada `Evolucion` pasa a `MejorasPermanentes` | Tapaba a la clase `Evolucion` nueva dentro de las pruebas. |
| docs/personajes | Diagrama PlantUML del paquete con las firmas v5 | Para que el líder explique el módulo con los nombres nuevos. |

Comentarios actualizados (sin cambio de código) en Recompensa, ReceptorRecompensa y Combatiente, donde se nombraba a EvolucionPersonaje.

Pruebas: 11 nuevas (MovimientoPersonajeTest, Evolucion con AtributoVital, reaparecer sin parámetro y fábricas); 410 en verde en total (antes 399). MVP sin cambios de comportamiento.

## PR Mundo y escenarios (M2)

| Clase | Cambio | Por qué |
|---|---|---|
| PuntoConexion | `puedeCruzar(personaje)` → `verificarAcceso(personaje)` | Plan v5, sección 4, y nombre del diagrama final 1.0 (`PuntosConexion.verificarAcceso`). Misma regla: destino desbloqueado (rfef15) y condición de acceso cumplida (rfef14). Se actualizaron Juego y los tests. |
| Nivel | `puedeIniciarse()` → `verificarIngreso()` | Plan v5 y nombre del diagrama (`AccesoNivel.verificarIngreso`). Sigue avisando "Nivel bloqueado" (rfmn3). Se actualizaron Juego, Progreso (Misiones), el doble `NivelFalso`, los dobles de Núcleo y los tests. |
| Escenario | `estaDentroDeLimites` → `verificarDentroDeLimites`, `hayObstaculoSolido` → `verificarObstaculoSolido` | Convención `verificar…` para consultas booleanas públicas. Misma lógica (rfmn1, rfmn2). Se actualizaron Juego, SistemaCombate, el doble de Combate y los tests. |
| ElementoEscenario | `estaCercaDe` → `verificarCercania` | Convención `verificar…`. Lo usa Escenario.buscarElementoCercano; sin cambio de lógica. |
| docs/mundo | `diagrama_mundo_v5.puml` / `.png` con las firmas nuevas | Para que el líder explique el paquete con los nombres v5. |

No se crean Mundo, Universidad, Facultad, ControladorEscenarios, ControladorNivel, Registro, AccesoNivel (con NIVELBloqueado y NIVELDesbloqueado), ReinicioNivel, GestorPosicionJugador, Notificador, EstadoElemento, TransicionZona, Permitido, Restringido, las tres abstractas ELEMENTO* ni una clase por obstáculo. Según la sección 6 del plan v5 ya tienen su correspondencia en el código, y se mantienen para no romper el MVP:
- Facultad → `Nivel`
- Escenarios → `Escenario`
- PuntosConexion, Permitido y Restringido → `PuntoConexion` con `condicionAcceso`
- AccesoNivel → `EstadoNivel` + `verificarIngreso`
- Registro → `Nivel.completar`
- ReinicioNivel → `Nivel.reiniciar`
- GestorPosicionJugador → `Nivel.reubicar` + `Personaje.ubicarEn`
- Notificador → `BusEventos`
- EstadoElemento → el estado propio de cada elemento (rfef12)
- ELEMENTO* → `ElementoEscenario` + `Interactuable`/`Colisionable`
- obstáculos → `ObstaculoPeligroso` + `TipoObstaculo`

Los `get…` de pantalla se mantienen, igual que en los PR de Combate y Personajes.

Pruebas: 410 en verde (las mismas que antes de este PR; el cambio es solo de nombres). MVP sin cambios de comportamiento.

## PR Misiones y progreso (M5)

| Clase | Cambio | Por qué |
|---|---|---|
| Mision | `puedeActivarse()` → `verificarActivacion()` | Diagrama final 1.0, convención `verificar…` para consultas booleanas. Misma regla RN-17: se activa si está Disponible o si todos sus prerrequisitos están Completados o Reclamados. |
| Mision | `estaCompleta()` → `verificarCompletitud()` | Diagrama final 1.0. Sigue siendo true en COMPLETADA o RECLAMADA; lo usan GestorMisiones (detectar la misión recién completada) y Progreso (RN-19). |
| Objetivo | `estaCumplido()` → `verificarCumplimiento()` | Diagrama final 1.0. Sigue siendo "actual = meta" (Anexo E.2). |
| GestorMisiones, Progreso | Llamadas actualizadas a los nombres nuevos | Cambio mecánico dentro del paquete; sin cambio de lógica. |
| Pruebas (MisionTest, ObjetivoYLogroTest) | Llamadas actualizadas | Cambio mecánico; las 76 pruebas del módulo siguen iguales. |

Ya venían hechos en PRs anteriores: `alRecibirEvento` → `recibirEvento` y `coincideCon` → `verificarCoincidencia` (PR del Núcleo), y `Nivel.puedeIniciarse` → `verificarIngreso` dentro de Progreso (PR de Mundo).

Sin cambios, y por qué:
- Recompensa mantiene `getId()`, `getTipo()`, `getIdReferencia()` y `getCantidad()`, y Progreso mantiene `getPorcentajeNivel()` y `getPorcentajeGlobal()`. Son lecturas aprobadas en el contrato v4 que no aparecen en el diagrama, y las usan los receptores de otros cuatro módulos y la pantalla. Los demás PR de esta ronda también mantuvieron sus `get…`.
- `MisionPrototipo.estaCompleta()` es del paquete prototipo (M0), no de Misiones; no se toca.
- `ControladorMisiones` («propuesta de M4 (afecta a M5)» en el diagrama) no se crea: según la sección 6 del plan v5, los controladores ya tienen su correspondencia en el código (GestorMisiones recibe los eventos y SistemaCombate habilita al jefe con la recompensa HABILITAR_JEFE).
- `Progreso.calcular(niveles, misiones)`: el diagrama dibuja la dependencia hacia Facultad; en el código Facultad corresponde a Nivel (plan v5, sección 6), así que la firma sigue con `List<Nivel>`.

Resultado: 410 pruebas en verde (las mismas que en el PR de Mundo) y el MVP sin cambios de comportamiento.
