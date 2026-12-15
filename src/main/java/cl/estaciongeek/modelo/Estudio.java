package cl.estaciongeek.modelo;

public class Estudio {
    private final String codigoEstudio;
    private String nombre;
    private String pais;
    private String correo;
    private int anioFundacion;

    public Estudio(String codigoEstudio, String nombre, String pais, String correo, int anioFundacion) {
        this.codigoEstudio = codigoEstudio;
        this.nombre = nombre;
        this.pais = pais;
        this.correo = correo;
        this.anioFundacion = anioFundacion;
    }

    public String getCodigoEstudio() { return codigoEstudio; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public int getAnioFundacion() { return anioFundacion; }
    public void setAnioFundacion(int anioFundacion) { this.anioFundacion = anioFundacion; }

    @Override
    public String toString() {
        return codigoEstudio + " - " + nombre;
    }
}