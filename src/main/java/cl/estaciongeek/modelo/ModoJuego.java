package cl.estaciongeek.modelo;

public enum ModoJuego {
    UN_JUGADOR("Un jugador"), MULTIJUGADOR("Multijugador"), COOPERATIVO("Cooperativo");

    private final String etiqueta;

    ModoJuego(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static ModoJuego desdeEtiqueta(String etiqueta) {
        for (ModoJuego m : values()) {
            if (m.etiqueta.equals(etiqueta)) {
                return m;
            }
        }
        throw new IllegalArgumentException("Modo de juego no válido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}