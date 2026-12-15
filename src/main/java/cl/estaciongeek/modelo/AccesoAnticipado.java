package cl.estaciongeek.modelo;

public class AccesoAnticipado extends ProductoDigital implements Reembolsable {
    private static final int HORAS_MAX_REEMBOLSO = 5;

    private int porcentajeAvance;
    private int mesesLanzamiento;

    public AccesoAnticipado(String codigo, String titulo, Genero genero, int anioLanzamiento,
                            double precioBase, double tamanioGb, Estado estado, Estudio estudio,
                            int porcentajeAvance, int mesesLanzamiento) {
        super(codigo, titulo, genero, anioLanzamiento, precioBase, tamanioGb, estado, estudio);
        this.porcentajeAvance = porcentajeAvance;
        this.mesesLanzamiento = mesesLanzamiento;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = precioConImpuesto();
        precio *= (porcentajeAvance < 50) ? 0.75 : 0.90;
        return redondear(precio);
    }

    @Override
    public TipoProducto getTipo() { return TipoProducto.ACCESO_ANTICIPADO; }

    @Override
    public boolean esReembolsable(int horasJugadas) {
        return horasJugadas <= HORAS_MAX_REEMBOLSO;
    }

    public int getPorcentajeAvance() { return porcentajeAvance; }
    public void setPorcentajeAvance(int porcentajeAvance) { this.porcentajeAvance = porcentajeAvance; }
    public int getMesesLanzamiento() { return mesesLanzamiento; }
    public void setMesesLanzamiento(int mesesLanzamiento) { this.mesesLanzamiento = mesesLanzamiento; }
}