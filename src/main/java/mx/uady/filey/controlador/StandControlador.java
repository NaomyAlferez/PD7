package mx.uady.filey.controlador;

import mx.uady.filey.dao.StandDAO;
import mx.uady.filey.excepcion.DatoInvalidoException;
import mx.uady.filey.modelo.Stand;
import mx.uady.filey.vista.ConsolaVista;

import java.util.List;

public class StandControlador {
    private final StandDAO standDAO;
    private final ConsolaVista vista;

    public StandControlador(StandDAO standDAO, ConsolaVista vista) {
        this.standDAO = standDAO;
        this.vista = vista;
    }

    public StandControlador(StandDAO standDAO) {
        this(standDAO, new ConsolaVista());
    }

    private void validarStand(Stand stand) {
        if (stand == null) {
            throw new DatoInvalidoException("stand", "el objeto no puede ser nulo");
        }
        if (stand.getId() <= 0) {
            throw new DatoInvalidoException("id", "debe ser mayor a 0");
        }
        if (stand.getMetrosCuadrados() <= 0) {
            throw new DatoInvalidoException("metrosCuadrados", "debe ser mayor a 0");
        }
        if (stand.getPrecio() <= 0) {
            throw new DatoInvalidoException("precio", "debe ser mayor a 0");
        }
        if (stand.getEstado() == null) {
            throw new DatoInvalidoException("estado", "no puede ser nulo");
        }
    }

    public boolean registrarStand(Stand stand) {
        validarStand(stand);
        boolean ok = standDAO.insertar(stand);
        vista.mostrarMensaje("Stand #" + stand.getId() + " registrado: " + ok);
        return ok;
    }

    public List<Stand> listarStands() {
        List<Stand> stands = standDAO.obtenerTodos();
        vista.mostrarMensaje("Total de stands: " + stands.size());
        return stands;
    }

    public Stand buscarStandPorId(int id) {
        if (id <= 0) {
            throw new DatoInvalidoException("id", "debe ser mayor a 0");
        }
        return standDAO.obtenerPorId(id);
    }

    public boolean actualizarStand(Stand stand) {
        validarStand(stand);
        boolean ok = standDAO.actualizar(stand);
        vista.mostrarMensaje("Stand #" + stand.getId() + " actualizado: " + ok);
        return ok;
    }

    public boolean eliminarStand(int id) {
        if (id <= 0) {
            throw new DatoInvalidoException("id", "debe ser mayor a 0");
        }
        boolean ok = standDAO.eliminar(id);
        vista.mostrarMensaje("Stand #" + id + " eliminado: " + ok);
        return ok;
    }
}