package pixelacademy.inventario;

/** Carga el catálogo real del Anexo C.2 para las pruebas. */
final class Catalogos {
    /** Gradle ejecuta las pruebas desde core/; el catálogo vive en assets/datos/. */
    static final String RUTA = "../assets/datos/catalogo_objetos.properties";

    private Catalogos() {
    }

    static CatalogoObjetos real() {
        CatalogoObjetos catalogo = new CatalogoObjetos();
        catalogo.cargar(RUTA);
        return catalogo;
    }
}
