package mx.uady.filey.controlador;

import mx.uady.filey.dao.EditorialDAO;
import mx.uady.filey.dao.PagoDAO;
import mx.uady.filey.dao.ReservacionDAO;
import mx.uady.filey.dao.StandDAO;
import mx.uady.filey.excepcion.DatoInvalidoException;
import mx.uady.filey.modelo.Pago;
import mx.uady.filey.modelo.Reservacion;
import mx.uady.filey.modelo.Stand;
import mx.uady.filey.vista.ConsolaVista;

import java.util.List;

public class PagoControlador {
    private final PagoDAO pagoDAO;
    private final ReservacionDAO reservacionDAO;
    private final StandDAO standDAO;
    private final EditorialDAO editorialDAO;
    private final ConsolaVista vista;

    public PagoControlador(PagoDAO pagoDAO, ReservacionDAO reservacionDAO,
                           StandDAO standDAO, EditorialDAO editorialDAO, ConsolaVista vista) {
        this.pagoDAO = pagoDAO;
        this.reservacionDAO = reservacionDAO;
        this.standDAO = standDAO;
        this.editorialDAO = editorialDAO;
        this.vista = vista;
    }

    public boolean registrarPago(Pago pago) {
        validarDatosBasicos(pago);

        // Verificar que la reservación exista (lanza EntidadNoEncontradaException si no existe)
        Reservacion reserva = reservacionDAO.obtenerPorId(pago.getIdReservacion());
        Stand stand = standDAO.obtenerPorId(reserva.getIdStand());

        // Validar que el pago no sea posterior a la fecha límite de la reservación
        if (pago.getFechaPago().isAfter(reserva.getFechaVencimiento())) {
            throw new DatoInvalidoException("fechaPago",
                    "El pago excede la fecha límite de la reservación (" + reserva.getFechaVencimiento() + ").");
        }

        // Calcular costo total de la reservación (con 10% descuento si aplica pronto pago)
        double costoTotal = reserva.isAplicaProntoPago()
                ? stand.getPrecio() * 0.90
                : stand.getPrecio();

        double nuevoTotalPagado = reserva.getMontoPagado() + pago.getMonto();
        if (nuevoTotalPagado > costoTotal + 0.01) {
            throw new DatoInvalidoException("monto",
                    String.format("El abono excede el saldo pendiente. Costo total: $%.2f | Pagado: $%.2f",
                            costoTotal, reserva.getMontoPagado()));
        }

        boolean insertado = pagoDAO.insertar(pago);
        if (insertado) {
            reserva.setMontoPagado(nuevoTotalPagado);
            reservacionDAO.actualizar(reserva);
            vista.mostrarMensaje("Pago #" + pago.getId() + " registrado correctamente. Nuevo saldo pagado: $"
                    + String.format("%.2f", nuevoTotalPagado));
        }
        return insertado;
    }

    public List<Pago> listarPagos() {
        return pagoDAO.obtenerTodos();
    }

    public Pago buscarPagoPorId(int id) {
        if (id <= 0) {
            throw new DatoInvalidoException("id", "El ID del pago debe ser mayor a 0.");
        }
        return pagoDAO.obtenerPorId(id);
    }

    public List<Pago> listarPagosPorMes(int anio, int mes) {
        if (anio <= 0) {
            throw new DatoInvalidoException("anio", "El año debe ser válido.");
        }
        if (mes < 1 || mes > 12) {
            throw new DatoInvalidoException("mes", "El mes debe estar entre 1 y 12.");
        }
        return pagoDAO.obtenerPorMes(anio, mes);
    }

    public List<Pago> listarPagosPorReservacionYEditorial(int idReservacion, int idEditorial) {
        if (idReservacion <= 0 || idEditorial <= 0) {
            throw new DatoInvalidoException("idReservacion/idEditorial", "Los IDs deben ser mayores a 0.");
        }
        // Verificar que ambas entidades existan en BD
        Reservacion reserva = reservacionDAO.obtenerPorId(idReservacion);
        editorialDAO.obtenerPorId(idEditorial);
        if (reserva.getIdEditorial() != idEditorial) {
            throw new DatoInvalidoException("idEditorial",
                    "La reservación #" + idReservacion + " no pertenece a la editorial #" + idEditorial + ".");
        }
        return pagoDAO.obtenerPorReservacionYEditorial(idReservacion, idEditorial);
    }

    public boolean actualizarPago(Pago pago) {
        validarDatosBasicos(pago);
        Pago anterior = pagoDAO.obtenerPorId(pago.getId());
        Reservacion reserva = reservacionDAO.obtenerPorId(pago.getIdReservacion());
        Stand stand = standDAO.obtenerPorId(reserva.getIdStand());

        if (pago.getFechaPago().isAfter(reserva.getFechaVencimiento())) {
            throw new DatoInvalidoException("fechaPago",
                    "La fecha de pago no puede ser posterior al vencimiento (" + reserva.getFechaVencimiento() + ").");
        }

        double costoTotal = reserva.isAplicaProntoPago() ? stand.getPrecio() * 0.90 : stand.getPrecio();
        double nuevoTotalPagado = reserva.getMontoPagado() - anterior.getMonto() + pago.getMonto();
        if (nuevoTotalPagado > costoTotal + 0.01) {
            throw new DatoInvalidoException("monto", "El monto actualizado excede el costo total de la reservación.");
        }

        boolean actualizado = pagoDAO.actualizar(pago);
        if (actualizado) {
            reserva.setMontoPagado(nuevoTotalPagado);
            reservacionDAO.actualizar(reserva);
        }
        return actualizado;
    }

    public boolean eliminarPago(int id) {
        if (id <= 0) {
            throw new DatoInvalidoException("id", "El ID del pago debe ser mayor a 0.");
        }
        Pago pago = pagoDAO.obtenerPorId(id);
        Reservacion reserva = reservacionDAO.obtenerPorId(pago.getIdReservacion());

        boolean eliminado = pagoDAO.eliminar(id);
        if (eliminado) {
            double nuevoMonto = Math.max(0.0, reserva.getMontoPagado() - pago.getMonto());
            reserva.setMontoPagado(nuevoMonto);
            reservacionDAO.actualizar(reserva);
        }
        return eliminado;
    }

    private void validarDatosBasicos(Pago pago) {
        if (pago == null) {
            throw new DatoInvalidoException("pago", "El objeto Pago no puede ser nulo.");
        }
        if (pago.getId() <= 0) {
            throw new DatoInvalidoException("id", "El ID del pago debe ser mayor a 0.");
        }
        if (pago.getIdReservacion() <= 0) {
            throw new DatoInvalidoException("idReservacion", "El ID de la reservación debe ser mayor a 0.");
        }
        if (pago.getMonto() <= 0) {
            throw new DatoInvalidoException("monto", "El monto del abono debe ser mayor a 0.");
        }
        if (pago.getFechaPago() == null) {
            throw new DatoInvalidoException("fechaPago", "La fecha de pago es obligatoria.");
        }
        if (pago.getMetodoPago() == null || pago.getMetodoPago().trim().isEmpty()) {
            throw new DatoInvalidoException("metodoPago", "El método de pago es obligatorio.");
        }
    }
}