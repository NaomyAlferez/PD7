package mx.uady.filey.excepcion;

public class EntidadNoEncontradaException extends RuntimeException {
    private final String entidad;
    private final int id;

    public EntidadNoEncontradaException(String entidad, int id) {
        super("No se encontró " + entidad + " con ID: " + id);
        this.entidad = entidad;
        this.id = id;
    }

    public String getEntidad() {
        return entidad;
    }

    public int getId() {
        return id;
    }
}