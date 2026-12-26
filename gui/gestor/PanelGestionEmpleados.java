package gestor;

import sistema.Sistema;
import usuarios.Empleado;
import usuarios.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Panel del panel de control que muestra la lista de empleados del sistema.
 * Cada empleado se representa con una TarjetaEmpleado que permite actualizar su
 * informacion y sus permisos, o darlo de baja.
 *
 * La lista se refresca automaticamente cuando se da de baja a un empleado.
 */
public class PanelGestionEmpleados extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;
	private JPanel panelTarjetas;

	/**
	 * Construye el panel de gestion de empleados.
	 */
	public PanelGestionEmpleados() {
		this.setLayout(new BorderLayout());
		this.setBackground(new Color(245, 245, 245));
		this.setBorder(new EmptyBorder(10, 10, 10, 10));
		panelTarjetas = new JPanel();
		panelTarjetas.setLayout(new BoxLayout(panelTarjetas, BoxLayout.Y_AXIS));
		panelTarjetas.setBackground(new Color(245, 245, 245));
		JScrollPane scroll = new JScrollPane(panelTarjetas);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		this.add(scroll, BorderLayout.CENTER);
		this.addComponentListener(new java.awt.event.ComponentAdapter() {
			@Override
			public void componentShown(java.awt.event.ComponentEvent e) {
				refrescarLista();
			}
		});
		refrescarLista();
	}

	/**
	 * Vacia el panel de tarjetas y lo repuebla con los empleados actuales del
	 * sistema. Se llama al construir el panel y cada vez que se da de baja a un
	 * empleado.
	 */
	public void refrescarLista() {
		panelTarjetas.removeAll();

		for (Usuario u : Sistema.getInstancia().getUsuarios()) {
			if (u instanceof Empleado) {
				TarjetaEmpleado tarjeta = new TarjetaEmpleado((Empleado) u);
				// Registramos este panel como listener de bajas para refrescar la lista
				tarjeta.setListenerBaja(this);
				panelTarjetas.add(tarjeta);
				panelTarjetas.add(Box.createVerticalStrut(8));
			}
		}

		if (panelTarjetas.getComponentCount() == 0) {
			JLabel lblVacio = new JLabel("No hay empleados registrados en el sistema.");
			lblVacio.setFont(new Font("SansSerif", Font.ITALIC, 12));
			lblVacio.setForeground(Color.GRAY);
			lblVacio.setAlignmentX(Component.CENTER_ALIGNMENT);
			panelTarjetas.add(Box.createVerticalStrut(30));
			panelTarjetas.add(lblVacio);
		}

		panelTarjetas.revalidate();
		panelTarjetas.repaint();
	}

	/**
	 * Recibe la notificacion de baja de una TarjetaEmpleado y refresca la lista. El
	 * actionCommand esperado es "BAJA_EMPLEADO".
	 */
	@Override
	public void actionPerformed(ActionEvent e) {
		String cmd = e.getActionCommand();
		if ("BAJA_EMPLEADO".equals(cmd) || "ACTUALIZAR_EMPLEADO".equals(cmd)) {
			refrescarLista();
		}
	}
}
