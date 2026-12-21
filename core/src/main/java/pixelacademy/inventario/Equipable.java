package pixelacademy.inventario;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public interface Equipable {
    int calcularAtaque(int ataqueBase);
    boolean verificarAlcance(float distancia);
    float calcularRecarga(float recargaBase);
}
