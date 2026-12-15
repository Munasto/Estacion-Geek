package cl.estaciongeek.excepciones;

public class CodigoDuplicadoException extends ValidacionException {
    public CodigoDuplicadoException(String codigo) {
        super("Ya existe un registro con el código " + codigo + ".");
    }
}