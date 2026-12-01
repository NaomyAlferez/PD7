package mx.uady.filey.controlador;

import mx.uady.filey.dao.EditorialDAO;
import mx.uady.filey.excepcion.DatoInvalidoException;
import mx.uady.filey.modelo.Editorial;
import mx.uady.filey.vista.ConsolaVista;

import java.util.List;

public class EditorialControlador {
    private final EditorialDAO editorialDAO;
    private final ConsolaVista vista;

    public EditorialControlador(EditorialDAO editorialDAO, ConsolaVista vista) {
        this.editorialDAO = editorialDAO;
        this.vista = vista;
    }

    public EditorialControlador(EditorialDAO editorialDAO) {
        this(editorialDAO, new ConsolaVista());
    }

    private void validarEditorial(Editorial editorial) {
        if (editorial == null) {
            throw new DatoInvalidoException("editorial", "el objeto no puede ser nulo");
        }
        if (editorial.getId() <= 0) {
            throw new DatoInvalidoException("id", "debe ser mayor a 0");
        }
        if (editorial.getNombre() == null || editorial.getNombre().trim().isEmpty()) {
            throw new DatoInvalidoException("nombre", "no puede estar vacío");
        }
        if (editorial.getCorreo() == null || !editorial.getCorreo().contains("@")) {
            throw new DatoInvalidoException("correo", "debe ser un correo válido");
        }
    }

    public boolean registrarEditorial(Editorial editorial) {
        validarEditorial(editorial);
        boolean ok = editorialDAO.insertar(editorial);
        vista.mostrarMensaje("Editorial #" + editorial.getId() + " registrada: " + ok);
        return ok;
    }

    public List<Editorial> listarEditoriales() {
        List<Editorial> editoriales = editorialDAO.obtenerTodos();
        vista.mostrarMensaje("Total de editoriales: " + editoriales.size());
        return editoriales;
    }

    public Editorial buscarEditorialPorId(int id) {
        if (id <= 0) {
            throw new DatoInvalidoException("id", "debe ser mayor a 0");
        }
        return editorialDAO.obtenerPorId(id);
    }

    public boolean actualizarEditorial(Editorial editorial) {
        validarEditorial(editorial);
        boolean ok = editorialDAO.actualizar(editorial);
        vista.mostrarMensaje("Editorial #" + editorial.getId() + " actualizada: " + ok);
        return ok;
    }

    public boolean eliminarEditorial(int id) {
        if (id <= 0) {
            throw new DatoInvalidoException("id", "debe ser mayor a 0");
        }
        boolean ok = editorialDAO.eliminar(id);
        vista.mostrarMensaje("Editorial #" + id + " eliminada: " + ok);
        return ok;
    }
}