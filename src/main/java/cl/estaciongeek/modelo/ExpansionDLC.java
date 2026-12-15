package cl.estaciongeek.modelo;

public class ExpansionDLC extends ProductoDigital {
    private TipoContenido tipoContenido;
    private int horasContenido;

    public ExpansionDLC(String codigo, String titulo, Genero genero, int anioLanzamiento,
                        double precioBase, double tamanioGb, Estado estado, Estudio estudio,
                        TipoContenido tipoContenido, int horasContenido) {
        super(codigo, titulo, genero, anioLanzamiento, precioBase, tamanioGb, estado, estudio);
        this.tipoContenido = tipoContenido;
        this.horasContenido = horasContenido;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = precioConImpuesto();
        if (tipoContenido == TipoContenido.COSMETICOS) {
            precio *= 0.80;
        }
        return redondear(precio);
    }

    @Override
    public TipoProducto getTipo() { return TipoProducto.DLC; }

    public TipoContenido getTipoContenido() { return tipoContenido; }
    public void setTipoContenido(TipoContenido tipoContenido) { this.tipoContenido = tipoContenido; }
    public int getHorasContenido() { return horasContenido; }
    public void setHorasContenido(int horasContenido) { this.horasContenido = horasContenido; }
}