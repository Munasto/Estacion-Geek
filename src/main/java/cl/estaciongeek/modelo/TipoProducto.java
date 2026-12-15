package cl.estaciongeek.modelo;

public enum TipoProducto {
    JUEGO("Juego completo"), DLC("Expansión (DLC)"), ACCESO_ANTICIPADO("Acceso anticipado");

    private final String etiqueta;

    TipoProducto(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}