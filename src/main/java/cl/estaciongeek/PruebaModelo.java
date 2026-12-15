package cl.estaciongeek;

import cl.estaciongeek.modelo.*;
import java.util.ArrayList;
import java.util.List;

public class PruebaModelo {
    public static void main(String[] args) {
        Estudio e = new Estudio("EST-0001", "Pixel Forge Studio", "Chile", "contacto@pixelforge.test", 2012);

        List<ProductoDigital> catalogo = new ArrayList<>();
        catalogo.add(new JuegoCompleto("JG-00123", "Crónicas del Abismo", Genero.RPG, 2023,
                30.00, 45.5, Estado.EN_REVISION, e, ClasificacionEdad.MAS_16, ModoJuego.MULTIJUGADOR));
        catalogo.add(new ExpansionDLC("DLC-0042", "Trajes Antiguos", Genero.AVENTURA, 2024,
                10.00, 2.0, Estado.EN_REVISION, e, TipoContenido.COSMETICOS, 5));
        catalogo.add(new AccesoAnticipado("AA-0007", "Granja Estelar", Genero.SIMULACION, 2026,
                20.00, 8.3, Estado.EN_REVISION, e, 40, 12));

        for (ProductoDigital p : catalogo) {
            System.out.println(p + " [" + p.getTipo() + "] precio final: " + p.calcularPrecioFinal());
            if (p instanceof Reembolsable r) {
                System.out.println("   reembolsable con 3 horas: " + r.esReembolsable(3));
            }
        }
    }
}