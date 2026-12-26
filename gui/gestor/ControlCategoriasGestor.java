package gestor;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Controlador del panel de gestion de categorias. Recibe los eventos de los
 * botones "Crear categoria" y "Borrar Categoria" y delega la logica en los
 * metodos correspondientes del panel.
 *
 * La logica de negocio (validaciones, llamadas a Sistema) vive en
 * PanelCategoriasGestor, no aqui. El controlador solo actua de puente entre el
 * evento y el panel.
 */
public class ControlCategoriasGestor implements ActionListener {

	private PanelCategoriasGestor vista;

	/**
	 * Construye el controlador asociado al panel de categorias.
	 *
	 * @param vista el panel de categorias que este controlador gestiona
	 */
	public ControlCategoriasGestor(PanelCategoriasGestor vista) {
		this.vista = vista;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		switch (e.getActionCommand()) {
		case "CREAR_CATEGORIA":
			vista.ejecutarCrear();
			break;
		case "BORRAR_CATEGORIA":
			vista.ejecutarBorrar();
			break;
		default:
			break;
		}
	}
}
