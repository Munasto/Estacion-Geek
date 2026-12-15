package cl.estaciongeek.modelo;

public class JuegoCompleto extends ProductoDigital implements Reembolsable {
    private static final int HORAS_MAX_REEMBOLSO = 2;

    private ClasificacionEdad clasificacion;
    private ModoJuego modoJuego;

    public JuegoCompleto(String codigo, String titulo, Genero genero, int anioLanzamiento,
                         double precioBase, double tamanioGb, Estado estado, Estudio estudio,
                         ClasificacionEdad clasificacion, ModoJuego modoJuego) {
        super(codigo, titulo, genero, anioLanzamiento, precioBase, tamanioGb, estado, estudio);
        this.clasificacion = clasificacion;
        this.modoJuego = modoJuego;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = precioConImpuesto();
        if (modoJuego == ModoJuego.MULTIJUGADOR || modoJuego == ModoJuego.COOPERATIVO) {
            precio += 3.00;
        }
        return redondear(precio);
    }

    @Override
    public TipoProducto getTipo() { return TipoProducto.JUEGO; }

    @Override
    public boolean esReembolsable(int horasJugadas) {
        return horasJugadas <= HORAS_MAX_REEMBOLSO;
    }

    public ClasificacionEdad getClasificacion() { return clasificacion; }
    public void setClasificacion(ClasificacionEdad clasificacion) { this.clasificacion = clasificacion; }
    public ModoJuego getModoJuego() { return modoJuego; }
    public void setModoJuego(ModoJuego modoJuego) { this.modoJuego = modoJuego; }
}