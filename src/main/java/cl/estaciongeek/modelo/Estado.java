package cl.estaciongeek.modelo;

public enum Estado {
    EN_REVISION("En revisión"), APROBADO("Aprobado"), PUBLICADO("Publicado"), RETIRADO("Retirado");

    private final String etiqueta;

    Estado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static Estado desdeEtiqueta(String etiqueta) {
        for (Estado e : values()) {
            if (e.etiqueta.equals(etiqueta)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado no válido: " + etiqueta);
    }

    public Estado siguiente() {
        Estado[] todos = values();
        return ordinal() < todos.length - 1 ? todos[ordinal() + 1] : null;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}