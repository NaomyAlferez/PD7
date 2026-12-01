package mx.uady.filey.controlador;

import java.util.List;
import java.util.Map;
import mx.uady.filey.dao.ReservacionDAO;
import mx.uady.filey.excepcion.DatoInvalidoException;
import mx.uady.filey.modelo.Editorial;
import mx.uady.filey.modelo.Pago;
import mx.uady.filey.modelo.Reservacion;
import mx.uady.filey.vista.ConsolaVista;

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

    public double calcularTotalReservacion(Reservacion r, double precioStand) {
        if (r.isAplicaProntoPago()) {
            return precioStand * 0.90;
        }
        return precioStand;
    }

    public double obtenerTotalPagado(Reservacion r, List<Pago> pagos) {
        double suma = 0.0;
        if (pagos != null) {
            for (Pago p : pagos) {
                if (p.getIdReservacion() == r.getId()) {
                    suma += p.getMonto();
                }
            }
        }
        return suma > 0 ? suma : r.getMontoPagado();
    }

    public void mostrarEditorialesCompletadas(
            List<Editorial> editoriales,
            List<Reservacion> reservaciones,
            List<Pago> pagos,
            Map<Integer, Double> preciosStand) {

        System.out.println("=== EDITORIALES QUE COMPLETARON SU RESERVACION ===");
        boolean encontroAlguna = false;

        for (Reservacion r : reservaciones) {
            double precioStand = preciosStand.getOrDefault(r.getIdStand(), 0.0);
            double total = calcularTotalReservacion(r, precioStand);
            double pagado = obtenerTotalPagado(r, pagos);

            if (total > 0 && pagado >= total) {
                encontroAlguna = true;
                String nombreEditorial = buscarNombreEditorial(editoriales, r.getIdEditorial());
                System.out.printf("- Editorial: %s (ID %d) | Reservacion #%d saldada | Vence: %s | Pagado: $%.2f / Total: $%.2f%n",
                        nombreEditorial, r.getIdEditorial(), r.getId(), r.getFechaVencimiento(), pagado, total);
            }
        }

        if (!encontroAlguna) {
            System.out.println("No hay reservaciones saldadas en los datos actuales.");
            System.out.println("Camino: Editorial -> Reservacion -> Pago/Stand; se compara pagado >= total para filtrar las saldadas.");
        }
    }

    public void mostrarSaldosPorEditorial(
            List<Editorial> editoriales,
            List<Reservacion> reservaciones,
            List<Pago> pagos,
            Map<Integer, Double> preciosStand) {

        System.out.println("=== SALDO POR RESERVACION / EDITORIAL ===");
        for (Reservacion r : reservaciones) {
            double precioStand = preciosStand.getOrDefault(r.getIdStand(), 0.0);
            double total = calcularTotalReservacion(r, precioStand);
            double pagado = obtenerTotalPagado(r, pagos);
            double saldo = Math.max(0.0, total - pagado);
            String nombreEditorial = buscarNombreEditorial(editoriales, r.getIdEditorial());

            System.out.printf("- Editorial: %s | Reserva #%d | Limite: %s | Total: $%.2f | Pagado: $%.2f | Saldo pendiente: $%.2f%n",
                    nombreEditorial, r.getId(), r.getFechaVencimiento(), total, pagado, saldo);
        }
    }

    private String buscarNombreEditorial(List<Editorial> editoriales, int idEditorial) {
        for (Editorial e : editoriales) {
            if (e.getId() == idEditorial) {
                return e.getNombre();
            }
        }
        return "Editorial #" + idEditorial;
    }
}