package mx.uady.filey.modelo;

import java.time.LocalDate;

public class Pago {
    private int id;
    private int idReservacion;
    private double monto;
    private LocalDate fechaPago;
    private String metodoPago;

    public Pago(int id, int idReservacion, double monto, LocalDate fechaPago, String metodoPago) {
        this.id = id;
        this.idReservacion = idReservacion;
        this.monto = monto;
        this.fechaPago = fechaPago;
        this.metodoPago = metodoPago;
    }

    public int getId() {
        return id;
    }

    public int getIdReservacion() {
        return idReservacion;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDate fechaPago) {
        this.fechaPago = fechaPago;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    @Override
    public String toString() {
        return String.format("Pago #%d | Reserva #%d | Monto: $%.2f | Fecha: %s | Método: %s",
                id, idReservacion, monto, fechaPago, metodoPago);
    }
}