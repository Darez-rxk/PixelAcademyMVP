# Pixel Academy · Contrato de integración (versión 4)

Fuente única de verdad para los 6 chats. Si un chat de módulo y este archivo no coinciden, manda este archivo.
Diagrama: Pixel_Academy_Diagrama_de_Clases_v3 (se actualiza con los cambios de la v4). Java 21 + LibGDX. Paquete raíz: pixelacademy.

## Reglas para todos los módulos

1. Las clases compartidas (lista abajo) están congeladas: sus firmas públicas y protegidas solo cambian si lo aprueba el chat de integración.
2. Cada módulo es dueño de su paquete. Dentro de él puede agregar atributos y métodos privados libremente.
3. Un módulo nunca crea clases ni métodos en el paquete de otro: lo pide en el chat de integración.
4. Los módulos se comunican solo por los 9 puntos de integración de este archivo.
5. Atributos privados siempre. El diagrama no muestra get ni set; se escriben al programar solo donde una pantalla los necesite.
6. Pedir acciones, no datos: si otra clase necesita algo, se le pide que lo haga (ej.: recibirAtaque, esCompatibleCon).
7. No se agregan funcionalidades que no estén en el ERS versión final.
8. Para probar sin los otros módulos, usar dobles (clases falsas) que implementen las interfaces compartidas.

## Clases compartidas congeladas

Combatiente, ObservadorEventos, ReceptorRecompensa, BusEventos, EventoJuego, TipoEvento, AplicableAPersonaje, Equipable, UtilizableEnEscenario, Interactuable, ReceptorDeObjeto, Colisionable


## Cambios de la versión 4 (19/12/2026), aprobados por el chat de integración (M0)

La v4 solo AGREGA firmas; ninguna firma de la v3 se borra. Donde abajo dice "→", reemplaza a la firma de la v3.
Las firmas de la sección "Firmas por módulo" siguen valiendo, más estas.

### Estructura del repositorio (pedido de M1 a M5)

```
build.gradle, settings.gradle, gradlew        Gradle 8.14 · Java 21 · LibGDX 1.14.2 · JUnit 5.14 · Gson 2.10.1
core/src/main/java/pixelacademy/<modulo>/      código de cada módulo (nucleo, personajes, mundo, inventario, combate, misiones)
core/src/test/java/pixelacademy/<modulo>/      pruebas JUnit 5 de cada módulo (mismo paquete que el código)
assets/datos/                                  catálogos: catalogo_objetos.properties, catalogo_misiones.json, enemigos.json
lwjgl3/                                        lanzador de escritorio (M0)
```
Comandos: `gradlew test` (pruebas) y `gradlew lwjgl3:run` (abrir el juego). Las pruebas se ejecutan con el directorio `core/`,
así que leen los catálogos desde `../assets/datos/`.

### M0 · Núcleo

- EventoJuego.coincideCon(tipo, idReferencia): si idReferencia es **null**, coincide con cualquier entidad de ese tipo
  (pedido de M4 y M5: SistemaCombate escucha PERSONAJE_DERROTADO sin conocer el nombre; logros acumulativos, rfmp7).
- EventoJuego valida idReferencia con el Anexo E.1.2 y lanza IllegalArgumentException si no cumple.
  +esIdentificadorValido(id: String): boolean {static} para que los módulos validen sus catálogos con la misma regla.
- EventoJuego **no** lleva cantidad (pedido de M5 rechazado): cada evento cuenta 1, como en las tuplas del ERS
  "(TIPO, id_entidad, 1)". Quien entrega 3 unidades publica 3 eventos.
- +Juego(bus, niveles: List<Nivel>, sistemaCombate, gestorMisiones, progreso, gestorGuardado).
- +Juego.ejecutarAccion(accion: AccionJugador): void, +Juego.consultarMensaje(): String, +Juego.estaEnPausa(): boolean.
- +Jugador(juego: Juego).
- Nuevas en nucleo: «enumeration» AccionJugador (acciones del ERS 3.1.4) y MapaControles (tecla → acción, sin teclas repetidas).

### Tabla de idReferencia por evento (punto 8)

| Evento | idReferencia | Ejemplo |
| --- | --- | --- |
| ENEMIGO_DERROTADO | id_entidad del Anexo D.1 | estudiante_rival |
| JEFE_DERROTADO | id_entidad del jefe (Anexo D.1) | profesor_programacion |
| OBJETO_OBTENIDO | id del objeto (Anexo C.2), un evento por unidad | bebida_energetica |
| ZONA_INGRESADA | id del escenario destino | nivel1_aula |
| DESAFIO_SALA_SUPERADO | id de la barricada, empieza por barricada_ | barricada_laboratorio_n1 |
| PODER_DESBLOQUEADO | id de la habilidad | doble_salto, carrera_veloz, regeneracion_mana |
| PERSONAJE_DERROTADO | nombre del personaje en minúsculas | andres |

### M1 · Personajes

- Personaje(nombre, apariencia) → **+Personaje(nombre: String, apariencia: Apariencia, bus: BusEventos, catalogo: CatalogoObjetos)**.
  Personaje crea su Inventario con new Inventario(catalogo, bus).
- Personaje llama a super(100, 10, 5, puntoInicio, 0.40f) (Anexo A.2, RN-25).
- +equiparHabilidad(idHabilidad: String, ranura: int): boolean (rfh13).
- +registrarReceptores(gestor: GestorMisiones): void. Registra EXPERIENCIA → EvolucionPersonaje, PODER → GestorHabilidades
  y OBJETO → Inventario. Juego lo llama al seleccionar el personaje.
- Personaje redefine +actualizarRecarga(delta) (misma firma).
- Movimiento validado (rfmn1, rfmn2; pedido P5 de M2): +calcularSiguientePosicion(direccion: Direccion, delta: float): Vector2
  y +ubicarEn(posicion: Vector2): void (mueve sin restablecer salud ni maná; también lo usa PuntoConexion.cruzar, pedido P4).
  Juego hace: siguiente = personaje.calcularSiguientePosicion(d, delta); si escenario.estaDentroDeLimites(siguiente) y
  !escenario.hayObstaculoSolido(siguiente) → escenario.aplicarColisiones(personaje, actual, siguiente) y personaje.ubicarEn(siguiente).
  mover(direccion, delta) se conserva para las pruebas de Personaje, pero Juego usa el flujo validado.
- Delegaciones al Inventario (pedir acciones; nadie fuera de Personaje toca su Inventario):
  +recibirEntrega(idEntrega: String, idsObjetos: List<String>): boolean (pedido P1 de M2, Casillero),
  +recogerBotin(enemigo: Enemigo): boolean (pedido de M4; llama a enemigo.entregarBotin(inventario)),
  +seleccionarObjeto(indice: int): void, +usarObjetoSeleccionado(receptor: ReceptorDeObjeto): boolean
  (receptor null → usarSobrePersonaje; si no → usarSobreElemento), +descartarObjetoSeleccionado(): boolean,
  +mostrarInventarioEn(vista: VistaInventario): void,
  +registrarEstadoDeIngreso(): void y +restablecerEstadoDeIngreso(): void (Anexo C.5, RN-40).
- +estaEnAlcanceDeAtaque(distancia: float): boolean, que llama a inventario.estaEnAlcanceConArma(distancia, 48f) (pedido de M4,
  Anexo G.2). La recarga del arma la aplica Personaje en su constructor y al equipar con inventario.calcularRecargaConArma(0.40f).
- Consultas para pantalla (regla 5): getNombre(), getManaActual(), getManaMaximo(), estaEnElAire();
  EvolucionPersonaje.getExperiencia(), getMejorasAplicadas().
- Rechazado: +tieneNombre(nombre). No hace falta: Juego guarda a cada personaje con el nombre con el que lo creó.

### M2 · Mundo y escenarios

- Constructores públicos del reporte de M2 (Escenario, PuntoConexion, Barricada, Nivel, etc.) y clase FabricaNiveles
  +crearNiveles(bus, enemigosPorEscenario: Map<String, List<Enemigo>>, jefesPorNivel: Map<Integer, Jefe>): List<Nivel>.
- +Escenario.aplicarColisiones(personaje, desde: Vector2, hasta: Vector2): void (rfeic19, rfeic20).
- +Escenario.buscarPuntoConexionCercano(posicion: Vector2): PuntoConexion (rfef13).
- Escenario.buscarEnemigosEnRango nunca devuelve null; Escenario.reiniciarEnemigos llama a enemigo.reiniciar().
- Nivel.evaluarVictoria() devuelve jefeFinal.estaDerrotado() (RN-31). Nivel.reiniciar() llama a jefeFinal.reiniciarCompleto().
- Escenario en curso (Juego lo necesita para combate, interacción y movimiento): +Nivel.getEscenarioActual(): Escenario
  y +Nivel.establecerEscenarioActual(idEscenario: String): boolean. Juego llama a establecerEscenarioActual al recibir
  ZONA_INGRESADA. Al iniciar o reiniciar el nivel, el escenario en curso es el inicial.
- Atributos privados -ancho y -alto en ElementoEscenario y -posicionLlegada en PuntoConexion. Gets de pantalla del reporte de M2.
- Rechazado P3 (Recompensa.coincideCon): queda cubierto con Recompensa.getTipo() y getIdReferencia().

### M3 · Inventario y objetos

- +Inventario(catalogo: CatalogoObjetos, bus: BusEventos).
- «interface» VistaInventario (en pixelacademy.inventario) y +Inventario.mostrarEn(vista: VistaInventario): void.
- +Inventario.estaEnAlcanceConArma(distancia: float, alcanceBase: float): boolean y
  +Inventario.calcularRecargaConArma(recargaBase: float): float (Anexo C.3, G.2). Combate los usa a través de Personaje.
- +Inventario.registrarEstadoDeIngreso(): void y +Inventario.restablecerEstadoDeIngreso(): void (Anexo C.5, RN-40).
- idEntrega: "entrega_<idCasillero>" (casilleros), "botin_<id_entidad>_<instancia>_<derrota>" (botín),
  "recompensa_<id de la recompensa>" (misiones).

### M4 · Combate y enemigos

- #Combatiente(saludMaxima: int, ataqueBase: int, defensa: int, posicion: Vector2, recargaAtaque: float).
  El #Combatiente() vacío se borra cuando Personaje llame a super(...).
- Constructores +Enemigo(...), +Jefe(...), +HabilidadEnemigo(...) y +SistemaCombate(jefes: List<Jefe>) del reporte de M4.
- Jefe redefine +usarHabilidadEspecial(objetivo) y agrega +reiniciarCompleto(): void (RN-33, reinicio manual).
- +Combatiente.estaEnRango(posicion: Vector2, alcance: float): boolean (pedido P2 de M2).
- Gets de pantalla: Combatiente getPosicion() (copia), getSaludActual(), getSaludMaxima(); Enemigo getNombre(),
  getEstadoIA(), tieneBotinPendiente(); Jefe estaHabilitado(), getFase().
- Clase CatalogoEnemigos: +crearEnemigo(idEntidad, posicion, bus): Enemigo {static},
  +crearJefe(idEntidad, posicion, requiereHabilitacion, bus): Jefe {static}, +existe(idEntidad): boolean {static}.
- Punto 3: FabricaNiveles (M2) crea los enemigos comunes con CatalogoEnemigos al armar cada Escenario; el ensamblado
  de Juego crea los 3 jefes y se los pasa a FabricaNiveles y a SistemaCombate.

### M5 · Misiones y progreso

- +Recompensa(id: String, tipo: TipoRecompensa, idReferencia: String, cantidad: int).
- +Recompensa.getId(), getTipo(), getIdReferencia(), getCantidad().
- +GestorGuardado(gestorMisiones: GestorMisiones, progreso: Progreso).
- +GestorMisiones.calcularProgreso(progreso: Progreso, niveles: List<Nivel>): void. Juego lo llama tras cada victoria
  y al completar misiones (rfmp10); así no se expone la lista de misiones.
- +GestorMisiones.describirMisionesActivas(): List<String> y +GestorMisiones.tomarNotificaciones(): List<String> (HUD).
- +Progreso.getPorcentajeNivel() y +Progreso.getPorcentajeGlobal() (HUD e historial).
- GestorMisiones.cargarCatalogo lanza IllegalStateException con los mensajes del ERS. Ruta: assets/datos/catalogo_misiones.json.
- Registrar un receptor otra vez para el mismo tipo **reemplaza** al anterior (Juego cambia el Nivel de DESBLOQUEO_ZONA
  al cambiar de nivel, y los receptores del Personaje al seleccionar otro).

### Dudas abiertas para el equipo (no inventar; las decide el equipo)

1. Objetos esenciales que no se descartan: se supone llave_mecanica, llave_administrativa y sello_excelencia_epn.
2. Ids de puertas de nivel (puerta_nivel_2, puerta_nivel_3) y de escenarios (nivel1_patio, nivel1_aula...).
3. Qué lugares empiezan bloqueados (rfef15) y qué es condicionAcceso (rfef14).
4. Guardado (rfmp11 y Anexo F): GestorGuardado hoy guarda misiones, logros y porcentajes; falta acordar cómo se
   guardan el personaje y el inventario. Fuera del MVP del lunes 21.
5. Nombre repetido al crear personaje: se rechaza con "Nombre de personaje no válido" porque el nombre es el alias del
   archivo de progreso (Anexo E.1.3).

## Puntos de integración

| N.º | Punto | Módulos | Qué se acuerda |
| --- | --- | --- | --- |
| 1 | Personaje hereda de Combatiente | Personajes ↔ Combate | Los métodos protegidos de Combatiente (sus atributos son privados). alSerDerrotado lo implementa Personajes (RN-24). |
| 2 | Personaje contiene Inventario | Personajes ↔ Inventario | Personaje.calcularAtaque() llama a inventario.calcularAtaqueConArma(ataqueBase). Consumible.aplicarA(personaje) devuelve true solo si Personaje aceptó el efecto (recuperar o aplicarEvolucion). |
| 3 | Escenario contiene Enemigo; Nivel conoce a su Jefe | Mundo ↔ Combate | Quién crea los enemigos al entrar al lugar y cómo se reinician (RN-33). |
| 4 | SistemaCombate consulta Escenario | Combate ↔ Mundo | buscarEnemigosEnRango(posicion, alcance); cada ataque básico que toca una barricada llama a Barricada.recibirGolpe() (RN-28). |
| 5 | Inventario usa un ReceptorDeObjeto | Inventario ↔ Mundo | recibirObjeto(objeto) devuelve true solo si la puerta se abrió o la barricada se rompió; el elemento pregunta objeto.esCompatibleCon(id). |
| 6 | Casillero y Enemigo entregan objetos | Mundo, Combate → Inventario | inventario.recibirEntrega(idEntrega, idsObjetos) con identificadores del Anexo C.2 y un idEntrega único. |
| 7 | Progreso lee niveles y misiones | Misiones ↔ Mundo | Progreso.calcular(niveles, misiones) (RN-19). |
| 8 | BusEventos | Todos → Juego, Combate, Misiones | Tipos de evento de TipoEvento y formato del idReferencia (tabla de eventos). |
| 9 | ReceptorRecompensa | Misiones → Personajes, Inventario, Mundo, Combate | Un receptor por tipo: EXPERIENCIA → EvolucionPersonaje, PODER → GestorHabilidades, OBJETO → Inventario, DESBLOQUEO_ZONA → Nivel, HABILITAR_JEFE → SistemaCombate. Devuelve false si no pudo recibirla. |

## Eventos del bus

| Evento | Publica | Escuchan |
| --- | --- | --- |
| PERSONAJE_DERROTADO | Personaje | Juego (derrota y reaparición), SistemaCombate (suspende la hostilidad) |
| ENEMIGO_DERROTADO | Enemigo | GestorMisiones |
| JEFE_DERROTADO | Jefe | GestorMisiones, Juego (victoria del nivel) |
| OBJETO_OBTENIDO | Inventario | GestorMisiones |
| ZONA_INGRESADA | PuntoConexion | GestorMisiones |
| DESAFIO_SALA_SUPERADO | Barricada | GestorMisiones |
| PODER_DESBLOQUEADO | Personaje | GestorMisiones |

Las clases que publican reciben el BusEventos por constructor.

## Formato del REPORTE DE INTEGRACIÓN

Cada chat de módulo lo genera al cerrar una sesión de trabajo; el líder lo pega en el chat de integración.

```
REPORTE DE INTEGRACIÓN
Módulo: <número y nombre>
Fecha: <dd/mm/aaaa>
Contrato base: versión <n>
Estado: <clases terminadas / en curso / pendientes>
Cambios en firmas públicas o protegidas: <ninguno | lista con antes → después y motivo>
Cambios que pido a otros módulos: <ninguno | módulo, clase, método y requisito que lo justifica>
Puntos de integración listos para probar: <números>
Supuestos o dudas sobre el ERS: <lista>
```

## Firmas por módulo

Notación UML: + público, - privado, # protegido, {static} constante, {abstract} método abstracto.

### Módulo 0 · Núcleo e integración (Juego) (pixelacademy.nucleo)

```
Jugador
  +solicitarCrearPersonaje(nombre: String, apariencia: Apariencia): void
  +solicitarSeleccionarPersonaje(nombre: String): void
  +solicitarIniciarNivel(numero: int): void
  +procesarEntrada(tecla: int): void
  → conoce Juego [1] (usa)

Juego implements ObservadorEventos
  -enPausa: boolean
  +crearPersonaje(nombre: String, apariencia: Apariencia): Personaje
  -validarNombre(nombre: String): boolean
  +seleccionarPersonaje(nombre: String): Personaje
  +iniciarNivel(numero: int): boolean
  +reiniciarNivel(): void
  +pausar(): void
  +reanudar(): void
  +actualizar(delta: float): void
  +alRecibirEvento(evento: EventoJuego): void
  ◆ compone Personaje [0..*] (personajes)
  ◆ compone Nivel [3]
  ◆ compone BusEventos [1]
  ◆ compone SistemaCombate [1]
  ◆ compone GestorMisiones [1]
  ◆ compone Progreso [1]
  ◆ compone GestorGuardado [1]

BusEventos
  +suscribir(observador: ObservadorEventos): void
  +publicar(evento: EventoJuego): void
  → conoce ObservadorEventos [0..*] (suscriptores)
  ⇢ usa EventoJuego

«interface» ObservadorEventos
  +alRecibirEvento(evento: EventoJuego): void

EventoJuego
  -tipo: TipoEvento
  -idReferencia: String
  +EventoJuego(tipo: TipoEvento, idReferencia: String)
  +coincideCon(tipo: TipoEvento, idReferencia: String): boolean

«enumeration» TipoEvento
  ENEMIGO_DERROTADO, JEFE_DERROTADO, OBJETO_OBTENIDO, ZONA_INGRESADA, DESAFIO_SALA_SUPERADO, PODER_DESBLOQUEADO, PERSONAJE_DERROTADO

«interface» ReceptorRecompensa
  +recibirRecompensa(recompensa: Recompensa): boolean
```

### Módulo 1 · Personajes (pixelacademy.personajes)

```
Personaje extends Combatiente
  -nombre: String
  -manaActual: int
  -manaMaximo: int
  -tiempoInvulnerable: float
  +Personaje(nombre: String, apariencia: Apariencia)
  -inicializarAtributosBase(): void
  +personalizarApariencia(apariencia: Apariencia): void
  +recibirDanio(danio: int): void
  #alSerDerrotado(): void
  #calcularAtaque(): int
  +recuperar(atributo: AtributoVital, cantidad: int): boolean
  +aplicarEvolucion(atributo: AtributoVital, cantidad: int): boolean
  +consumirMana(costo: int): boolean
  +puedeActuar(): boolean
  +reaparecer(puntoInicio: Vector2): void
  +usarHabilidad(ranura: int): boolean
  +mover(direccion: Direccion, delta: float): void
  +saltar(): void
  +interactuar(elemento: Interactuable): void
  ◆ compone Apariencia [1]
  ◆ compone GestorHabilidades [1]
  ◆ compone Inventario [1]
  ◆ compone EvolucionPersonaje [1]

EvolucionPersonaje implements ReceptorRecompensa
  -TOPE_SALUD: int = 200 {static}
  -TOPE_MANA: int = 50 {static}
  -experiencia: int
  +autorizarMejora(atributo: AtributoVital, nuevoMaximo: int): boolean
  +ganarExperiencia(puntos: int): void
  +recibirRecompensa(recompensa: Recompensa): boolean

Apariencia
  -colorCabello: String
  -colorOjos: String
  -colorPiel: String
  -estiloVestimenta: String
  +Apariencia(cabello: String, ojos: String, piel: String, vestimenta: String)

GestorHabilidades implements ReceptorRecompensa
  -MAX_EQUIPADAS: int = 3 {static}
  +desbloquear(habilidad: Habilidad): void
  +equipar(habilidad: Habilidad, ranura: int): boolean
  +activar(ranura: int, personaje: Personaje): boolean
  +actualizarRecargas(delta: float): void
  +recibirRecompensa(recompensa: Recompensa): boolean
  -estaDesbloqueada(nombre: String): boolean
  → conoce Habilidad [0..*] (desbloqueadas)
  → conoce Habilidad [0..3] (equipadas)

{abstracta} Habilidad
  -nombre: String
  -costoMana: int
  -duracion: float
  -tiempoRecarga: float
  -tiempoRestante: float
  +ejecutar(personaje: Personaje): boolean
  #aplicarEfecto(personaje: Personaje): void {abstract}
  +estaDisponible(): boolean
  +actualizarRecarga(delta: float): void

DobleSalto extends Habilidad
  #aplicarEfecto(personaje: Personaje): void

CarreraVeloz extends Habilidad
  #aplicarEfecto(personaje: Personaje): void

RegeneracionMana extends Habilidad
  #aplicarEfecto(personaje: Personaje): void

«enumeration» Direccion
  ARRIBA, ABAJO, IZQUIERDA, DERECHA

«enumeration» AtributoVital
  SALUD, MANA
```

### Módulo 2 · Mundo y escenarios (pixelacademy.mundo)

```
Nivel implements ReceptorRecompensa
  -numero: int
  -nombre: String
  -estado: EstadoNivel
  -puntoInicio: Vector2
  +desbloquear(): void
  +puedeIniciarse(): boolean
  +evaluarVictoria(): boolean
  +completar(): void
  +reiniciar(): void
  +reubicar(personaje: Personaje): void
  +recibirRecompensa(recompensa: Recompensa): boolean
  ◆ compone Escenario [1..*]
  → conoce Jefe [1] (jefeFinal)

«enumeration» EstadoNivel
  BLOQUEADO, DESBLOQUEADO, COMPLETADO

Escenario
  -id: String
  -nombre: String
  -ancho: float
  -alto: float
  -desbloqueado: boolean
  +estaDentroDeLimites(posicion: Vector2): boolean
  +hayObstaculoSolido(posicion: Vector2): boolean
  +buscarElementoCercano(posicion: Vector2): ElementoEscenario
  +buscarEnemigosEnRango(posicion: Vector2, alcance: float): List<Enemigo>
  +reiniciarEnemigos(): void
  +desbloquear(): void
  ◆ compone ElementoEscenario [0..*]
  ◆ compone PuntoConexion [0..*]
  ◆ compone Enemigo [0..9]

PuntoConexion
  -posicion: Vector2
  -condicionAcceso: String
  +puedeCruzar(personaje: Personaje): boolean
  +cruzar(personaje: Personaje): void
  → conoce Escenario [1] (destino)

{abstracta} ElementoEscenario
  -id: String
  -posicion: Vector2
  -solido: boolean
  +bloqueaPaso(posicion: Vector2): boolean
  +estaCercaDe(posicion: Vector2): boolean

«interface» Interactuable
  +interactuar(personaje: Personaje): void

«interface» ReceptorDeObjeto
  +recibirObjeto(objeto: UtilizableEnEscenario): boolean

«interface» Colisionable
  +alColisionar(personaje: Personaje): void

Puerta extends ElementoEscenario implements Interactuable, ReceptorDeObjeto
  -conCerradura: boolean
  -abierta: boolean
  +interactuar(personaje: Personaje): void
  +recibirObjeto(objeto: UtilizableEnEscenario): boolean
  +bloqueaPaso(posicion: Vector2): boolean

Casillero extends ElementoEscenario implements Interactuable
  -abierto: boolean
  -contenido: List<String>
  +interactuar(personaje: Personaje): void

NPC extends ElementoEscenario implements Interactuable
  -nombre: String
  -dialogo: List<String>
  +interactuar(personaje: Personaje): void

Barricada extends ElementoEscenario implements ReceptorDeObjeto
  -golpesRestantes: int
  +recibirGolpe(): void
  +recibirObjeto(objeto: UtilizableEnEscenario): boolean
  +bloqueaPaso(posicion: Vector2): boolean

ObjetoDesplazable extends ElementoEscenario implements Colisionable
  +alColisionar(personaje: Personaje): void

ObstaculoPeligroso extends ElementoEscenario implements Colisionable
  -porcentajeDanio: float
  +alColisionar(personaje: Personaje): void

Muro extends ElementoEscenario
```

### Módulo 3 · Inventario y objetos (pixelacademy.inventario)

```
Inventario implements ReceptorRecompensa
  -CAPACIDAD: int = 8 {static}
  -indiceSeleccionado: int
  -entregasRegistradas: Set<String>
  +seleccionarSlot(indice: int): void
  +recibirEntrega(idEntrega: String, idsObjetos: List<String>): boolean
  -hayCapacidad(objetos: List<Objeto>): boolean
  +usarSobrePersonaje(personaje: Personaje): boolean
  +usarSobreElemento(personaje: Personaje, receptor: ReceptorDeObjeto): boolean
  +equiparArma(indice: int): boolean
  +calcularAtaqueConArma(ataqueBase: int): int
  +descartarSeleccionado(): boolean
  +recibirRecompensa(recompensa: Recompensa): boolean
  ◆ compone Slot [8]
  → conoce Equipable [0..1] (armaEquipada)
  → conoce CatalogoObjetos [1]
  ⇢ usa AplicableAPersonaje
  ⇢ usa UtilizableEnEscenario
  ⇢ usa ReceptorDeObjeto

Slot
  -cantidad: int
  +estaVacio(): boolean
  +puedeApilar(objeto: Objeto): boolean
  +agregar(objeto: Objeto): boolean
  +quitarUnidad(): void
  +vaciar(): void
  → conoce Objeto [0..1]

CatalogoObjetos
  -definiciones: Map<String, String>
  +cargar(ruta: String): void
  +crearObjeto(id: String): Objeto
  +existe(id: String): boolean

{abstracta} Objeto
  -id: String
  -nombre: String
  -descripcion: String
  -esencial: boolean
  +puedeApilarseCon(otro: Objeto, cantidadActual: int): boolean
  +puedeDescartarse(): boolean

«interface» AplicableAPersonaje
  +aplicarA(personaje: Personaje): boolean

«interface» Equipable
  +calcularAtaque(ataqueBase: int): int
  +estaEnAlcance(distancia: float): boolean
  +calcularRecarga(recargaBase: float): float

«interface» UtilizableEnEscenario
  +esCompatibleCon(idElemento: String): boolean
  +seConsumeAlUsar(): boolean

Consumible extends Objeto implements AplicableAPersonaje
  -atributo: AtributoVital
  -cantidad: int
  +aplicarA(personaje: Personaje): boolean
  +puedeApilarseCon(otro: Objeto, cantidadActual: int): boolean

ConsumibleEvolucion extends Consumible
  +aplicarA(personaje: Personaje): boolean

Arma extends Objeto implements Equipable
  -bonoAtaque: int
  -alcance: float
  -tiempoRecarga: float
  +calcularAtaque(ataqueBase: int): int
  +estaEnAlcance(distancia: float): boolean
  +calcularRecarga(recargaBase: float): float

Herramienta extends Objeto implements UtilizableEnEscenario
  -tipoCompatible: String
  +esCompatibleCon(idElemento: String): boolean
  +seConsumeAlUsar(): boolean

Llave extends Objeto implements UtilizableEnEscenario
  -idPuerta: String
  -seConsume: boolean
  +esCompatibleCon(idElemento: String): boolean
  +seConsumeAlUsar(): boolean

ObjetoEspecial extends Objeto
```

### Módulo 4 · Combate y enemigos (pixelacademy.combate)

```
{abstracta} Combatiente
  -saludActual: int
  -saludMaxima: int
  -ataqueBase: int
  -defensa: int
  -posicion: Vector2
  -estado: EstadoVital
  -recargaAtaque: float
  -tiempoRestanteAtaque: float
  +atacar(objetivo: Combatiente): void
  +recibirAtaque(ataque: int): void
  +recibirDanio(danio: int): void
  +recibirDanioPorcentual(porcentaje: float): void
  +estaDerrotado(): boolean
  +puedeAtacar(): boolean
  +distanciaA(otro: Combatiente): float
  +actualizarRecarga(delta: float): void
  #alSerDerrotado(): void {abstract}
  #calcularAtaque(): int
  #curar(cantidad: int): boolean
  #ampliarSaludMaxima(cantidad: int): void
  #restablecer(posicion: Vector2): void
  #desplazar(direccion: Vector2, distancia: float): void
  #porcentajeSalud(): float

«enumeration» EstadoVital
  ACTIVO, DERROTADO

SistemaCombate implements ObservadorEventos, ReceptorRecompensa
  -hostilidadSuspendida: boolean
  +actualizar(delta: float, personaje: Personaje, escenario: Escenario): void
  +procesarAtaquePersonaje(personaje: Personaje, escenario: Escenario): void
  +suspenderHostilidad(): void
  +alRecibirEvento(evento: EventoJuego): void
  +recibirRecompensa(recompensa: Recompensa): boolean
  → conoce Jefe [0..3] (jefes)
  ⇢ usa Escenario

Enemigo extends Combatiente
  -id: String
  -nombre: String
  -velocidad: float
  -rangoDeteccion: float
  -rangoRetorno: float
  -posicionInicial: Vector2
  -estadoIA: EstadoEnemigo
  -botin: List<String>
  +actualizarComportamiento(delta: float, objetivo: Combatiente): void
  +estaEnRangoDeAtaque(objetivo: Combatiente): boolean
  +usarHabilidadEspecial(objetivo: Combatiente): boolean
  +entregarBotin(inventario: Inventario): boolean
  #alSerDerrotado(): void
  +reiniciar(): void
  ◆ compone HabilidadEnemigo [1] (especial)

Jefe extends Enemigo
  -fase: int
  -habilitado: boolean
  -UMBRAL_FASE_2: float = 0.5 {static}
  +habilitar(): void
  +recibirDanio(danio: int): void
  -cambiarFase(): void
  #alSerDerrotado(): void
  +reiniciar(): void
  ◆ compone HabilidadEnemigo [0..1] (definitiva)

HabilidadEnemigo
  -nombre: String
  -multiplicador: float
  -alcance: float
  -tiempoRecarga: float
  -tiempoRestante: float
  +estaDisponible(): boolean
  +activar(): void
  +actualizarRecarga(delta: float): void
  +reducirRecarga(porcentaje: float): void
  +calcularAtaque(ataqueBase: int): int

«enumeration» EstadoEnemigo
  PATRULLANDO, PERSIGUIENDO, RETORNANDO
```

### Módulo 5 · Misiones y progreso (pixelacademy.misiones)

```
GestorMisiones implements ObservadorEventos
  +cargarCatalogo(ruta: String): void
  +registrarReceptor(tipo: TipoRecompensa, receptor: ReceptorRecompensa): void
  +activarMision(idMision: String): boolean
  +alRecibirEvento(evento: EventoJuego): void
  +reclamarRecompensas(mision: Mision): boolean
  ◆ compone Mision [1..*]
  ◆ compone Logro [0..*]
  → conoce ReceptorRecompensa [1..*] (receptores)

Mision
  -id: String
  -titulo: String
  -descripcion: String
  -obligatoria: boolean
  -estado: EstadoMision
  +puedeActivarse(): boolean
  +activar(): boolean
  +registrarEvento(evento: EventoJuego): void
  +estaCompleta(): boolean
  +marcarReclamada(): void
  ◆ compone Objetivo [1..*]
  → conoce Mision [0..*] (prerrequisitos)
  → conoce Recompensa [0..*]

Objetivo
  -descripcion: String
  -tipoEvento: TipoEvento
  -idReferencia: String
  -meta: int
  -progreso: int
  +registrarAvance(evento: EventoJuego): void
  +estaCumplido(): boolean

Logro
  -id: String
  -nombre: String
  -tipoEvento: TipoEvento
  -meta: int
  -progreso: int
  -desbloqueado: boolean
  +evaluar(evento: EventoJuego): boolean
  → conoce Recompensa [0..1]

Recompensa
  -id: String
  -tipo: TipoRecompensa
  -idReferencia: String
  -cantidad: int
  -entregada: boolean
  +entregarA(receptor: ReceptorRecompensa): boolean

Progreso
  -porcentajeNivel: float
  -porcentajeGlobal: float
  +calcular(niveles: List<Nivel>, misiones: List<Mision>): void

GestorGuardado
  +guardar(ruta: String): boolean
  +cargar(ruta: String): boolean
  -generarCodigoIntegridad(json: String): String
  → conoce GestorMisiones [1]
  → conoce Progreso [1]

«enumeration» EstadoMision
  BLOQUEADA, DISPONIBLE, ACTIVA, COMPLETADA, RECLAMADA

«enumeration» TipoRecompensa
  OBJETO, PODER, EXPERIENCIA, DESBLOQUEO_ZONA, HABILITAR_JEFE
```
