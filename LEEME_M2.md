# Pixel Academy · Mundo y escenarios (M2)

Parte del proyecto Pixel Academy con el Mundo (M2) ya reorganizado igual al diagrama general final 1.0 (Facultad = nivel).
Base: proyecto "Pixel_Academy_esqueleto_java_v3_1" (commit `a53b805` del repositorio Darez-rxk/PixelAcademy).

Las carpetas conservan las rutas originales del proyecto (`core/src/main/java/pixelacademy/...`), así que al juntar las 6 partes en el mismo repositorio el proyecto queda completo.

## Archivos que cambiaron en esta parte

- `core/src/main/java/pixelacademy/mundo/AccesoNivel.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/Barricada.java`: Actualizado para el Mundo nuevo.
- `core/src/main/java/pixelacademy/mundo/CableElectrico.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/Casillero.java`: Actualizado para el Mundo nuevo.
- `core/src/main/java/pixelacademy/mundo/ControladorEscenarios.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/ControladorNivel.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/DerrameQuimicos.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/ELEMENTOColision.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/ELEMENTOInteractivo.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/ELEMENTOPeligroso.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/Escenarios.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/EstadoElemento.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/Facultad.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/GestorPosicionJugador.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/Mapa.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/Mundo.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/Muro.java`: Actualizado para el Mundo nuevo.
- `core/src/main/java/pixelacademy/mundo/NIVELBloqueado.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/NIVELDesbloqueado.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/NPC.java`: Actualizado para el Mundo nuevo.
- `core/src/main/java/pixelacademy/mundo/Notificador.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/ObjetoDesplazable.java`: Actualizado para el Mundo nuevo.
- `core/src/main/java/pixelacademy/mundo/Permitido.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/Pinchos.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/Puerta.java`: Actualizado para el Mundo nuevo.
- `core/src/main/java/pixelacademy/mundo/PuntosConexion.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/ReceptorDeObjeto.java`: Actualizado para el Mundo nuevo.
- `core/src/main/java/pixelacademy/mundo/Registro.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/ReinicioNivel.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/Restringido.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/Trampa.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/TransicionZona.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/Universidad.java`: Nuevo (clase del diagrama general).
- `core/src/main/java/pixelacademy/mundo/VidriosRotos.java`: Nuevo (clase del diagrama general).
- `core/src/test/java/pixelacademy/mundo/ElementosTest.java`: Prueba/doble actualizado para usar Facultad, Escenarios o ELEMENTOInteractivo.
- `core/src/test/java/pixelacademy/mundo/EscenariosTest.java`: Prueba nueva.
- `core/src/test/java/pixelacademy/mundo/FacultadTest.java`: Prueba nueva.
- `core/src/test/java/pixelacademy/mundo/MundoTest.java`: Prueba nueva.
- `core/src/test/java/pixelacademy/mundo/PuntosConexionTest.java`: Prueba nueva.
- `docs/mundo/diagrama_mundo_v6.puml`: Nuevo (clase del diagrama general).

**Hay que borrar del repositorio** (ya no existen):

- `core/src/main/java/pixelacademy/mundo/Colisionable.java`
- `core/src/main/java/pixelacademy/mundo/ElementoEscenario.java`
- `core/src/main/java/pixelacademy/mundo/Escenario.java`
- `core/src/main/java/pixelacademy/mundo/EstadoNivel.java`
- `core/src/main/java/pixelacademy/mundo/FabricaNiveles.java`
- `core/src/main/java/pixelacademy/mundo/Interactuable.java`
- `core/src/main/java/pixelacademy/mundo/Nivel.java`
- `core/src/main/java/pixelacademy/mundo/ObstaculoPeligroso.java`
- `core/src/main/java/pixelacademy/mundo/PuntoConexion.java`
- `core/src/main/java/pixelacademy/mundo/TipoObstaculo.java`
- `core/src/test/java/pixelacademy/mundo/EscenarioTest.java`
- `core/src/test/java/pixelacademy/mundo/NivelTest.java`
- `core/src/test/java/pixelacademy/mundo/PuntoConexionTest.java`
- `docs/mundo/diagrama_mundo_v5.png`
- `docs/mundo/diagrama_mundo_v5.puml`

## Todos los archivos de esta parte

- `core/src/main/java/pixelacademy/mundo/AccesoNivel.java`
- `core/src/main/java/pixelacademy/mundo/Barricada.java`
- `core/src/main/java/pixelacademy/mundo/CableElectrico.java`
- `core/src/main/java/pixelacademy/mundo/Casillero.java`
- `core/src/main/java/pixelacademy/mundo/ControladorEscenarios.java`
- `core/src/main/java/pixelacademy/mundo/ControladorNivel.java`
- `core/src/main/java/pixelacademy/mundo/DerrameQuimicos.java`
- `core/src/main/java/pixelacademy/mundo/ELEMENTOColision.java`
- `core/src/main/java/pixelacademy/mundo/ELEMENTOInteractivo.java`
- `core/src/main/java/pixelacademy/mundo/ELEMENTOPeligroso.java`
- `core/src/main/java/pixelacademy/mundo/Escenarios.java`
- `core/src/main/java/pixelacademy/mundo/EstadoElemento.java`
- `core/src/main/java/pixelacademy/mundo/Facultad.java`
- `core/src/main/java/pixelacademy/mundo/GestorPosicionJugador.java`
- `core/src/main/java/pixelacademy/mundo/Mapa.java`
- `core/src/main/java/pixelacademy/mundo/Mundo.java`
- `core/src/main/java/pixelacademy/mundo/Muro.java`
- `core/src/main/java/pixelacademy/mundo/NIVELBloqueado.java`
- `core/src/main/java/pixelacademy/mundo/NIVELDesbloqueado.java`
- `core/src/main/java/pixelacademy/mundo/NPC.java`
- `core/src/main/java/pixelacademy/mundo/Notificador.java`
- `core/src/main/java/pixelacademy/mundo/ObjetoDesplazable.java`
- `core/src/main/java/pixelacademy/mundo/Permitido.java`
- `core/src/main/java/pixelacademy/mundo/Pinchos.java`
- `core/src/main/java/pixelacademy/mundo/Puerta.java`
- `core/src/main/java/pixelacademy/mundo/PuntosConexion.java`
- `core/src/main/java/pixelacademy/mundo/ReceptorDeObjeto.java`
- `core/src/main/java/pixelacademy/mundo/Registro.java`
- `core/src/main/java/pixelacademy/mundo/ReinicioNivel.java`
- `core/src/main/java/pixelacademy/mundo/Restringido.java`
- `core/src/main/java/pixelacademy/mundo/Trampa.java`
- `core/src/main/java/pixelacademy/mundo/TransicionZona.java`
- `core/src/main/java/pixelacademy/mundo/Universidad.java`
- `core/src/main/java/pixelacademy/mundo/VidriosRotos.java`
- `core/src/test/java/pixelacademy/mundo/Dobles.java`
- `core/src/test/java/pixelacademy/mundo/ElementosTest.java`
- `core/src/test/java/pixelacademy/mundo/EscenariosTest.java`
- `core/src/test/java/pixelacademy/mundo/FacultadTest.java`
- `core/src/test/java/pixelacademy/mundo/MundoTest.java`
- `core/src/test/java/pixelacademy/mundo/PuntosConexionTest.java`
- `docs/mundo/LEEME_M2.md`
- `docs/mundo/diagrama_mundo_v6.puml`

## Importante al subir a GitHub

Las 6 partes dependen unas de otras (el Mundo nuevo cambia nombres que usan Núcleo, Personajes, Combate y Misiones).
Suban las 6 en el mismo momento (o en la misma rama) o el proyecto no compilará a medias.

Para probar con todo junto: `./gradlew test` y `./gradlew lwjgl3:run`.

Detalle completo del cambio del Mundo: `docs/mundo/LEEME_M2.md`.
