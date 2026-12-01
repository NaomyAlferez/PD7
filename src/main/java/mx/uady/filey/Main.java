package mx.uady.filey;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import mx.uady.filey.controlador.ReservacionControlador;
import mx.uady.filey.dao.ReservacionDAO;
import mx.uady.filey.modelo.Editorial;
import mx.uady.filey.modelo.Pago;
import mx.uady.filey.modelo.Reservacion;

public class Main {
    public static void main(String[] args) {
        List<Editorial> editoriales = List.of(
                new Editorial(1, "Editorial Peninsular", "peninsular@mail.com", "9991112233"),
                new Editorial(2, "Letras del Mayab", "mayab@mail.com", "9994445566")
        );

        Map<Integer, Double> preciosStand = Map.of(
                10, 1000.0,
                11, 2000.0,
                12, 1500.0
        );

        List<Reservacion> reservasPrueba = List.of(
                new Reservacion(101, 10, 1, LocalDate.now().minusDays(10), LocalDate.now().plusDays(5), 1000.0, false),
                new Reservacion(102, 11, 1, LocalDate.now().minusDays(5), LocalDate.now().minusDays(1), 800.0, false),
                new Reservacion(103, 12, 2, LocalDate.now().minusDays(3), LocalDate.now().plusDays(3), 500.0, false)
        );

        List<Pago> pagosPrueba = List.of(
                new Pago(1, 101, 1000.0, LocalDate.now().minusDays(8), "Transferencia"),
                new Pago(2, 102, 800.0, LocalDate.now().minusDays(4), "Efectivo"),
                new Pago(3, 103, 500.0, LocalDate.now().minusDays(2), "Tarjeta")
        );

        ReservacionControlador ctrlPD7 = new ReservacionControlador(new ReservacionDAO());
        ctrlPD7.mostrarEditorialesCompletadas(editoriales, reservasPrueba, pagosPrueba, preciosStand);
        ctrlPD7.mostrarSaldosPorEditorial(editoriales, reservasPrueba, pagosPrueba, preciosStand);
    }
}