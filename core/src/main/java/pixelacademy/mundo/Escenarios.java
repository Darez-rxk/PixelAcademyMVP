package pixelacademy.mundo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.Enemigo;
import pixelacademy.combate.Jefe;

/**
 * Lugar de una facultad (patio, aula, laboratorio...). Sabe qué hay dentro de su mapa:
 * elementos interactivos, de colisión y peligrosos (las tres asociaciones del diagrama)
 * y los enemigos que Combate le entrega ya creados (RN-27).
 * Las validaciones de movimiento y el paso entre escenarios los coordina ControladorEscenarios.
 */
public class Escenarios {
    private static final int MAX_ENEMIGOS_COMUNES = 8;   // RN-27
    private static final int MAX_JEFES = 1;              // RN-27

    private final String id;
    private final String nombre;
    private final Mapa mapa;
    private boolean desbloqueado;
    private final List<ELEMENTOInteractivo> interactivos = new ArrayList<>();
    private final List<ELEMENTOColision> colisiones = new ArrayList<>();
    private final List<ELEMENTOPeligroso> peligrosos = new ArrayList<>();
    private final List<Enemigo> enemigos = new ArrayList<>();
    private ControladorEscenarios controlador;

    public Escenarios(String id, String nombre, Mapa mapa, boolean desbloqueado, List<Enemigo> enemigos) {
        if (id == null || id.isBlank() || mapa == null) {
            throw new IllegalArgumentException("Escenario con id o mapa inválido");
        }
        this.id = id;
        this.nombre = nombre;
        this.mapa = mapa;
        this.desbloqueado = desbloqueado;
        if (enemigos != null) {
            validarCapacidad(enemigos);
            this.enemigos.addAll(enemigos);
        }
    }

    // ---------- Construcción (la usan Universidad y las pruebas) ----------

    public Escenarios agregar(ELEMENTOInteractivo elemento) {
        elemento.vincularCon(this);
        interactivos.add(elemento);
        return this;
    }

    public Escenarios agregar(ELEMENTOColision elemento) {
        elemento.vincularCon(this);
        colisiones.add(elemento);
        return this;
    }

    public Escenarios agregar(ELEMENTOPeligroso elemento) {
        peligrosos.add(elemento);
        return this;
    }

    // ---------- Métodos del diagrama ----------

    /** Diagrama: +cargarMapa(). Devuelve el mapa (límites) que se valida y se dibuja. */
    public Mapa cargarMapa() {
        return mapa;
    }

    /**
     * Diagrama: +obtenerElemento(posicion). Elemento sobre el que el jugador puede actuar
     * más cercano (interactivo, o puerta/barricada para llaves y herramientas), o null.
     * Devuelve Object porque el diagrama no tiene una clase común: quien lo usa pregunta
     * con instanceof (ELEMENTOInteractivo, ReceptorDeObjeto, Barricada).
     */
    public Object obtenerElemento(Vector2 posicion) {
        if (posicion == null) {
            return null;
        }
        Object masCercano = null;
        float menor = Float.MAX_VALUE;
        for (ELEMENTOInteractivo e : interactivos) {
            if (e.verificarCercania(posicion) && e.distanciaA(posicion) < menor) {
                menor = e.distanciaA(posicion);
                masCercano = e;
            }
        }
        for (ELEMENTOColision e : colisiones) {
            if (e instanceof ReceptorDeObjeto && e.verificarCercania(posicion) && e.distanciaA(posicion) < menor) {
                menor = e.distanciaA(posicion);
                masCercano = e;
            }
        }
        return masCercano;
    }

    // ---------- Consultas de movimiento (las usan ControladorEscenarios y SistemaCombate) ----------

    /** rfmn1. */
    public boolean verificarDentroDeLimites(Vector2 posicion) {
        return mapa.verificarDentroDeLimites(posicion);
    }

    /** rfmn2: muro, puerta cerrada, barricada sin romper, objeto desplazable, casillero o NPC. */
    public boolean verificarObstaculoSolido(Vector2 posicion) {
        for (ELEMENTOColision e : colisiones) {
            if (e.colisionar(posicion)) {
                return true;
            }
        }
        for (ELEMENTOInteractivo e : interactivos) {
            if (e.bloqueaPaso(posicion)) {
                return true;
            }
        }
        return false;
    }

    // ---------- Enemigos (Combate) ----------

    /** Enemigos vivos a una distancia menor o igual al alcance. Nunca devuelve null. */
    public List<Enemigo> buscarEnemigosEnRango(Vector2 posicion, float alcance) {
        if (posicion == null) {
            return List.of();
        }
        List<Enemigo> enRango = new ArrayList<>();
        for (Enemigo enemigo : enemigos) {
            if (enemigo.verificarVida() && enemigo.estaEnRango(posicion, alcance)) {
                enRango.add(enemigo);
            }
        }
        return enRango;
    }

    /** RN-33 y RN-41: tras una derrota los comunes vuelven a su inicio; un jefe derrotado sigue derrotado. */
    public void reiniciarEnemigos() {
        for (Enemigo enemigo : enemigos) {
            if (enemigo instanceof Jefe && !enemigo.verificarVida()) {
                continue;
            }
            enemigo.reiniciar();
        }
    }

    /** rfef15: lo usa Facultad al recibir una recompensa DESBLOQUEO_ZONA. */
    public void desbloquear() {
        desbloqueado = true;
    }

    public boolean verificarDesbloqueado() {
        return desbloqueado;
    }

    // ---------- Uso interno del paquete ----------

    void vincularControlador(ControladorEscenarios controlador) {
        this.controlador = controlador;
    }

    void registrarCambioEstado(String idElemento, String estado) {
        if (controlador != null) {
            controlador.registrarCambioEstado(idElemento, estado);
        }
    }

    boolean tieneId(String otroId) {
        return id.equals(otroId);
    }

    /** rfef14: la condición de acceso se cumple si el elemento indicado ya permite el paso. */
    boolean elementoPermitePaso(String idElemento) {
        for (ELEMENTOInteractivo e : interactivos) {
            if (e.getId().equals(idElemento)) {
                return e.permitePaso();
            }
        }
        for (ELEMENTOColision e : colisiones) {
            if (e.getId().equals(idElemento)) {
                return e.permitePaso();
            }
        }
        return false;
    }

    List<ObjetoDesplazable> desplazablesEn(Vector2 posicion) {
        List<ObjetoDesplazable> r = new ArrayList<>();
        for (ELEMENTOColision e : colisiones) {
            if (e instanceof ObjetoDesplazable d && d.contiene(posicion)) {
                r.add(d);
            }
        }
        return r;
    }

    List<ELEMENTOPeligroso> peligrososEn(Vector2 posicion) {
        List<ELEMENTOPeligroso> r = new ArrayList<>();
        for (ELEMENTOPeligroso e : peligrosos) {
            if (e.contiene(posicion)) {
                r.add(e);
            }
        }
        return r;
    }

    /** CU-MUN-019: área dentro del mapa y sin otro elemento sólido encima. */
    boolean puedeOcupar(ELEMENTOColision movido, Rectangle area) {
        if (!mapa.contieneArea(area)) {
            return false;
        }
        for (ELEMENTOColision otro : colisiones) {
            if (otro != movido && otro.ocupaEspacio() && otro.seSuperponeCon(area)) {
                return false;
            }
        }
        for (ELEMENTOInteractivo otro : interactivos) {
            Rectangle suya = new Rectangle(otro.getPosicion().x, otro.getPosicion().y, otro.getAncho(), otro.getAlto());
            if (!otro.permitePaso() && suya.overlaps(area)) {
                return false;
            }
        }
        return true;
    }

    /** rfmn11: puertas, casilleros, barricadas y objetos vuelven a su estado inicial. */
    void restablecerElementos() {
        interactivos.forEach(ELEMENTOInteractivo::restablecer);
        colisiones.forEach(ELEMENTOColision::restablecer);
    }

    /** rfmn11: reinicio manual completo, incluidos los jefes (RN-33). */
    void restablecerEnemigos() {
        enemigos.forEach(Enemigo::reiniciar);
    }

    private static void validarCapacidad(List<Enemigo> enemigos) {
        long jefes = enemigos.stream().filter(e -> e instanceof Jefe).count();
        long comunes = enemigos.size() - jefes;
        if (jefes > MAX_JEFES || comunes > MAX_ENEMIGOS_COMUNES) {
            throw new IllegalArgumentException("RN-27: máximo 8 enemigos comunes y 1 jefe por escenario");
        }
    }

    // ---------- Consultas para la pantalla ----------

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public float getAncho() {
        return mapa.getAncho();
    }

    public float getAlto() {
        return mapa.getAlto();
    }

    public List<ELEMENTOInteractivo> getInteractivos() {
        return Collections.unmodifiableList(interactivos);
    }

    public List<ELEMENTOColision> getColisiones() {
        return Collections.unmodifiableList(colisiones);
    }

    public List<ELEMENTOPeligroso> getPeligrosos() {
        return Collections.unmodifiableList(peligrosos);
    }

    public List<Enemigo> getEnemigos() {
        return Collections.unmodifiableList(enemigos);
    }
}
