package mx.uady.filey.excepcion;

public class DatoInvalidoException extends RuntimeException {
    private final String campo;

    public DatoInvalidoException(String campo, String motivo) {
        super("Dato inválido en '" + campo + "': " + motivo);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}