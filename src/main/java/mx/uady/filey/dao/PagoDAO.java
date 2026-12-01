package mx.uady.filey.dao;

import mx.uady.filey.config.ConexionBD;
import mx.uady.filey.excepcion.AccesoDatosException;
import mx.uady.filey.excepcion.EntidadNoEncontradaException;
import mx.uady.filey.modelo.Pago;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PagoDAO {

    // CREATE
    public boolean insertar(Pago p) {
        String sql = "INSERT INTO Pagos (id, id_reservacion, monto, fecha_pago, metodo_pago) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, p.getId());
            stmt.setInt(2, p.getIdReservacion());
            stmt.setDouble(3, p.getMonto());
            stmt.setDate(4, Date.valueOf(p.getFechaPago()));
            stmt.setString(5, p.getMetodoPago());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AccesoDatosException("PagoDAO.insertar", e.getMessage(), e);
        }
    }

    // READ (Todos)
    public List<Pago> obtenerTodos() {
        List<Pago> lista = new ArrayList<>();
        String sql = "SELECT id, id_reservacion, monto, fecha_pago, metodo_pago FROM Pagos";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPago(rs));
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("PagoDAO.obtenerTodos", e.getMessage(), e);
        }
        return lista;
    }

    // READ (Por ID)
    public Pago obtenerPorId(int id) {
        String sql = "SELECT id, id_reservacion, monto, fecha_pago, metodo_pago FROM Pagos WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearPago(rs);
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("PagoDAO.obtenerPorId", e.getMessage(), e);
        }
        throw new EntidadNoEncontradaException("Pago", id);
    }

    // READ (Por mes específico)
    public List<Pago> obtenerPorMes(int anio, int mes) {
        List<Pago> lista = new ArrayList<>();
        String sql = "SELECT id, id_reservacion, monto, fecha_pago, metodo_pago " +
                     "FROM Pagos WHERE YEAR(fecha_pago) = ? AND MONTH(fecha_pago) = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, anio);
            stmt.setInt(2, mes);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPago(rs));
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("PagoDAO.obtenerPorMes", e.getMessage(), e);
        }
        return lista;
    }

    // READ (Por reservación de una editorial en específico)
    public List<Pago> obtenerPorReservacionYEditorial(int idReservacion, int idEditorial) {
        List<Pago> lista = new ArrayList<>();
        String sql = "SELECT p.id, p.id_reservacion, p.monto, p.fecha_pago, p.metodo_pago " +
                     "FROM Pagos p " +
                     "INNER JOIN Reservacion r ON p.id_reservacion = r.id " +
                     "WHERE p.id_reservacion = ? AND r.id_editorial = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idReservacion);
            stmt.setInt(2, idEditorial);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPago(rs));
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("PagoDAO.obtenerPorReservacionYEditorial", e.getMessage(), e);
        }
        return lista;
    }

    // UPDATE
    public boolean actualizar(Pago p) {
        String sql = "UPDATE Pagos SET id_reservacion = ?, monto = ?, fecha_pago = ?, metodo_pago = ? WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, p.getIdReservacion());
            stmt.setDouble(2, p.getMonto());
            stmt.setDate(3, Date.valueOf(p.getFechaPago()));
            stmt.setString(4, p.getMetodoPago());
            stmt.setInt(5, p.getId());
            int filas = stmt.executeUpdate();
            if (filas == 0) {
                throw new EntidadNoEncontradaException("Pago", p.getId());
            }
            return true;
        } catch (SQLException e) {
            throw new AccesoDatosException("PagoDAO.actualizar", e.getMessage(), e);
        }
    }

    // DELETE
    public boolean eliminar(int id) {
        String sql = "DELETE FROM Pagos WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int filas = stmt.executeUpdate();
            if (filas == 0) {
                throw new EntidadNoEncontradaException("Pago", id);
            }
            return true;
        } catch (SQLException e) {
            throw new AccesoDatosException("PagoDAO.eliminar", e.getMessage(), e);
        }
    }

    private Pago mapearPago(ResultSet rs) throws SQLException {
        Date fPago = rs.getDate("fecha_pago");
        return new Pago(
                rs.getInt("id"),
                rs.getInt("id_reservacion"),
                rs.getDouble("monto"),
                fPago != null ? fPago.toLocalDate() : null,
                rs.getString("metodo_pago")
        );
    }
}