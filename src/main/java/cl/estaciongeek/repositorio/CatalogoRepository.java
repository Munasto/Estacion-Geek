package cl.estaciongeek.repositorio;

import cl.estaciongeek.dao.EstudioDAO;
import cl.estaciongeek.dao.ProductoDAO;
import cl.estaciongeek.excepciones.CodigoDuplicadoException;
import cl.estaciongeek.excepciones.LimiteExcedidoException;
import cl.estaciongeek.excepciones.PersistenciaException;
import cl.estaciongeek.excepciones.ValidacionException;
import cl.estaciongeek.modelo.Estudio;
import cl.estaciongeek.modelo.ProductoDigital;
import cl.estaciongeek.modelo.TipoProducto;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class CatalogoRepository {

    private static final int MAX_PRODUCTOS_POR_ESTUDIO = 4;
    private static final Map<TipoProducto, Integer> CAPACIDAD_POR_TIPO = new EnumMap<>(TipoProducto.class);

    static {
        CAPACIDAD_POR_TIPO.put(TipoProducto.JUEGO, 10);
        CAPACIDAD_POR_TIPO.put(TipoProducto.DLC, 8);
        CAPACIDAD_POR_TIPO.put(TipoProducto.ACCESO_ANTICIPADO, 5);
    }

    private final ProductoDAO productoDAO;
    private final EstudioDAO estudioDAO;

    public CatalogoRepository(ProductoDAO productoDAO, EstudioDAO estudioDAO) {
        this.productoDAO = productoDAO;
        this.estudioDAO = estudioDAO;
    }

    // ---------------- Productos ----------------

    public void registrarProducto(ProductoDigital producto)
            throws ValidacionException, PersistenciaException {
        if (productoDAO.existeCodigo(producto.getCodigo())) {
            throw new CodigoDuplicadoException(producto.getCodigo());
        }
        String codigoEstudio = producto.getEstudio().getCodigoEstudio();
        if (productoDAO.contarPorEstudio(codigoEstudio) >= MAX_PRODUCTOS_POR_ESTUDIO) {
            throw new LimiteExcedidoException("El estudio " + codigoEstudio + " ya tiene "
                    + MAX_PRODUCTOS_POR_ESTUDIO + " productos, que es el máximo permitido.");
        }
        int capacidad = CAPACIDAD_POR_TIPO.get(producto.getTipo());
        if (productoDAO.contarActivosPorTipo(producto.getTipo()) >= capacidad) {
            throw new LimiteExcedidoException("Se alcanzó la capacidad máxima de " + capacidad
                    + " productos de tipo " + producto.getTipo() + " (sin contar los retirados).");
        }
        productoDAO.insertar(producto);
    }

    public List<ProductoDigital> listarProductos() throws PersistenciaException {
        return productoDAO.listarTodos();
    }

    public ProductoDigital buscarProducto(String codigo) throws PersistenciaException {
        return productoDAO.buscarPorCodigo(codigo);
    }

    public void actualizarProducto(ProductoDigital producto)
            throws ValidacionException, PersistenciaException {
        ProductoDigital actual = productoDAO.buscarPorCodigo(producto.getCodigo());
        String nuevoEstudio = producto.getEstudio().getCodigoEstudio();
        boolean cambiaDeEstudio = actual != null
                && !actual.getEstudio().getCodigoEstudio().equals(nuevoEstudio);
        if (cambiaDeEstudio && productoDAO.contarPorEstudio(nuevoEstudio) >= MAX_PRODUCTOS_POR_ESTUDIO) {
            throw new LimiteExcedidoException("El estudio " + nuevoEstudio + " ya tiene "
                    + MAX_PRODUCTOS_POR_ESTUDIO + " productos, que es el máximo permitido.");
        }
        productoDAO.actualizar(producto);
    }

    public void eliminarProducto(String codigo) throws PersistenciaException {
        productoDAO.eliminar(codigo);
    }

    public void avanzarEstado(ProductoDigital producto)
            throws ValidacionException, PersistenciaException {
        producto.cambiarEstado();               // lanza ValidacionException si ya está Retirado
        productoDAO.actualizar(producto);
    }

    // ---------------- Estudios ----------------

    public void registrarEstudio(Estudio estudio) throws ValidacionException, PersistenciaException {
        if (estudioDAO.existeCodigo(estudio.getCodigoEstudio())) {
            throw new CodigoDuplicadoException(estudio.getCodigoEstudio());
        }
        if (estudioDAO.existeNombre(estudio.getNombre(), estudio.getCodigoEstudio())) {
            throw new ValidacionException("Ya existe un estudio con el nombre \"" + estudio.getNombre() + "\".");
        }
        estudioDAO.insertar(estudio);
    }

    public List<Estudio> listarEstudios() throws PersistenciaException {
        return estudioDAO.listarTodos();
    }

    public Estudio buscarEstudio(String codigo) throws PersistenciaException {
        return estudioDAO.buscarPorCodigo(codigo);
    }

    public void actualizarEstudio(Estudio estudio) throws ValidacionException, PersistenciaException {
        if (estudioDAO.existeNombre(estudio.getNombre(), estudio.getCodigoEstudio())) {
            throw new ValidacionException("Ya existe otro estudio con el nombre \"" + estudio.getNombre() + "\".");
        }
        estudioDAO.actualizar(estudio);
    }

    public void eliminarEstudio(String codigo) throws PersistenciaException {
        estudioDAO.eliminar(codigo);
    }
}