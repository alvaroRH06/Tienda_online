package cliente;

import util.FotoUtil;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

import sistema.Sistema;
import usuarios.Cliente;

/**
 * Frame principal del cliente. Contiene los paneles de catálogo, cartera,
 * intercambios, perfil y carrito.
 */
public class ClienteFrame extends JPanel {

	private static final long serialVersionUID = 1L;

	public static final String CARD_CATALOGO = "catalogo";
	public static final String CARD_INTERCAMBIOS = "intercambios";
	public static final String CARD_CARTERA = "cartera";
	public static final String CARD_PERFIL = "perfil";
	public static final String CARD_CARRITO = "carrito";
	public static final String CARD_PEDIDOS = "pedidos";

	public static final String CMD_CATALOGO = "NAV_CATALOGO";
	public static final String CMD_INTERCAMBIOS = "NAV_INTERCAMBIOS";
	public static final String CMD_CARTERA = "NAV_CARTERA";
	public static final String CMD_PERFIL = "NAV_PERFIL";
	public static final String CMD_NOTIFICACIONES = "NAV_NOTIFICACIONES";
	public static final String CMD_CARRITO = "NAV_CARRITO";
	public static final String CMD_LOGOUT = "NAV_LOGOUT";
	public static final String CMD_PEDIDOS = "NAV_PEDIDOS";

	private static final Color COLOR_HEADER = Color.WHITE;
	private static final Color COLOR_BORDE = new Color(0xDDDDDD);
	private static final Color COLOR_OSCURO = new Color(0x2B2B2B);
	private static final Color COLOR_NORMAL_FG = new Color(0x333333);

	private JButton btnCatalogo;
	private JButton btnIntercambios;
	private JButton btnCartera;
	private JButton btnPedidos;
	private JButton btnPerfil;
	private JButton btnNotificaciones;
	private JButton btnCarrito;
	private JButton btnLogout;

	private CardLayout cardLayout;
	private JPanel panelContenido;

	private PanelCatalogo panelCatalogo;
	private PanelIntercambios panelIntercambios;
	private PanelCartera panelCartera;
	private PanelMiPerfil panelMiPerfil;
	private PanelCarrito panelCarrito;
	private PanelMisPedidos panelMisPedidos;

	private Runnable logoutCallback;

	public ClienteFrame(Cliente clienteActivo, Sistema sistema) {
		setLayout(new BorderLayout());
		add(crearCabecera(clienteActivo), BorderLayout.NORTH);
		add(crearAreaContenido(), BorderLayout.CENTER);
		new ControladorClienteFrame(this, clienteActivo, sistema);
	}

	private JPanel crearCabecera(Cliente clienteActivo) {
		JPanel cab = new JPanel(new BorderLayout());
		cab.setBackground(COLOR_HEADER);
		cab.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDE));
		cab.setPreferredSize(new Dimension(0, 72));
		cab.add(crearLogo(), BorderLayout.WEST);
		cab.add(crearNavCentral(), BorderLayout.CENTER);
		cab.add(crearIconosDerecha(clienteActivo), BorderLayout.EAST);
		return cab;
	}

	private JPanel crearLogo() {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
		p.setOpaque(false);
		ImageIcon logoIcon = FotoUtil.getLogoAplicacion(90, 60);
		JLabel logo = logoIcon != null ? new JLabel(logoIcon, SwingConstants.CENTER)
				: new JLabel("<html><center><b>EL<br>SANTUARIO</b></center></html>", SwingConstants.CENTER);
		if (logoIcon == null) {
			logo.setFont(new Font("Serif", Font.BOLD, 11));
			logo.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Color.DARK_GRAY, 2),
					new EmptyBorder(2, 4, 2, 4)));
		}
		logo.setPreferredSize(new Dimension(90, 60));
		p.add(logo);
		return p;
	}

	private JPanel crearNavCentral() {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 20));
		p.setOpaque(false);
		btnCatalogo = crearBotonNav("▪ Catálogo", CMD_CATALOGO);
		btnIntercambios = crearBotonNav("Intercambios", CMD_INTERCAMBIOS);
		btnCartera = crearBotonNav("Mi Cartera", CMD_CARTERA);
		btnPedidos = crearBotonNav("Mis Pedidos", CMD_PEDIDOS);
		p.add(btnCatalogo);
		p.add(btnIntercambios);
		p.add(btnCartera);
		p.add(btnPedidos);
		return p;
	}

	private JPanel crearIconosDerecha(Cliente clienteActivo) {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 20));
		p.setOpaque(false);

		String nombre = (clienteActivo != null) ? clienteActivo.getUsuario() : "-";
		btnPerfil = crearBotonIcono("👤 " + nombre + " ▾", CMD_PERFIL);
		btnNotificaciones = crearBotonIcono("🔔", CMD_NOTIFICACIONES);
		btnCarrito = crearBotonIcono("🛒", CMD_CARRITO);

		btnLogout = new JButton("Cerrar sesión");
		btnLogout.setActionCommand(CMD_LOGOUT);
		btnLogout.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnLogout.setForeground(new Color(0xC0392B));
		btnLogout.setContentAreaFilled(false);
		btnLogout.setBorderPainted(false);
		btnLogout.setFocusPainted(false);
		btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		p.add(btnPerfil);
		p.add(btnNotificaciones);
		p.add(btnCarrito);
		p.add(btnLogout);
		return p;
	}

	private JButton crearBotonNav(String texto, String cmd) {
		JButton b = new JButton(texto);
		b.setActionCommand(cmd);
		b.setFont(new Font("SansSerif", Font.PLAIN, 13));
		b.setFocusPainted(false);
		b.setOpaque(true);
		b.setBackground(null);
		b.setForeground(COLOR_NORMAL_FG);
		b.setBorderPainted(false);
		b.setBorder(new EmptyBorder(6, 14, 6, 14));
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return b;
	}

	private JButton crearBotonIcono(String texto, String cmd) {
		JButton b = new JButton(texto);
		b.setActionCommand(cmd);
		b.setFont(new Font("SansSerif", Font.PLAIN, 16));
		b.setFocusPainted(false);
		b.setContentAreaFilled(false);
		b.setBorderPainted(false);
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return b;
	}

	private JPanel crearAreaContenido() {
		cardLayout = new CardLayout();
		panelContenido = new JPanel(cardLayout);

		panelCatalogo = new PanelCatalogo();
		panelIntercambios = new PanelIntercambios();
		panelCartera = new PanelCartera();
		panelMiPerfil = new PanelMiPerfil();
		panelCarrito = new PanelCarrito();
		panelMisPedidos = new PanelMisPedidos();

		panelContenido.add(panelCatalogo, CARD_CATALOGO);
		panelContenido.add(panelIntercambios, CARD_INTERCAMBIOS);
		panelContenido.add(panelCartera, CARD_CARTERA);
		panelContenido.add(panelMiPerfil, CARD_PERFIL);
		panelContenido.add(panelCarrito, CARD_CARRITO);
		panelContenido.add(panelMisPedidos, CARD_PEDIDOS);

		return panelContenido;
	}

	public void mostrarPanel(String nombreCard) {
		cardLayout.show(panelContenido, nombreCard);
		for (JButton b : new JButton[] { btnCatalogo, btnIntercambios, btnCartera, btnPedidos }) {
			b.setBackground(null);
			b.setForeground(COLOR_NORMAL_FG);
		}
		switch (nombreCard) {
		case CARD_CATALOGO:
			activarBotonNav(btnCatalogo);
			break;
		case CARD_INTERCAMBIOS:
			activarBotonNav(btnIntercambios);
			break;
		case CARD_CARTERA:
			activarBotonNav(btnCartera);
			break;
		case CARD_PEDIDOS:
			activarBotonNav(btnPedidos);
			break;
		case CARD_PERFIL:
			activarBotonNav(btnPerfil);
			break;
		default:
			break;
		}
	}

	private void activarBotonNav(JButton b) {
		b.setBackground(COLOR_OSCURO);
		b.setForeground(Color.WHITE);
		b.setOpaque(true);
	}

	public void setControlador(ActionListener c) {
		btnCatalogo.addActionListener(c);
		btnIntercambios.addActionListener(c);
		btnCartera.addActionListener(c);
		btnPedidos.addActionListener(c);
		btnPerfil.addActionListener(c);
		btnNotificaciones.addActionListener(c);
		btnCarrito.addActionListener(c);
		btnLogout.addActionListener(c);
	}

	public void setLogoutCallback(Runnable callback) {
		this.logoutCallback = callback;
	}

	public Runnable getLogoutCallback() {
		return logoutCallback;
	}

	public PanelCatalogo getPanelCatalogo() {
		return panelCatalogo;
	}

	public PanelIntercambios getPanelIntercambios() {
		return panelIntercambios;
	}

	public PanelCartera getPanelCartera() {
		return panelCartera;
	}

	public PanelMiPerfil getPanelMiPerfil() {
		return panelMiPerfil;
	}

	public PanelCarrito getPanelCarrito() {
		return panelCarrito;
	}

	public PanelMisPedidos getPanelMisPedidos() {
		return panelMisPedidos;
	}
}
