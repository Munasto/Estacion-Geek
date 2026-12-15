package cl.estaciongeek.modelo;

import cl.estaciongeek.excepciones.ValidacionException;

public abstract class ProductoDigital {
    protected static final double IMPUESTO_DIGITAL = 0.12;

    private final String codigo;
    private String titulo;
    private Genero genero;
    private int anioLanzamiento;
    private double precioBase;
    private double tamanioGb;
    private Estado estado;
    private Estudio estudio;

    public ProductoDigital(String codigo, String titulo, Genero genero, int anioLanzamiento,
                           double precioBase, double tamanioGb, Estado estado, Estudio estudio) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.genero = genero;
        this.anioLanzamiento = anioLanzamiento;
        this.precioBase = precioBase;
        this.tamanioGb = tamanioGb;
        this.estado = estado;
        this.estudio = estudio;
    }

    // Cada tipo redefine estos dos métodos: aquí está el polimorfismo
    public abstract double calcularPrecioFinal();
    public abstract TipoProducto getTipo();

    protected double precioConImpuesto() {
        return precioBase * (1 + IMPUESTO_DIGITAL);
    }

    protected static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    // Sobrecarga: mismo nombre, distintos parámetros
    public void cambiarEstado(Estado nuevoEstado) {
        this.estado = nuevoEstado;
    }

    public void cambiarEstado() throws ValidacionException {
        Estado siguiente = estado.siguiente();
        if (siguiente == null) {
            throw new ValidacionException("El producto ya está en el último estado (Retirado).");
        }
        this.estado = siguiente;
    }

    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Genero getGenero() { return genero; }
    public void setGenero(Genero genero) { this.genero = genero; }
    public int getAnioLanzamiento() { return anioLanzamiento; }
    public void setAnioLanzamiento(int anioLanzamiento) { this.anioLanzamiento = anioLanzamiento; }
    public double getPrecioBase() { return precioBase; }
    public void setPrecioBase(double precioBase) { this.precioBase = precioBase; }
    public double getTamanioGb() { return tamanioGb; }
    public void setTamanioGb(double tamanioGb) { this.tamanioGb = tamanioGb; }
    public Estado getEstado() { return estado; }
    public Estudio getEstudio() { return estudio; }
    public void setEstudio(Estudio estudio) { this.estudio = estudio; }

    @Override
    public String toString() {
        return codigo + " - " + titulo;
    }
}