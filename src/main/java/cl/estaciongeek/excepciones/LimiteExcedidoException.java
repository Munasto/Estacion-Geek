package cl.estaciongeek.excepciones;

public class LimiteExcedidoException extends ValidacionException {
    public LimiteExcedidoException(String mensaje) {
        super(mensaje);
    }
}