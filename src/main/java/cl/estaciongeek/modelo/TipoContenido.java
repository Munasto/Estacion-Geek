package cl.estaciongeek.modelo;

public enum TipoContenido {
    HISTORIA("Historia"), PERSONAJES("Personajes"), MAPAS("Mapas"), COSMETICOS("Cosméticos");

    private final String etiqueta;

    TipoContenido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static TipoContenido desdeEtiqueta(String etiqueta) {
        for (TipoContenido t : values()) {
            if (t.etiqueta.equals(etiqueta)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de contenido no válido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}