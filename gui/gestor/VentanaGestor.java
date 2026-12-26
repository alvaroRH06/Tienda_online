package gestor;

import usuarios.Gestor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Ventana principal del gestor. Contiene el header compartido
 * (PanelHeaderGestor) y un CardLayout que alterna entre la vista del catalogo
 * (PanelCatalogoGestor) y el panel de control (PanelControlGestor).
 *
 * Es el punto de entrada de toda la interfaz del gestor y actua como
 * controlador de navegacion entre las dos vistas principales.
 */
public class VentanaGestor extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String VISTA_CATALOGO = "CATALOGO";
	private static final String VISTA_PANEL_CONTROL = "PANEL_CONTROL";
	private Gestor gestor;
	private Runnable logoutCallback;
	private PanelHeaderGestor header;
	private PanelCatalogoGestor panelCatalogo;
	private PanelControlGestor panelControl;
	private JPanel contenedorVistas;
	private CardLayout cardLayout;

	/**
	 * Construye la ventana principal del gestor.
	 *
	 * @param gestor el gestor que ha iniciado sesion
	 */
	public VentanaGestor(Gestor gestor) {
		this.gestor = gestor;
		construirUI();
		mostrarVista(VISTA_CATALOGO);
	}

	/**
	 * Construye y ensambla todos los componentes del panel: el header en el norte y
	 * el contenedor de vistas en el centro.
	 */
	private void construirUI() {
		setLayout(new BorderLayout());

		header = new PanelHeaderGestor(gestor);
		header.setControlador(this);
		add(header, BorderLayout.NORTH);

		panelCatalogo = new PanelCatalogoGestor();
		panelControl = new PanelControlGestor();

		panelControl.setControlador(this);

		cardLayout = new CardLayout();
		contenedorVistas = new JPanel(cardLayout);
		contenedorVistas.add(panelCatalogo, VISTA_CATALOGO);
		contenedorVistas.add(panelControl, VISTA_PANEL_CONTROL);

		add(contenedorVistas, BorderLayout.CENTER);
	}

	/**
	 * Cambia la vista principal mostrada y actualiza el header para reflejar la
	 * seleccion.
	 *
	 * @param vista "CATALOGO" o "PANEL_CONTROL"
	 */
	public void mostrarVista(String vista) {
		cardLayout.show(contenedorVistas, vista);
		header.marcarVistaActiva(vista);
	}

	/**
	 * Navega al panel de control y muestra una seccion especifica del menu lateral.
	 *
	 * @param seccion identificador de la seccion (constantes de PanelControlGestor)
	 */
	public void mostrarSeccionControl(String seccion) {
		mostrarVista(VISTA_PANEL_CONTROL);
		panelControl.mostrarVista(seccion);
	}

	/**
	 * Controlador de navegacion principal. Gestiona los clicks del header y del
	 * menu lateral del panel de control.
	 */
	@Override
	public void actionPerformed(ActionEvent e) {
		String cmd = e.getActionCommand();

		switch (cmd) {
		case "CATALOGO":
			mostrarVista(VISTA_CATALOGO);
			break;
		case "PANEL_CONTROL":
			mostrarVista(VISTA_PANEL_CONTROL);
			break;

		case PanelControlGestor.VISTA_NUEVO_PRODUCTO:
		case PanelControlGestor.VISTA_ESTADISTICAS:
		case PanelControlGestor.VISTA_CATEGORIAS:
		case PanelControlGestor.VISTA_ALTA_EMPLEADOS:
		case PanelControlGestor.VISTA_GESTION_EMPLEADOS:
		case PanelControlGestor.VISTA_PRORROGA:
		case PanelControlGestor.VISTA_RESERVA_CARRITO:
		case PanelControlGestor.VISTA_COMISION:
		case PanelControlGestor.VISTA_DESCUENTOS:
		case PanelControlGestor.VISTA_RECOMENDACIONES:
		case PanelControlGestor.VISTA_HISTORIAL:
			panelControl.mostrarVista(cmd);
			break;

		case "GESTOR_NOTIFICACIONES":
			mostrarNotificaciones();
			break;
		case "GESTOR_LOGOUT":
			if (logoutCallback != null)
				logoutCallback.run();
			break;
		default:
			break;
		}
	}

	private void mostrarNotificaciones() {
		Window owner = SwingUtilities.getWindowAncestor(this);
		JDialog dialog = new JDialog(owner instanceof Frame ? (Frame) owner : null, "Notificaciones", true);
		dialog.setSize(920, 580);
		dialog.setMinimumSize(new Dimension(700, 400));
		dialog.setLocationRelativeTo(this);

		notificaciones.NotificacionesPanel panel = new notificaciones.NotificacionesPanel(gestor,
				new notificaciones.NotificacionesPanel.NavCallback() {
					@Override
					public void irAIntercambios() {
						dialog.dispose();
					}

					@Override
					public void irAPedidos() {
						dialog.dispose();
					}
				});
		dialog.setContentPane(panel);
		dialog.setVisible(true);
	}

	/** @return el panel del catalogo */
	public PanelCatalogoGestor getPanelCatalogo() {
		return panelCatalogo;
	}

	/** @return el panel de control */
	public PanelControlGestor getPanelControl() {
		return panelControl;
	}

	/** @return el gestor que ha iniciado sesion */
	public Gestor getGestor() {
		return gestor;
	}

	public void setLogoutCallback(Runnable cb) {
		this.logoutCallback = cb;
	}
}
