package cl.estaciongeek.dao;

import cl.estaciongeek.excepciones.PersistenciaException;
import cl.estaciongeek.modelo.ProductoDigital;
import cl.estaciongeek.modelo.TipoProducto;
import java.util.List;

public interface ProductoDAO {
    void insertar(ProductoDigital producto) throws PersistenciaException;
    List<ProductoDigital> listarTodos() throws PersistenciaException;
    ProductoDigital buscarPorCodigo(String codigo) throws PersistenciaException;
    void actualizar(ProductoDigital producto) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
    boolean existeCodigo(String codigo) throws PersistenciaException;
    int contarPorEstudio(String codigoEstudio) throws PersistenciaException;
    int contarActivosPorTipo(TipoProducto tipo) throws PersistenciaException;
}