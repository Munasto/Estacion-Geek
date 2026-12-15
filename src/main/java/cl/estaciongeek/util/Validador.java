package cl.estaciongeek.util;

import cl.estaciongeek.excepciones.ValidacionException;
import cl.estaciongeek.modelo.TipoProducto;

import java.time.Year;
import java.util.regex.Pattern;

public class Validador {

    private static final Pattern CODIGO_JUEGO = Pattern.compile("^JG-\\d{5}$");
    private static final Pattern CODIGO_DLC = Pattern.compile("^DLC-\\d{4}$");
    private static final Pattern CODIGO_AA = Pattern.compile("^AA-\\d{4}$");
    private static final Pattern CODIGO_ESTUDIO = Pattern.compile("^EST-\\d{4}$");
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Validador() {
    }

    public static int anioActual() {
        return Year.now().getValue();
    }

    // ---------- textos ----------

    public static String textoObligatorio(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo \"" + campo + "\" es obligatorio.");
        }
        return valor.trim();
    }

    public static String texto(String valor, String campo, int min, int max) throws ValidacionException {
        String limpio = textoObligatorio(valor, campo);
        if (limpio.length() < min || limpio.length() > max) {
            throw new ValidacionException("\"" + campo + "\" debe tener entre " + min
                    + " y " + max + " caracteres.");
        }
        return limpio;
    }

    // Para ComboBox: comprueba que se haya elegido algo
    public static <T> T seleccion(T valor, String campo) throws ValidacionException {
        if (valor == null) {
            throw new ValidacionException("Debe seleccionar un valor para \"" + campo + "\".");
        }
        return valor;
    }

    // ---------- números ----------

    public static int entero(String texto, String campo, int min, int max) throws ValidacionException {
        String limpio = textoObligatorio(texto, campo);
        int numero;
        try {
            numero = Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new ValidacionException("\"" + campo + "\" debe ser un número entero.");
        }
        validarRango(numero, campo, min, max);
        return numero;
    }

    public static double decimal(String texto, String campo, double min, double max)
            throws ValidacionException {
        String limpio = textoObligatorio(texto, campo).replace(',', '.');
        double numero;
        try {
            numero = Double.parseDouble(limpio);
        } catch (NumberFormatException e) {
            throw new ValidacionException("\"" + campo + "\" debe ser un número (ejemplo: 29.99).");
        }
        validarRango(numero, campo, min, max);
        return numero;
    }

    // Sobrecarga: mismo nombre, uno para enteros y otro para decimales
    public static void validarRango(int valor, String campo, int min, int max) throws ValidacionException {
        if (valor < min || valor > max) {
            throw new ValidacionException("\"" + campo + "\" debe estar entre " + min + " y " + max + ".");
        }
    }

    public static void validarRango(double valor, String campo, double min, double max)
            throws ValidacionException {
        if (Double.isNaN(valor) || valor < min || valor > max) {
            throw new ValidacionException("\"" + campo + "\" debe estar entre " + min + " y " + max + ".");
        }
    }

    // ---------- formatos ----------

    public static String codigoProducto(String codigo, TipoProducto tipo) throws ValidacionException {
        String limpio = textoObligatorio(codigo, "Código").toUpperCase();
        Pattern patron;
        String ejemplo;
        if (tipo == TipoProducto.JUEGO) {
            patron = CODIGO_JUEGO;
            ejemplo = "JG-00123";
        } else if (tipo == TipoProducto.DLC) {
            patron = CODIGO_DLC;
            ejemplo = "DLC-0042";
        } else {
            patron = CODIGO_AA;
            ejemplo = "AA-0007";
        }
        if (!patron.matcher(limpio).matches()) {
            throw new ValidacionException("El código no respeta el formato del tipo " + tipo
                    + " (ejemplo: " + ejemplo + ").");
        }
        return limpio;
    }

    public static String codigoEstudio(String codigo) throws ValidacionException {
        String limpio = textoObligatorio(codigo, "Código de estudio").toUpperCase();
        if (!CODIGO_ESTUDIO.matcher(limpio).matches()) {
            throw new ValidacionException("El código de estudio debe tener el formato EST-0000 (ejemplo: EST-0001).");
        }
        return limpio;
    }

    public static String correo(String valor) throws ValidacionException {
        String limpio = textoObligatorio(valor, "Correo de contacto");
        if (!CORREO.matcher(limpio).matches()) {
            throw new ValidacionException("El correo de contacto no tiene un formato válido (ejemplo: contacto@estudio.test).");
        }
        return limpio;
    }
}