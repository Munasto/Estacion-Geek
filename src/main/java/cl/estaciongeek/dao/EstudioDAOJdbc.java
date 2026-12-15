package cl.estaciongeek.dao;

import cl.estaciongeek.excepciones.PersistenciaException;
import cl.estaciongeek.modelo.Estudio;
import cl.estaciongeek.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EstudioDAOJdbc implements EstudioDAO {

    private static final String SELECT =
            "SELECT codigo_estudio, nombre, pais, correo, anio_fundacion FROM estudio";

    @Override
    public void insertar(Estudio e) throws PersistenciaException {
        String sql = "INSERT INTO estudio (codigo_estudio, nombre, pais, correo, anio_fundacion) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getCodigoEstudio());
            ps.setString(2, e.getNombre());
            ps.setString(3, e.getPais());
            ps.setString(4, e.getCorreo());
            ps.setInt(5, e.getAnioFundacion());
            verificarFilas(ps.executeUpdate());
        } catch (SQLException ex) {
            throw new PersistenciaException("No se pudo guardar el estudio " + e.getCodigoEstudio(), ex);
        }
    }

    @Override
    public List<Estudio> listarTodos() throws PersistenciaException {
        List<Estudio> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("No se pudo leer la lista de estudios.", ex);
        }
        return lista;
    }

    @Override
    public Estudio buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SELECT + " WHERE codigo_estudio = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("No se pudo buscar el estudio " + codigo, ex);
        }
    }

    @Override
    public void actualizar(Estudio e) throws PersistenciaException {
        String sql = "UPDATE estudio SET nombre = ?, pais = ?, correo = ?, anio_fundacion = ? "
                + "WHERE codigo_estudio = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getPais());
            ps.setString(3, e.getCorreo());
            ps.setInt(4, e.getAnioFundacion());
            ps.setString(5, e.getCodigoEstudio());
            verificarFilas(ps.executeUpdate());
        } catch (SQLException ex) {
            throw new PersistenciaException("No se pudo actualizar el estudio " + e.getCodigoEstudio(), ex);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM estudio WHERE codigo_estudio = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            verificarFilas(ps.executeUpdate());
        } catch (SQLException ex) {
            throw new PersistenciaException(
                    "No se pudo eliminar el estudio " + codigo + " (¿tiene productos asociados?).", ex);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM estudio WHERE codigo_estudio = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al consultar el estudio " + codigo, ex);
        }
    }

    @Override
    public boolean existeNombre(String nombre, String codigoExcluido) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM estudio WHERE nombre = ? AND codigo_estudio <> ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, codigoExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al consultar el nombre del estudio.", ex);
        }
    }

    private Estudio mapear(ResultSet rs) throws SQLException {
        return new Estudio(
                rs.getString("codigo_estudio"),
                rs.getString("nombre"),
                rs.getString("pais"),
                rs.getString("correo"),
                rs.getInt("anio_fundacion"));
    }

    private void verificarFilas(int filas) throws SQLException {
        if (filas != 1) {
            throw new SQLException("Se esperaba afectar 1 fila y se afectaron " + filas);
        }
    }
}