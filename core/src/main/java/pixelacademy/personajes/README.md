# Movimiento y habilidades del personaje

## Cómo se mueve el personaje

[`MovimientoPersonaje.mover()`](MovimientoPersonaje.java) calcula el desplazamiento de un fotograma.
Por ejemplo, a 100 píxeles por segundo hacia la derecha, en 0,5 segundos devuelve el vector `(50, 0)`.

[`Personaje.calcularSiguientePosicion()`](Personaje.java) suma ese vector a una copia de la posición actual.
Así, [`Juego`](../nucleo/Juego.java) puede validar el recorrido antes de llamar a `ubicarEn()`.
El método `Personaje.mover()` aplica el desplazamiento directamente y omite esa validación.

## Habilidades disponibles

| Habilidad | Costo de maná | Recarga | Efecto |
| --- | ---: | ---: | --- |
| [Doble salto](DobleSalto.java) | 4 | 1 s | Permite un salto adicional en el aire. |
| [Carrera veloz](CarreraVeloz.java) | 6 | 5 s | Aumenta la velocidad un 50 % durante 3 s y otorga 0,25 s de invulnerabilidad. |
| [Regeneración de maná](RegeneracionMana.java) | 2 | 15 s | Recupera 2 puntos de maná por segundo durante 5 s, sin superar el máximo. |

## Cómo funciona el doble salto

En este ejemplo, el personaje tiene 20 puntos de maná y lleva [`DobleSalto`](DobleSalto.java) en la ranura 2.

1. `personaje.saltar()` inicia el primer salto.
2. En el aire, `personaje.usarHabilidad(2)` pide a [`GestorHabilidades`](GestorHabilidades.java) que active la habilidad de esa ranura.
3. [`Habilidad.ejecutar()`](Habilidad.java) comprueba la recarga y pide al personaje que consuma 4 puntos de maná. Si el personaje no tiene suficiente maná, devuelve `false` sin aplicar el efecto ni iniciar la recarga.
4. Si hay suficiente maná, `DobleSalto.aplicarEfecto()` activa el segundo salto y reinicia el tiempo en el aire. El personaje queda con 16 puntos de maná.

Al aterrizar, el personaje vuelve a tener un solo salto normal. La recarga de la habilidad dura 1 segundo desde su activación. Volver a pulsar la tecla durante ese segundo no consume más maná.

## Pruebas

Con JDK 21 instalado, abre PowerShell en la raíz del proyecto y ejecuta las pruebas del paquete.

```powershell
.\gradlew.bat :core:test --tests "pixelacademy.personajes.*"
```

[MovimientoPersonajeTest](../../../../test/java/pixelacademy/personajes/MovimientoPersonajeTest.java) comprueba el desplazamiento y los saltos.
[HabilidadTest](../../../../test/java/pixelacademy/personajes/HabilidadTest.java) verifica el costo y la recarga.
[PersonajeTest](../../../../test/java/pixelacademy/personajes/PersonajeTest.java) incluye el ejemplo del doble salto en la ranura 2.
