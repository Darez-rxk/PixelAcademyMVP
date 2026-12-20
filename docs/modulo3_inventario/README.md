# Pixel Academy · Inventario (M3)

Código de **Inventario (M3)** tomado de `main` del repositorio Darez-rxk/PixelAcademy (commit `23b600a`, 19 dic 2026), según la guía de estudio "Pixel Academy: código dividido en 6 partes".

Las carpetas conservan las rutas originales del proyecto (`core/src/main/java/pixelacademy/...`), así que al juntar las 6 partes en un mismo repositorio el proyecto vuelve a quedar completo.

## Reparto

| Integrante | Archivos | Responsabilidad |
|---|---|---|
| 1. Jorge | Inventario (barra), VistaInventario | Seleccionar, recibir, descartar y mostrar |
| 2. Cristian | Inventario (uso y armas) | Usar objetos y equipar armas |
| 3. Jeysson | CatalogoObjetos, Objeto, ObjetoEspecial, catalogo_objetos.properties | Catálogo y clase base de los objetos |
| 4. Cristofer | Consumible, ConsumibleEvolucion, AplicableAPersonaje, Arma, Equipable | Consumibles y armas |
| 5. Kevin | Herramienta, Llave, UtilizableEnEscenario, Slot | Herramientas, llaves y espacios |

## Coordinación de la primera subida

Repositorio de trabajo: https://github.com/Darez-rxk/PixelAcademyMVP
Rama del grupo: `grupo-inventario-objetos`.

- **Jorge:** realiza la primera carga de `Inventario.java` y `VistaInventario.java` desde el ZIP recibido.
- **Jorge y Cristian comparten `Inventario.java`.** Se carga el archivo completo como base común; contiene tanto la barra como los métodos de uso y armas. El reparto indica responsabilidades de trabajo, no autoría exclusiva de todo el archivo.
- **Cristian:** descarga esa base actualizada antes de trabajar en uso y armas. Si su archivo sigue idéntico, no necesita volver a subirlo ni crear cambios artificiales. Sus cambios posteriores deben conservar los de Jorge.
- **Jeysson, Cristofer y Kevin:** suben los archivos que figuran en su fila, manteniendo la ruta `core/src/main/java/pixelacademy/inventario/`.
- El catálogo, las nueve clases de pruebas y los cuatro documentos/diagramas ya coincidían con el ZIP en la revisión de `main` (`61b9f8a`). Solo se actualizan si hay cambios reales.
- Este README se guarda en `docs/modulo3_inventario/README.md` dentro del repositorio. No reemplaza el README principal del juego.

## Pasos para los siguientes integrantes

1. Abrir el repositorio de trabajo y seleccionar la rama `grupo-inventario-objetos`.
2. Obtener la versión actual de esa rama antes de editar.
3. Incorporar únicamente los archivos propios en sus rutas originales. Las clases del juego van en `src/main/java`; las pruebas, en `src/test/java`.
4. Revisar la lista de cambios y comprobar que no se están sustituyendo archivos de otros módulos.
5. Crear un commit que describa el cambio y subirlo a la rama del grupo.
6. Cuando estén los módulos necesarios, ejecutar las pruebas y revisar la integración antes de incorporar la rama a `main`.

No se debe subir el ZIP como sustituto del código: GitHub debe mostrar los archivos Java en sus carpetas.

## Archivos

### Código (14)

- `core/src/main/java/pixelacademy/inventario/AplicableAPersonaje.java`
- `core/src/main/java/pixelacademy/inventario/Arma.java`
- `core/src/main/java/pixelacademy/inventario/CatalogoObjetos.java`
- `core/src/main/java/pixelacademy/inventario/Consumible.java`
- `core/src/main/java/pixelacademy/inventario/ConsumibleEvolucion.java`
- `core/src/main/java/pixelacademy/inventario/Equipable.java`
- `core/src/main/java/pixelacademy/inventario/Herramienta.java`
- `core/src/main/java/pixelacademy/inventario/Inventario.java`
- `core/src/main/java/pixelacademy/inventario/Llave.java`
- `core/src/main/java/pixelacademy/inventario/Objeto.java`
- `core/src/main/java/pixelacademy/inventario/ObjetoEspecial.java`
- `core/src/main/java/pixelacademy/inventario/Slot.java`
- `core/src/main/java/pixelacademy/inventario/UtilizableEnEscenario.java`
- `core/src/main/java/pixelacademy/inventario/VistaInventario.java`

### Pruebas (9)

- `core/src/test/java/pixelacademy/inventario/BusEventosFalso.java`
- `core/src/test/java/pixelacademy/inventario/CatalogoObjetosTest.java`
- `core/src/test/java/pixelacademy/inventario/Catalogos.java`
- `core/src/test/java/pixelacademy/inventario/InventarioTest.java`
- `core/src/test/java/pixelacademy/inventario/ObjetosTest.java`
- `core/src/test/java/pixelacademy/inventario/PersonajeFalso.java`
- `core/src/test/java/pixelacademy/inventario/ReceptorFalso.java`
- `core/src/test/java/pixelacademy/inventario/SlotTest.java`
- `core/src/test/java/pixelacademy/inventario/VistaFalsa.java`

### Otros (5)

- `assets/datos/catalogo_objetos.properties`
- `docs/modulo3_inventario/Pixel_Academy_Modulo3_Inventario.png`
- `docs/modulo3_inventario/Pixel_Academy_Modulo3_Inventario.svg`
- `docs/modulo3_inventario/REPORTE_INTEGRACION_M3.md`
- `docs/modulo3_inventario/inventario.puml`

## Cómo probar

Estas clases dependen de las de otros módulos, así que solo compilan con el proyecto completo (las 6 partes juntas):

```
./gradlew test         # corre las pruebas
./gradlew lwjgl3:run   # abre el juego
```
