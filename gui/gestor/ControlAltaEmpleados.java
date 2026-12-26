package gestor;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Controlador del panel de alta de empleados. Recibe el evento del boton
 * "Guardar Perfil" y delega en el panel.
 */
public class ControlAltaEmpleados implements ActionListener {

	private final PanelAltaEmpleados vista;
	private final PanelGestionEmpleados panelGestion;

	/**
	 * @param vista panel de alta de empleados
	 * @param panelGestion panel de gestion a refrescar tras un alta exitosa
	 */
	public ControlAltaEmpleados(PanelAltaEmpleados vista, PanelGestionEmpleados panelGestion) {
		this.vista = vista;
		this.panelGestion = panelGestion;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if ("GUARDAR_EMPLEADO".equals(e.getActionCommand())) {
			vista.ejecutarAlta();
			if (panelGestion != null) {
				panelGestion.refrescarLista();
			}
		}
	}
}
