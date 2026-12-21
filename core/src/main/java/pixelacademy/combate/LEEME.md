# Módulo 4 · Combate y enemigos (`pixelacademy.combate`)

Requisitos: rfen1–rfen4, rfsc5–rfsc9, rfhc10–rfhc12, rfjf13–rfjf15, Anexo D, RN-22 a RN-33.
Contrato base: `contrato_integracion_v4.md` (todas las propuestas de M4 aprobadas).

## Diagrama de clases del módulo (contrato v4)

Lo marcado con «v4» se agregó en el contrato v4.
`~` = visible solo dentro del paquete `pixelacademy.combate` (no es firma pública ni protegida).

```mermaid
classDiagram
    direction TB

    class Combatiente {
        <<abstract>>
        -salud: AtributoVital «v5»
        -ataqueBase: int
        -defensa: int
        -posicion: Vector2
        -estado: EstadoVital
        -recargaAtaque: float
        -tiempoRestanteAtaque: float
        #Combatiente(saludMaxima, ataqueBase, defensa, posicion, recargaAtaque) «v4»
        +atacar(objetivo: Combatiente) void
        +recibirAtaque(ataque: int) void
        +recibirDanio(danio: int) int «v5»
        +recibirDanioPorcentual(porcentaje: float) void
        +verificarVida() boolean «v5»
        +puedeAtacar() boolean
        +distanciaA(otro: Combatiente) float
        +estaEnRango(posicion: Vector2, alcance: float) boolean «v4»
        +actualizarRecarga(delta: float) void
        #derrotar()* void «v5»
        #calcularAtaque() int
        +curar(cantidad: int) int «v5»
        #ampliarSaludMaxima(cantidad: int) void
        #restablecer(posicion: Vector2) void
        #desplazar(direccion: Vector2, distancia: float) void
        #obtenerSalud() AtributoVital «v5»
        #porcentajeSalud() float
        +getPosicion() Vector2 «pantalla»
        +getSaludActual() int «pantalla»
        +getSaludMaxima() int «pantalla»
    }

    class EstadoVital {
        <<enumeration>>
        ACTIVO
        DERROTADO
    }

    class Enemigo {
        -id: String
        -nombre: String
        -velocidad: float
        -rangoDeteccion: float
        -rangoRetorno: float
        -posicionInicial: Vector2
        -estadoIA: EstadoEnemigo
        -botin: List~String~
        +Enemigo(id, nombre, salud, ataque, defensa, velocidad, posicionInicial, botin, probabilidadBotin, especial, bus) «v4»
        +actualizarComportamiento(delta: float, objetivo: Combatiente) void
        +estaEnRangoDeAtaque(objetivo: Combatiente) boolean
        +usarHabilidadEspecial(objetivo: Combatiente) boolean
        +entregarBotin(inventario: Inventario) boolean
        #derrotar() void
        +reiniciar() void
        +getNombre() String «pantalla»
        +getEstadoIA() EstadoEnemigo «pantalla»
        +tieneBotinPendiente() boolean «pantalla»
    }

    class Jefe {
        -fase: int
        -habilitado: boolean
        -UMBRAL_FASE_2: float = 0.5$
        +Jefe(..., especial, definitiva, requiereHabilitacion, bus) «v4»
        +habilitar() void
        +recibirDanio(danio: int) int
        +verificarFaseDos() boolean «v5»
        -cambiarFase() void
        +usarHabilidadEspecial(objetivo: Combatiente) boolean «redefinido»
        #derrotar() void
        +reiniciar() void
        +reiniciarCompleto() void «v4»
        +estaHabilitado() boolean «pantalla»
        +getFase() int «pantalla»
    }

    class HabilidadEnemigo {
        -nombre: String
        -multiplicador: float
        -alcance: float
        -tiempoRecarga: float
        -tiempoRestante: float
        +HabilidadEnemigo(nombre, multiplicador, alcance, tiempoRecarga) «v4»
        +verificarRecarga() boolean «v5»
        +activar() void
        +actualizarRecarga(delta: float) void
        +reducirRecarga(porcentaje: float) void
        +calcularAtaque(ataqueBase: int) int
    }

    class EstadoEnemigo {
        <<enumeration>>
        PATRULLANDO
        PERSIGUIENDO
        RETORNANDO
    }

    class SistemaCombate {
        -hostilidadSuspendida: boolean
        +SistemaCombate(jefes: List~Jefe~) «v4»
        +actualizar(delta: float, personaje: Personaje, escenario: Escenario) void
        +procesarAtaquePersonaje(personaje: Personaje, escenario: Escenario) void
        +suspenderHostilidad() void
        +recibirEvento(evento: EventoJuego) void
        +recibirRecompensa(recompensa: Recompensa) boolean
    }

    class CatalogoEnemigos {
        <<v4 punto 3>>
        +crearEnemigo(idEntidad: String, posicion: Vector2, bus: BusEventos)$ Enemigo
        +crearJefe(idEntidad: String, posicion: Vector2, requiereHabilitacion: boolean, bus: BusEventos)$ Jefe
        +existe(idEntidad: String)$ boolean
    }

    class Personaje
    class Escenario
    class Barricada
    class Inventario
    class BusEventos
    class ObservadorEventos
    <<interface>> ObservadorEventos
    class ReceptorRecompensa
    <<interface>> ReceptorRecompensa

    Combatiente <|-- Enemigo
    Combatiente <|-- Personaje
    Enemigo <|-- Jefe
    Combatiente --> EstadoVital
    Enemigo --> EstadoEnemigo
    Enemigo *-- "1" HabilidadEnemigo : especial
    Jefe *-- "0..1" HabilidadEnemigo : definitiva
    Enemigo --> "1" BusEventos : publica
    Enemigo ..> Inventario : entregarBotin
    SistemaCombate ..|> ObservadorEventos
    SistemaCombate ..|> ReceptorRecompensa
    SistemaCombate --> "0..3" Jefe : jefes
    SistemaCombate ..> Escenario : buscarEnemigosEnRango
    SistemaCombate ..> Barricada : recibirGolpe
    SistemaCombate ..> Personaje
    CatalogoEnemigos ..> Enemigo : crea
    CatalogoEnemigos ..> Jefe : crea
```

## Decisiones de diseño (para exponer)

- **Template Method en `Combatiente`.** `recibirAtaque` resta la defensa (RN-22, RN-23) y llama a
  `recibirDanio`; al llegar a 0 llama **una sola vez** a `derrotar`, que implementa cada
  subclase. Así Combate nunca declara la derrota del personaje (RN-24) y los eventos no se
  duplican (RN-32).
- **Abierto/cerrado y Liskov.** `Personaje` cambia `calcularAtaque` (arma), `Jefe` cambia
  `recibirDanio` (fases) y `derrotar` (JEFE_DERROTADO), sin tocar la clase base. Un `Jefe`
  se puede usar donde se espera un `Enemigo` (el Escenario no los distingue).
- **Responsabilidad única.** `HabilidadEnemigo` solo sabe multiplicador, alcance y recarga;
  `Enemigo` decide cuándo atacar; `SistemaCombate` solo coordina el fotograma.
- **Pedir acciones, no datos.** `SistemaCombate` pide `personaje.puedeActuar()`,
  `escenario.buscarEnemigosEnRango(...)`, `barricada.recibirGolpe()`; nunca lee la salud de otros.
- **Inversión de dependencias.** El `BusEventos` llega por constructor y el `Inventario` como
  parámetro de `entregarBotin`; por eso las pruebas usan dobles.
- **Segregación de interfaces.** `SistemaCombate` implementa dos interfaces pequeñas
  (`ObservadorEventos` y `ReceptorRecompensa`).
- **Máquina de estados de la IA.** PATRULLANDO → PERSIGUIENDO a 220 px; PERSIGUIENDO → RETORNANDO
  a más de 380 px o sin objetivo; RETORNANDO → PATRULLANDO al llegar, con salud máxima (RN-26).
- **Fábrica `CatalogoEnemigos` (punto 3).** FabricaNiveles (M2) solo pasa el id y el punto de aparición.
  Los datos están en el código para el MVP; después se leerán de `enemigos.json` (rfen1).

## Cómo correr las pruebas

Con el proyecto Gradle del contrato v4: `gradlew test`. Las pruebas están en
`core/src/test/java/pixelacademy/combate/` (mismo paquete, para usar los métodos internos) y los
dobles de los otros módulos, con los constructores del contrato v4, en `Dobles.java`.
