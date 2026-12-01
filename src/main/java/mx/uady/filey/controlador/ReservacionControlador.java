package mx.uady.filey.controlador;

import mx.uady.filey.dao.ReservacionDAO;
import mx.uady.filey.excepcion.DatoInvalidoException;
import mx.uady.filey.modelo.Reservacion;
import mx.uady.filey.vista.ConsolaVista;

import java.util.List;

public class ReservacionControlador {
    private final ReservacionDAO reservacionDAO;
    private final ConsolaVista vista;

    public ReservacionControlador(ReservacionDAO reservacionDAO, ConsolaVista vista) {
        this.reservacionDAO = reservacionDAO;
        this.vista = vista;
    }

    public ReservacionControlador(ReservacionDAO reservacionDAO) {
        this(reservacionDAO, new ConsolaVista());
    }

    private void validarReservacion(Reservacion r) {
        if (r == null) {
            throw new DatoInvalidoException("reservacion", "el objeto no puede ser nulo");
        }
        if (r.getId() <= 0) {
            throw new DatoInvalidoException("id", "debe ser mayor a 0");
        }
        if (r.getIdStand() <= 0) {
            throw new DatoInvalidoException("idStand", "debe ser mayor a 0");
        }
        if (r.getIdEditorial() <= 0) {
            throw new DatoInvalidoException("idEditorial", "debe ser mayor a 0");
        }
        if (r.getMontoPagado() < 0) {
            throw new DatoInvalidoException("montoPagado", "no puede ser negativo");
        }
        if (r.getFechaReserva() != null && r.getFechaVencimiento() != null
                && r.getFechaVencimiento().isBefore(r.getFechaReserva())) {
            throw new DatoInvalidoException("fechaVencimiento", "no puede ser anterior a la fecha de reserva");
        }
    }

    public boolean registrarReservacion(Reservacion r) {
        validarReservacion(r);
        boolean ok = reservacionDAO.insertar(r);
        vista.mostrarMensaje("Reservación #" + r.getId() + " registrada: " + ok);
        return ok;
    }

    public List<Reservacion> listarReservaciones() {
        List<Reservacion> reservas = reservacionDAO.obtenerTodos();
        vista.mostrarMensaje("Total de reservaciones: " + reservas.size());
        return reservas;
    }

    public Reservacion buscarReservacionPorId(int id) {
        if (id <= 0) {
            throw new DatoInvalidoException("id", "debe ser mayor a 0");
        }
        return reservacionDAO.obtenerPorId(id);
    }

    public boolean actualizarReservacion(Reservacion r) {
        validarReservacion(r);
        boolean ok = reservacionDAO.actualizar(r);
        vista.mostrarMensaje("Reservación #" + r.getId() + " actualizada: " + ok);
        return ok;
    }

    public boolean eliminarReservacion(int id) {
        if (id <= 0) {
            throw new DatoInvalidoException("id", "debe ser mayor a 0");
        }
        boolean ok = reservacionDAO.eliminar(id);
        vista.mostrarMensaje("Reservación #" + id + " eliminada: " + ok);
        return ok;
    }
}