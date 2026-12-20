# Módulo 3 · Inventario y objetos

## Cómo está organizado

| Ruta | Contenido |
| --- | --- |
| `core/src/main/java/pixelacademy/inventario/` | Clases del contrato v4 y `VistaInventario`. |
| `assets/datos/catalogo_objetos.properties` | Catálogo del Anexo C.2 y C.3 (14 objetos). |
| `core/src/test/java/pixelacademy/inventario/` | 56 pruebas JUnit 5 y dobles de Personaje, BusEventos, ReceptorDeObjeto y la vista. |
| `docs/modulo3_inventario/` | Diagrama de clases del módulo (PlantUML, SVG y PNG) y este reporte. |

Las pruebas se ejecutaron con Java 21, gdx 1.14.2 y JUnit 5.14 desde `core/` (56 de 56 en verde). El build Gradle es de M0.

## Decisiones de diseño (para exponer)

- **Responsabilidad única.** `Inventario` coordina las reglas de la barra; `Slot` guarda objeto y cantidad; `CatalogoObjetos` es la única fábrica de objetos; cada `Objeto` conoce sus propias reglas.
- **Abierto/cerrado.** Agregar un objeto nuevo es una línea del catálogo. La regla de apilamiento está en `Objeto.puedeApilarseCon` (una unidad por espacio) y solo `Consumible` la sobrescribe (hasta 10).
- **Sustitución de Liskov.** `ConsumibleEvolucion` es un `Consumible`: se apila igual y solo cambia el efecto (`aplicarEvolucion` en vez de `recuperar`).
- **Segregación de interfaces.** Tres interfaces pequeñas (`AplicableAPersonaje`, `Equipable`, `UtilizableEnEscenario`): Mundo solo ve `UtilizableEnEscenario` y Personajes solo `AplicableAPersonaje`.
- **Inversión de dependencias.** Inventario habla con otros módulos solo mediante interfaces compartidas (`ReceptorDeObjeto`, `ReceptorRecompensa`) y con la pantalla mediante `VistaInventario`, sin conocer LibGDX.
- **Pedir acciones, no datos.** Combate no lee el bono del arma: pide `calcularAtaqueConArma`. La puerta no lee la llave: pregunta `esCompatibleCon`. La pantalla no lee los slots: el inventario se dibuja con `mostrarEn(vista)`.
- **Capacidad sin efectos secundarios (rfao6).** `hayCapacidad` simula la entrega sobre copias de los slots. Si no cabe, el inventario real no se toca.
- Los constructores de los objetos son de paquete: solo el catálogo crea objetos, y eso no agrega firmas públicas.

## Supuestos usados

M0 aceptó para el MVP los supuestos 1 a 3 y 7 a 9. Los 4 y 5 los confirma M2, y el 6 queda como duda para el equipo.

1. Una entrega es una lista de ids; un id repetido equivale a una unidad más (`["bebida_energetica","bebida_energetica"]` = 2 unidades).
2. `OBJETO_OBTENIDO` se publica una vez por unidad con `idReferencia` = id del objeto. `EventoJuego` no tiene campo cantidad, y la tupla del ERS es (tipo, id, cantidad).
3. Una entrega rechazada por falta de espacio no queda registrada y se puede reintentar con el mismo `idEntrega`. Una entrega ya registrada devuelve `false`, sin cambios y sin evento.
4. Los ids de las puertas de nivel son `puerta_nivel_2` y `puerta_nivel_3`; el ERS no los fija.
5. `herramienta_laboratorio` es compatible con un elemento cuyo id es `barricada` o empieza por `barricada_`.
6. Esenciales (no se descartan): `llave_mecanica`, `llave_administrativa` y `sello_excelencia_epn`. El ERS no los enumera.
7. El arma usa su propio tiempo de recarga (0,5 s o 0,8 s), que reemplaza al base de 0,40 s. El ataque es base + bono.
8. Seleccionar una posición vacía deja el inventario sin selección.
9. Textos de mensajes que el ERS no fija: «Este objeto no se puede descartar» y «No se puede usar aquí». «Inventario lleno» sí es literal del ERS.
10. Al reiniciar el nivel también se restablecen las entregas registradas, para que el botín y los casilleros reiniciados puedan volver a entregarse.

---

```
REPORTE DE INTEGRACIÓN
Módulo: 3 · Inventario y objetos
Fecha: 19/12/2026
Contrato base: versión 4
Estado:
  Terminadas: todas las clases del módulo, incluidas VistaInventario y la conservación por reinicio (RN-40).
  Inventario.recibirRecompensa usa getId, getTipo, getIdReferencia y getCantidad (v4); compila contra M5.
  Pendientes: exportar y restaurar para GestorGuardado (fuera del MVP según M0).
Cambios en firmas públicas o protegidas: ninguno nuevo. Se implementaron las firmas aprobadas en v4:
  +Inventario(catalogo, bus), «interface» VistaInventario, +mostrarEn(vista), +estaEnAlcanceConArma(distancia, alcanceBase),
  +calcularRecargaConArma(recargaBase), +registrarEstadoDeIngreso(), +restablecerEstadoDeIngreso().
Cambios que pido a otros módulos:
  - M5 Misiones, Recompensa: además de getTipo, getIdReferencia y getCantidad, hace falta algo que identifique a la
    recompensa (p. ej. +getId()) para armar un idEntrega único (rfao7, RN-14). Sin él, una misma recompensa
    reclamada dos veces no se puede distinguir en Inventario.
  - M1 Personajes: llamar a inventario.registrarEstadoDeIngreso() al iniciar el nivel y a
    inventario.restablecerEstadoDeIngreso() en el reinicio manual, según lo pida Juego (ya avisado por M0).
  - M0 Juego/Jugador: comprobar personaje.puedeActuar() antes de equiparArma(indice) (rfuo13) y mapear las teclas
    Q, X y la rueda o el clic como en el reporte anterior.
  - M0: incluir assets/datos/ en el classpath o usar "../assets/datos/catalogo_objetos.properties" al cargar el
    catálogo desde core/ (las pruebas usan esa ruta).
Puntos de integración listos para probar: 2, 5, 6 y 8. El 9 está listo en cuanto existan los getters de Recompensa.
Supuestos o dudas sobre el ERS: 4 y 5 (ids de puerta y barricada) a confirmar por M2; 6 (objetos esenciales)
  pendiente del equipo; 10 (las entregas registradas también se restablecen al reiniciar el nivel).
```
