package mx.uady.filey.dao;

import mx.uady.filey.config.ConexionBD;
import mx.uady.filey.excepcion.AccesoDatosException;
import mx.uady.filey.excepcion.EntidadNoEncontradaException;
import mx.uady.filey.modelo.Reservacion;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReservacionDAO {

    // CREATE
    public boolean insertar(Reservacion r) {
        String sql = "INSERT INTO Reservacion (id, id_stand, id_editorial, fecha_reserva, fecha_vencimiento, monto_pagado, aplica_pronto_pago) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, r.getId());
            stmt.setInt(2, r.getIdStand());
            stmt.setInt(3, r.getIdEditorial());
            stmt.setDate(4, Date.valueOf(r.getFechaReserva()));
            stmt.setDate(5, Date.valueOf(r.getFechaVencimiento()));
            stmt.setDouble(6, r.getMontoPagado());
            stmt.setBoolean(7, r.isAplicaProntoPago());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AccesoDatosException("ReservacionDAO.insertar", e.getMessage(), e);
        }
    }

    // READ (Todos)
    public List<Reservacion> obtenerTodos() {
        List<Reservacion> lista = new ArrayList<>();
        String sql = "SELECT id, id_stand, id_editorial, fecha_reserva, fecha_vencimiento, monto_pagado, aplica_pronto_pago FROM Reservacion";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Date fReserva = rs.getDate("fecha_reserva");
                Date fVenc = rs.getDate("fecha_vencimiento");
                lista.add(new Reservacion(
                        rs.getInt("id"),
                        rs.getInt("id_stand"),
                        rs.getInt("id_editorial"),
                        fReserva != null ? fReserva.toLocalDate() : null,
                        fVenc != null ? fVenc.toLocalDate() : null,
                        rs.getDouble("monto_pagado"),
                        rs.getBoolean("aplica_pronto_pago")
                ));
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("ReservacionDAO.obtenerTodos", e.getMessage(), e);
        }
        return lista;
    }

    // READ (Por ID)
    public Reservacion obtenerPorId(int id) {
        String sql = "SELECT id, id_stand, id_editorial, fecha_reserva, fecha_vencimiento, monto_pagado, aplica_pronto_pago FROM Reservacion WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Date fReserva = rs.getDate("fecha_reserva");
                    Date fVenc = rs.getDate("fecha_vencimiento");
                    return new Reservacion(
                            rs.getInt("id"),
                            rs.getInt("id_stand"),
                            rs.getInt("id_editorial"),
                            fReserva != null ? fReserva.toLocalDate() : null,
                            fVenc != null ? fVenc.toLocalDate() : null,
                            rs.getDouble("monto_pagado"),
                            rs.getBoolean("aplica_pronto_pago")
                    );
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("ReservacionDAO.obtenerPorId", e.getMessage(), e);
        }
        throw new EntidadNoEncontradaException("Reservacion", id);
    }

    // UPDATE
    public boolean actualizar(Reservacion r) {
        String sql = "UPDATE Reservacion SET id_stand = ?, id_editorial = ?, fecha_reserva = ?, fecha_vencimiento = ?, monto_pagado = ?, aplica_pronto_pago = ? WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, r.getIdStand());
            stmt.setInt(2, r.getIdEditorial());
            stmt.setDate(3, Date.valueOf(r.getFechaReserva()));
            stmt.setDate(4, Date.valueOf(r.getFechaVencimiento()));
            stmt.setDouble(5, r.getMontoPagado());
            stmt.setBoolean(6, r.isAplicaProntoPago());
            stmt.setInt(7, r.getId());
            int filas = stmt.executeUpdate();
            if (filas == 0) {
                throw new EntidadNoEncontradaException("Reservacion", r.getId());
            }
            return true;
        } catch (SQLException e) {
            throw new AccesoDatosException("ReservacionDAO.actualizar", e.getMessage(), e);
        }
    }

    // DELETE
    public boolean eliminar(int id) {
        String sql = "DELETE FROM Reservacion WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int filas = stmt.executeUpdate();
            if (filas == 0) {
                throw new EntidadNoEncontradaException("Reservacion", id);
            }
            return true;
        } catch (SQLException e) {
            throw new AccesoDatosException("ReservacionDAO.eliminar", e.getMessage(), e);
        }
    }
}