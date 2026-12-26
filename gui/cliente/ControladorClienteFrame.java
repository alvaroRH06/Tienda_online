package cliente;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import notificaciones.NotificacionesPanel;
import sistema.Sistema;
import usuarios.Cliente;

/**
 * Controlador MVC de ClienteFrame. Gestiona la navegación entre paneles y crea
 * los sub-controladores de cada panel.
 */
public class ControladorClienteFrame implements ActionListener {

	private final ClienteFrame vista;
	@SuppressWarnings("unused")
	private final Sistema sistema;
	private final Cliente clienteActivo;
	private final boolean esInvitado;
	private ControladorCatalogo controladorCatalogo;

	/**
	 * @param vista         frame principal ya construido
	 * @param clienteActivo cliente cuya sesión está activa
	 * @param sistema       instancia singleton del sistema
	 */
	public ControladorClienteFrame(ClienteFrame vista, Cliente clienteActivo, Sistema sistema) {
		this.vista = vista;
		this.sistema = sistema;
		this.clienteActivo = clienteActivo;
		this.esInvitado = (clienteActivo == null);

		vista.setControlador(this);

		controladorCatalogo = new ControladorCatalogo(vista.getPanelCatalogo(), sistema, clienteActivo);

		if (!esInvitado) {
			ControladorIntercambios ctrlIntercambios = new ControladorIntercambios(vista.getPanelIntercambios(),
					sistema, clienteActivo);
			ctrlIntercambios.setIrACartera(() -> {
				vista.getPanelCartera().actualizarCartera(clienteActivo.getCartera());
				vista.mostrarPanel(ClienteFrame.CARD_CARTERA);
			});
			new ControladorCartera(vista.getPanelCartera(), sistema, clienteActivo);
			new ControladorMiPerfil(vista.getPanelMiPerfil(), sistema, clienteActivo);
			new ControladorCarrito(vista.getPanelCarrito(), sistema, clienteActivo);
		} else {
			controladorCatalogo.setIrALogin(() -> {
				Runnable cb = vista.getLogoutCallback();
				if (cb != null)
					cb.run();
			});
		}

		vista.mostrarPanel(ClienteFrame.CARD_CATALOGO);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		switch (e.getActionCommand()) {

		case ClienteFrame.CMD_CATALOGO:
			controladorCatalogo.recargar();
			vista.mostrarPanel(ClienteFrame.CARD_CATALOGO);
			break;

		case ClienteFrame.CMD_INTERCAMBIOS:
			if (esInvitado) {
				mostrarDialogoLoginRequerido();
				break;
			}
			vista.mostrarPanel(ClienteFrame.CARD_INTERCAMBIOS);
			break;

		case ClienteFrame.CMD_CARTERA:
			if (esInvitado) {
				mostrarDialogoLoginRequerido();
				break;
			}
			refrescarCartera();
			vista.mostrarPanel(ClienteFrame.CARD_CARTERA);
			break;

		case ClienteFrame.CMD_PERFIL:
			if (esInvitado) {
				mostrarDialogoLoginRequerido();
				break;
			}
			vista.mostrarPanel(ClienteFrame.CARD_PERFIL);
			break;

		case ClienteFrame.CMD_NOTIFICACIONES:
			mostrarNotificaciones();
			break;

		case ClienteFrame.CMD_CARRITO:
			if (esInvitado) {
				mostrarDialogoLoginRequerido();
				break;
			}
			vista.getPanelCarrito().actualizarVista(clienteActivo.getCarritoCliente().getProductos());
			vista.mostrarPanel(ClienteFrame.CARD_CARRITO);
			break;

		case ClienteFrame.CMD_PEDIDOS:
			if (esInvitado) {
				mostrarDialogoLoginRequerido();
				break;
			}
			vista.getPanelMisPedidos().actualizarVista(clienteActivo.getPedidosCliente());
			vista.mostrarPanel(ClienteFrame.CARD_PEDIDOS);
			break;

		case ClienteFrame.CMD_LOGOUT:
			cerrarSesion();
			break;

		default:
			break;
		}
	}

	private void mostrarDialogoLoginRequerido() {
		Window owner = SwingUtilities.getWindowAncestor(vista);
		Runnable irALogin = () -> {
			Runnable cb = vista.getLogoutCallback();
			if (cb != null)
				cb.run();
		};
		new DialogoRegistroRequerido(owner, irALogin).setVisible(true);
	}

	private void cerrarSesion() {
		Runnable cb = vista.getLogoutCallback();
		if (cb != null)
			cb.run();
	}

	/** Recarga los objetos de la cartera antes de mostrar el panel. */
	private void refrescarCartera() {
		vista.getPanelCartera().actualizarCartera(clienteActivo.getCartera());
	}

	/** Abre el panel de notificaciones en un diálogo modal. */
	private void mostrarNotificaciones() {
		Window owner = SwingUtilities.getWindowAncestor(vista);
		JDialog dialog = new JDialog(owner instanceof Frame ? (Frame) owner : null, "Notificaciones", true);
		dialog.setSize(920, 580);
		dialog.setMinimumSize(new Dimension(700, 400));
		dialog.setLocationRelativeTo(vista);

		NotificacionesPanel panel = new NotificacionesPanel(clienteActivo, new NotificacionesPanel.NavCallback() {
			@Override
			public void irAIntercambios() {
				dialog.dispose();
				vista.mostrarPanel(ClienteFrame.CARD_INTERCAMBIOS);
			}

			@Override
			public void irAPedidos() {
				dialog.dispose();
				vista.getPanelMisPedidos().actualizarVista(clienteActivo.getPedidosCliente());
				vista.mostrarPanel(ClienteFrame.CARD_PEDIDOS);
			}
		});
		dialog.setContentPane(panel);
		dialog.setVisible(true);
	}
}
