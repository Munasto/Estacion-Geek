package cl.estaciongeek.modelo;

public enum Genero {
    ACCION("Acción"), AVENTURA("Aventura"), RPG("RPG"), ESTRATEGIA("Estrategia"),
    DEPORTES("Deportes"), SIMULACION("Simulación"), TERROR("Terror"), PUZLES("Puzles");

    private final String etiqueta;

    Genero(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static Genero desdeEtiqueta(String etiqueta) {
        for (Genero g : values()) {
            if (g.etiqueta.equals(etiqueta)) {
                return g;
            }
        }
        throw new IllegalArgumentException("Género no válido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
