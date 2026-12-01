package mx.uady.filey;

import mx.uady.filey.config.ConexionBD;
import mx.uady.filey.config.ConfiguracionSistema;
import mx.uady.filey.controlador.EditorialControlador;
import mx.uady.filey.controlador.PagoControlador;
import mx.uady.filey.controlador.ReservacionControlador;
import mx.uady.filey.controlador.StandControlador;
import mx.uady.filey.dao.EditorialDAO;
import mx.uady.filey.dao.PagoDAO;
import mx.uady.filey.dao.ReservacionDAO;
import mx.uady.filey.dao.StandDAO;
import mx.uady.filey.excepcion.AccesoDatosException;
import mx.uady.filey.excepcion.DatoInvalidoException;
import mx.uady.filey.excepcion.EntidadNoEncontradaException;
import mx.uady.filey.modelo.Editorial;
import mx.uady.filey.modelo.EstadoStand;
import mx.uady.filey.modelo.Pago;
import mx.uady.filey.modelo.Reservacion;
import mx.uady.filey.modelo.Stand;
import mx.uady.filey.servicio.ServicioNotificaciones;
import mx.uady.filey.vista.ConsolaVista;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        ConfiguracionSistema config = new ConfiguracionSistema();
        ConsolaVista vista = new ConsolaVista();

        // 0. Verificar conexión a la base de datos
        try (Connection conn = ConexionBD.obtenerConexion()) {
            System.out.println("Conexión a BD establecida correctamente: " + !conn.isClosed());
        } catch (SQLException e) {
            throw new AccesoDatosException("Main.verificarConexion", e.getMessage(), e);
        }

        // 1. Instanciar DAOs por entidad
        StandDAO standDAO = new StandDAO();
        EditorialDAO editorialDAO = new EditorialDAO();
        ReservacionDAO reservacionDAO = new ReservacionDAO();
        PagoDAO pagoDAO = new PagoDAO();

        // 2. Instanciar un Controlador por entidad
        StandControlador standCtrl = new StandControlador(standDAO, vista);
        EditorialControlador editorialCtrl = new EditorialControlador(editorialDAO, vista);
        ReservacionControlador reservacionCtrl = new ReservacionControlador(reservacionDAO, vista);
        PagoControlador pagoCtrl = new PagoControlador(pagoDAO, reservacionDAO, standDAO, editorialDAO, vista);

        System.out.println("==================================================================");
        System.out.println("     SISTEMA ADMINISTRATIVO DE STANDS - FILEY (PD6 - MVC+DAO)   ");
        System.out.println("==================================================================");

        // --- DEMOSTRACIÓN DE LECTURA INICIAL (READ) ---
        standCtrl.listarStands();
        editorialCtrl.listarEditoriales();
        reservacionCtrl.listarReservaciones();
        List<Pago> pagosIniciales = pagoCtrl.listarPagos();
        System.out.println("-> Total de pagos registrados: " + pagosIniciales.size());

        // --- CONSULTAS ESPECÍFICAS DE PAGOS ---
        System.out.println("\n--- CONSULTAS DE PAGOS (POR MES Y POR RESERVACIÓN/EDITORIAL) ---");
        List<Pago> pagosNov2026 = pagoCtrl.listarPagosPorMes(2026, 11);
        System.out.println("Pagos en 2026-11 (" + pagosNov2026.size() + "):");
        for (Pago p : pagosNov2026) {
            System.out.println("  * " + p);
        }

        List<Pago> pagosReserva1Editorial1 = pagoCtrl.listarPagosPorReservacionYEditorial(1, 1);
        System.out.println("Pagos de Reserva #1 y Editorial #1 (" + pagosReserva1Editorial1.size() + "):");
        for (Pago p : pagosReserva1Editorial1) {
            System.out.println("  * " + p);
        }

        // --- DEMOSTRACIÓN DE CREACIÓN, ACTUALIZACIÓN Y BORRADO (C-U-D) ---
        System.out.println("\n--- EJECUTANDO OPERACIONES CRUD POR ENTIDAD ---");

        // CREATE
        Stand nuevoStand = new Stand(105, 10.0, 15000.0, EstadoStand.DISPONIBLE);
        standCtrl.registrarStand(nuevoStand);

        Editorial nuevaEditorial = new Editorial(4, "Editorial Sexto Piso", "contacto@sextopiso.mx", "9994445566");
        editorialCtrl.registrarEditorial(nuevaEditorial);

        Reservacion nuevaReserva = new Reservacion(3, 105, 4, LocalDate.now(), LocalDate.now().plusDays(5), 5000.0, true);
        reservacionCtrl.registrarReservacion(nuevaReserva);

        Pago nuevoPago = new Pago(4, 3, 2500.0, LocalDate.now(), "Transferencia");
        pagoCtrl.registrarPago(nuevoPago);

        // UPDATE
        nuevoStand.setEstado(EstadoStand.RESERVADO);
        standCtrl.actualizarStand(nuevoStand);

        nuevaReserva.setMontoPagado(10000.0);
        reservacionCtrl.actualizarReservacion(nuevaReserva);

        nuevoPago.setMonto(3000.0);
        nuevoPago.setMetodoPago("Tarjeta");
        pagoCtrl.actualizarPago(nuevoPago);

        // PRUEBA CONTROLADA DE EXCEPCIÓN PERSONALIZADA
        try {
            Pago pagoInvalido = new Pago(99, 1, -500.0, LocalDate.now(), "Efectivo");
            pagoCtrl.registrarPago(pagoInvalido);
        } catch (DatoInvalidoException | EntidadNoEncontradaException ex) {
            System.out.println("Excepción controlada correctamente: " + ex.getMessage());
        }

        // DELETE (Primero pago, luego reserva, luego stand y editorial)
        pagoCtrl.eliminarPago(4);
        reservacionCtrl.eliminarReservacion(3);
        standCtrl.eliminarStand(105);
        editorialCtrl.eliminarEditorial(4);

        // --- VERIFICACIÓN FINAL Y NOTIFICACIONES ---
        System.out.println("\n--- ESTADO FINAL DE LAS TABLAS TRAS EL CRUD ---");
        List<Stand> standsFinales = standCtrl.listarStands();
        List<Editorial> editorialesFinales = editorialCtrl.listarEditoriales();
        List<Reservacion> reservasFinales = reservacionCtrl.listarReservaciones();
        List<Pago> pagosFinales = pagoCtrl.listarPagos();
        System.out.println("-> Total de pagos finales: " + pagosFinales.size());

        ServicioNotificaciones servicioNotificaciones = new ServicioNotificaciones(config);
        vista.mostrarNotificaciones(
                servicioNotificaciones.generarAlertas(reservasFinales, standsFinales, editorialesFinales)
        );
    }
}