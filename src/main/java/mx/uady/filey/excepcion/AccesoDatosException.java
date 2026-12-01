package mx.uady.filey.excepcion;

public class AccesoDatosException extends RuntimeException {
    private final String operacion;

    public AccesoDatosException(String operacion, String detalle, Throwable causa) {
        super("Error de acceso a datos en [" + operacion + "]: " + detalle, causa);
        this.operacion = operacion;
    }

    public String getOperacion() {
        return operacion;
    }
}