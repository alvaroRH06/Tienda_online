package empleado;

import java.awt.*;
import java.awt.event.*;

import productos.Categoria;
import sistema.Sistema;

/**
 * Controla el diálogo para crear categorías nuevas.
 * Coordina la vista con la lógica del sistema.
 */
public class ControladorNuevaCategoria implements ActionListener {

    private final DialogNuevaCategoria vista;
    private final Sistema sistema;

    /**
     * Inicializa el diálogo, carga categorías y muestra la ventana.
     */
    public ControladorNuevaCategoria(Window owner, Sistema sistema) {
        this.sistema = sistema;
        this.vista = new DialogNuevaCategoria(owner);
        vista.cargarCategorias(sistema.getCategorias());
        vista.setControlador(this);
        vista.setVisible(true);
    }

    /**
     * Maneja los eventos de crear o cancelar desde el diálogo.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
        case DialogNuevaCategoria.CMD_CREAR:
            crearCategoria();
            break;
        case DialogNuevaCategoria.CMD_CANCELAR:
            vista.cerrar();
            break;
        default:
            break;
        }
    }

    /**
     * Valida y crea una nueva categoría, con posible categoría padre.
     */
    private void crearCategoria() {
        String nombre = vista.getNombreCategoria();
        if (nombre.isEmpty()) {
            vista.mostrarError("El nombre de la categoría no puede estar vacío.");
            return;
        }

        Categoria nueva = sistema.crearCategoria(nombre, "");
        if (nueva == null) {
            vista.mostrarError("Ya existe una categoría con ese nombre.");
            return;
        }

        // Asignar jerarquía si el usuario eligió q sea una categoría padre
        String nombrePadre = vista.getCategoriaPadreSeleccionada();
        if (nombrePadre != null) {
            for (Categoria c : sistema.getCategorias()) {
                if (c.getNombre().equals(nombrePadre)) {
                    c.añadeSubcategoria(nueva);
                    break;
                }
            }
        }

        vista.mostrarExito(nombre);
        vista.cerrar();
    }
}