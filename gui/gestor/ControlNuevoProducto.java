package gestor;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Controlador del panel de subida de nuevo producto al catalogo. Recibe el
 * evento del boton "Subir Producto" y delega en el panel.
 */
public class ControlNuevoProducto implements ActionListener {

	private final PanelNuevoProducto vista;

	public ControlNuevoProducto(PanelNuevoProducto vista) {
		this.vista = vista;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if ("SUBIR_PRODUCTO".equals(e.getActionCommand())) {
			vista.ejecutarSubida();
		}
	}
}
