package cl.estaciongeek.dao;

import cl.estaciongeek.excepciones.PersistenciaException;
import cl.estaciongeek.modelo.Estudio;
import java.util.List;

public interface EstudioDAO {
    void insertar(Estudio estudio) throws PersistenciaException;
    List<Estudio> listarTodos() throws PersistenciaException;
    Estudio buscarPorCodigo(String codigo) throws PersistenciaException;
    void actualizar(Estudio estudio) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
    boolean existeCodigo(String codigo) throws PersistenciaException;
    boolean existeNombre(String nombre, String codigoExcluido) throws PersistenciaException;
}