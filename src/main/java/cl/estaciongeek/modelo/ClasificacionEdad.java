package cl.estaciongeek.modelo;

public enum ClasificacionEdad {
    TODO_PUBLICO("Todo público"), MAS_12("+12"), MAS_16("+16"), MAS_18("+18");

    private final String etiqueta;

    ClasificacionEdad(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static ClasificacionEdad desdeEtiqueta(String etiqueta) {
        for (ClasificacionEdad c : values()) {
            if (c.etiqueta.equals(etiqueta)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Clasificación no válida: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}