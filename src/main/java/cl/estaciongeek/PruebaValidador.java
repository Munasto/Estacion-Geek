package cl.estaciongeek;

import cl.estaciongeek.excepciones.ValidacionException;
import cl.estaciongeek.modelo.TipoProducto;
import cl.estaciongeek.util.Validador;

public class PruebaValidador {
    public static void main(String[] args) {
        String[] pruebas = {"JG-00123", "JG-123", "DLC-0042"};
        for (String c : pruebas) {
            try {
                System.out.println(Validador.codigoProducto(c, TipoProducto.JUEGO) + " -> válido");
            } catch (ValidacionException e) {
                System.out.println(c + " -> " + e.getMessage());
            }
        }
        try {
            Validador.decimal("200", "Precio base", 0.99, 149.99);
        } catch (ValidacionException e) {
            System.out.println(e.getMessage());
        }
    }
}