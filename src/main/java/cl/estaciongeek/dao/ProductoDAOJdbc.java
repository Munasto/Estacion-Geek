package cl.estaciongeek.dao;

import cl.estaciongeek.excepciones.PersistenciaException;
import cl.estaciongeek.modelo.*;
import cl.estaciongeek.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOJdbc implements ProductoDAO {

    private static final String SELECT_BASE = """
            SELECT p.codigo, p.tipo, p.titulo, p.genero, p.anio_lanzamiento, p.precio_base,
                   p.tamanio_gb, p.estado,
                   e.codigo_estudio, e.nombre, e.pais, e.correo, e.anio_fundacion,
                   j.clasificacion, j.modo_juego,
                   d.tipo_contenido, d.horas_contenido,
                   a.porcentaje_avance, a.meses_lanzamiento
            FROM producto p
            JOIN estudio e ON e.codigo_estudio = p.codigo_estudio
            LEFT JOIN juego_completo j ON j.codigo = p.codigo
            LEFT JOIN expansion_dlc d ON d.codigo = p.codigo
            LEFT JOIN acceso_anticipado a ON a.codigo = p.codigo
            """;

    @Override
    public void insertar(ProductoDigital p) throws PersistenciaException {
        String sql = "INSERT INTO producto (codigo, tipo, titulo, genero, anio_lanzamiento, "
                + "precio_base, tamanio_gb, estado, codigo_estudio) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, p.getCodigo());
                ps.setString(2, p.getTipo().name());
                ps.setString(3, p.getTitulo());
                ps.setString(4, p.getGenero().getEtiqueta());
                ps.setInt(5, p.getAnioLanzamiento());
                ps.setDouble(6, p.getPrecioBase());
                ps.setDouble(7, p.getTamanioGb());
                ps.setString(8, p.getEstado().getEtiqueta());
                ps.setString(9, p.getEstudio().getCodigoEstudio());
                verificarFilas(ps.executeUpdate());
                insertarDetalle(con, p);
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("No se pudo guardar el producto " + p.getCodigo(), ex);
        }
    }

    @Override
    public List<ProductoDigital> listarTodos() throws PersistenciaException {
        List<ProductoDigital> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + " ORDER BY p.codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("No se pudo leer el catálogo de productos.", ex);
        }
        return lista;
    }

    @Override
    public ProductoDigital buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + " WHERE p.codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("No se pudo buscar el producto " + codigo, ex);
        }
    }

    @Override
    public void actualizar(ProductoDigital p) throws PersistenciaException {
        String sql = "UPDATE producto SET titulo = ?, genero = ?, anio_lanzamiento = ?, precio_base = ?, "
                + "tamanio_gb = ?, estado = ?, codigo_estudio = ? WHERE codigo = ?";
        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, p.getTitulo());
                ps.setString(2, p.getGenero().getEtiqueta());
                ps.setInt(3, p.getAnioLanzamiento());
                ps.setDouble(4, p.getPrecioBase());
                ps.setDouble(5, p.getTamanioGb());
                ps.setString(6, p.getEstado().getEtiqueta());
                ps.setString(7, p.getEstudio().getCodigoEstudio());
                ps.setString(8, p.getCodigo());
                verificarFilas(ps.executeUpdate());
                actualizarDetalle(con, p);
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("No se pudo actualizar el producto " + p.getCodigo(), ex);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        // El detalle se borra solo gracias al ON DELETE CASCADE de la base de datos
        String sql = "DELETE FROM producto WHERE codigo = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            verificarFilas(ps.executeUpdate());
        } catch (SQLException ex) {
            throw new PersistenciaException("No se pudo eliminar el producto " + codigo, ex);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM producto WHERE codigo = ?", codigo) > 0;
    }

    @Override
    public int contarPorEstudio(String codigoEstudio) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM producto WHERE codigo_estudio = ?", codigoEstudio);
    }

    @Override
    public int contarActivosPorTipo(TipoProducto tipo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM producto WHERE tipo = ? AND estado <> ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tipo.name());
            ps.setString(2, Estado.RETIRADO.getEtiqueta());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al contar productos por tipo.", ex);
        }
    }

    // ---------- métodos auxiliares privados ----------

    private int contar(String sql, String parametro) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al consultar la base de datos.", ex);
        }
    }

    private void insertarDetalle(Connection con, ProductoDigital p) throws SQLException {
        if (p instanceof JuegoCompleto j) {
            String sql = "INSERT INTO juego_completo (codigo, clasificacion, modo_juego) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, j.getCodigo());
                ps.setString(2, j.getClasificacion().getEtiqueta());
                ps.setString(3, j.getModoJuego().getEtiqueta());
                verificarFilas(ps.executeUpdate());
            }
        } else if (p instanceof ExpansionDLC d) {
            String sql = "INSERT INTO expansion_dlc (codigo, tipo_contenido, horas_contenido) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, d.getCodigo());
                ps.setString(2, d.getTipoContenido().getEtiqueta());
                ps.setInt(3, d.getHorasContenido());
                verificarFilas(ps.executeUpdate());
            }
        } else if (p instanceof AccesoAnticipado a) {
            String sql = "INSERT INTO acceso_anticipado (codigo, porcentaje_avance, meses_lanzamiento) "
                    + "VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, a.getCodigo());
                ps.setInt(2, a.getPorcentajeAvance());
                ps.setInt(3, a.getMesesLanzamiento());
                verificarFilas(ps.executeUpdate());
            }
        }
    }

    private void actualizarDetalle(Connection con, ProductoDigital p) throws SQLException {
        if (p instanceof JuegoCompleto j) {
            String sql = "UPDATE juego_completo SET clasificacion = ?, modo_juego = ? WHERE codigo = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, j.getClasificacion().getEtiqueta());
                ps.setString(2, j.getModoJuego().getEtiqueta());
                ps.setString(3, j.getCodigo());
                verificarFilas(ps.executeUpdate());
            }
        } else if (p instanceof ExpansionDLC d) {
            String sql = "UPDATE expansion_dlc SET tipo_contenido = ?, horas_contenido = ? WHERE codigo = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, d.getTipoContenido().getEtiqueta());
                ps.setInt(2, d.getHorasContenido());
                ps.setString(3, d.getCodigo());
                verificarFilas(ps.executeUpdate());
            }
        } else if (p instanceof AccesoAnticipado a) {
            String sql = "UPDATE acceso_anticipado SET porcentaje_avance = ?, meses_lanzamiento = ? "
                    + "WHERE codigo = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, a.getPorcentajeAvance());
                ps.setInt(2, a.getMesesLanzamiento());
                ps.setString(3, a.getCodigo());
                verificarFilas(ps.executeUpdate());
            }
        }
    }

    private ProductoDigital mapear(ResultSet rs) throws SQLException {
        Estudio estudio = new Estudio(
                rs.getString("codigo_estudio"),
                rs.getString("nombre"),
                rs.getString("pais"),
                rs.getString("correo"),
                rs.getInt("anio_fundacion"));

        TipoProducto tipo = TipoProducto.valueOf(rs.getString("tipo"));
        String codigo = rs.getString("codigo");
        String titulo = rs.getString("titulo");
        Genero genero = Genero.desdeEtiqueta(rs.getString("genero"));
        int anio = rs.getInt("anio_lanzamiento");
        double precio = rs.getDouble("precio_base");
        double tamanio = rs.getDouble("tamanio_gb");
        Estado estado = Estado.desdeEtiqueta(rs.getString("estado"));

        return switch (tipo) {
            case JUEGO -> new JuegoCompleto(codigo, titulo, genero, anio, precio, tamanio, estado, estudio,
                    ClasificacionEdad.desdeEtiqueta(rs.getString("clasificacion")),
                    ModoJuego.desdeEtiqueta(rs.getString("modo_juego")));
            case DLC -> new ExpansionDLC(codigo, titulo, genero, anio, precio, tamanio, estado, estudio,
                    TipoContenido.desdeEtiqueta(rs.getString("tipo_contenido")),
                    rs.getInt("horas_contenido"));
            case ACCESO_ANTICIPADO -> new AccesoAnticipado(codigo, titulo, genero, anio, precio, tamanio,
                    estado, estudio,
                    rs.getInt("porcentaje_avance"),
                    rs.getInt("meses_lanzamiento"));
        };
    }

    private void verificarFilas(int filas) throws SQLException {
        if (filas != 1) {
            throw new SQLException("Se esperaba afectar 1 fila y se afectaron " + filas);
        }
    }
}