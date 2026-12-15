package cl.estaciongeek;

import cl.estaciongeek.dao.EstudioDAOJdbc;
import cl.estaciongeek.dao.ProductoDAOJdbc;
import cl.estaciongeek.excepciones.CodigoDuplicadoException;
import cl.estaciongeek.excepciones.PersistenciaException;
import cl.estaciongeek.excepciones.ValidacionException;
import cl.estaciongeek.modelo.*;
import cl.estaciongeek.repositorio.CatalogoRepository;

public class PruebaPersistencia {
    public static void main(String[] args) {
        CatalogoRepository repo = new CatalogoRepository(new ProductoDAOJdbc(), new EstudioDAOJdbc());
        try {
            System.out.println("--- Catálogo inicial ---");
            for (ProductoDigital p : repo.listarProductos()) {
                System.out.println(p + " | " + p.getTipo() + " | " + p.getEstado()
                        + " | precio final: " + p.calcularPrecioFinal());
            }

            Estudio estudio = repo.buscarEstudio("EST-0002");
            JuegoCompleto nuevo = new JuegoCompleto("JG-00200", "Torre de Cristal", Genero.PUZLES, 2022,
                    15.00, 3.2, Estado.EN_REVISION, estudio,
                    ClasificacionEdad.TODO_PUBLICO, ModoJuego.UN_JUGADOR);
            repo.registrarProducto(nuevo);
            System.out.println("Registrado: " + nuevo);

            try {
                repo.registrarProducto(nuevo);
            } catch (CodigoDuplicadoException e) {
                System.out.println("Error esperado -> " + e.getMessage());
            }

            repo.avanzarEstado(nuevo);
            System.out.println("Nuevo estado en la base: " + repo.buscarProducto("JG-00200").getEstado());

            repo.eliminarProducto("JG-00200");
            System.out.println("Eliminado. Total de productos: " + repo.listarProductos().size());
        } catch (ValidacionException e) {
            System.out.println("Validación: " + e.getMessage());
        } catch (PersistenciaException e) {
            System.out.println("Base de datos: " + e.getMessage());
        }
    }
}