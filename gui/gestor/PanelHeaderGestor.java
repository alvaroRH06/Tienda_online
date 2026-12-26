package gestor;

import util.FotoUtil;
import usuarios.Gestor;
import sistema.Sistema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Header compartido que aparece en todas las vistas del gestor. Contiene el
 * logo, el nombre del perfil, los botones de navegacion principal (Catalogo /
 * Panel de control) y los iconos de perfil y notificaciones.
 *
 * Al pulsar el icono de perfil (👤▼) se abre un JDialog modal con los datos del
 * gestor y un formulario para cambiar su contraseña.
 */
public class PanelHeaderGestor extends JPanel {

	private static final long serialVersionUID = 1L;

	private JButton btnCatalogo;
	private JButton btnPanelControl;
	private JButton btnPerfil;
	private JButton btnNotificaciones;
	private JButton btnLogout;
	private Gestor gestor;

	/**
	 * Construye el header del gestor.
	 *
	 * @param gestor el gestor que ha iniciado sesion
	 */
	public PanelHeaderGestor(Gestor gestor) {
		this.gestor = gestor;
		this.setLayout(new BorderLayout());
		this.setBackground(new Color(230, 230, 230));
		this.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
		this.setPreferredSize(new Dimension(0, 75));
		JPanel panelIzquierdo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
		panelIzquierdo.setOpaque(false);
		ImageIcon logoIcon = FotoUtil.getLogoAplicacion(90, 60);
		JLabel lblLogo = logoIcon != null ? new JLabel(logoIcon, SwingConstants.CENTER)
				: new JLabel("[LOGO]", SwingConstants.CENTER);
		if (logoIcon == null) {
			lblLogo.setFont(new Font("SansSerif", Font.BOLD, 11));
			lblLogo.setBorder(BorderFactory.createLineBorder(Color.GRAY));
		}
		lblLogo.setPreferredSize(new Dimension(90, 60));
		JPanel panelPerfilCatalogo = new JPanel();
		panelPerfilCatalogo.setLayout(new BoxLayout(panelPerfilCatalogo, BoxLayout.Y_AXIS));
		panelPerfilCatalogo.setOpaque(false);
		JLabel lblPerfil = new JLabel("Perfil: Gestor.");
		lblPerfil.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblPerfil.setAlignmentX(Component.LEFT_ALIGNMENT);
		btnCatalogo = new JButton("≡ Catálogo");
		btnCatalogo.setFont(new Font("SansSerif", Font.PLAIN, 12));
		btnCatalogo.setFocusPainted(false);
		btnCatalogo.setAlignmentX(Component.LEFT_ALIGNMENT);
		btnCatalogo.setActionCommand("CATALOGO");
		panelPerfilCatalogo.add(lblPerfil);
		panelPerfilCatalogo.add(Box.createVerticalStrut(5));
		panelPerfilCatalogo.add(btnCatalogo);
		panelIzquierdo.add(lblLogo);
		panelIzquierdo.add(panelPerfilCatalogo);
		JPanel panelCentral = new JPanel(new GridBagLayout());
		panelCentral.setOpaque(false);
		btnPanelControl = new JButton("Panel de control");
		btnPanelControl.setFont(new Font("SansSerif", Font.BOLD, 18));
		btnPanelControl.setFocusPainted(false);
		btnPanelControl.setActionCommand("PANEL_CONTROL");
		btnPanelControl.setPreferredSize(new Dimension(400, 45));
		panelCentral.add(btnPanelControl);
		JPanel panelDerecho = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 20));
		panelDerecho.setOpaque(false);
		btnPerfil = new JButton("👤▼");
		btnPerfil.setFont(new Font("SansSerif", Font.PLAIN, 14));
		btnPerfil.setBorderPainted(false);
		btnPerfil.setContentAreaFilled(false);
		btnPerfil.setFocusPainted(false);
		btnPerfil.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnPerfil.addActionListener(e -> abrirDialogoPerfil());
		btnNotificaciones = new JButton("🔔");
		btnNotificaciones.setFont(new Font("SansSerif", Font.PLAIN, 16));
		btnNotificaciones.setBorderPainted(false);
		btnNotificaciones.setContentAreaFilled(false);
		btnNotificaciones.setFocusPainted(false);
		btnNotificaciones.setActionCommand("GESTOR_NOTIFICACIONES");
		btnNotificaciones.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnLogout = new JButton("Cerrar sesión");
		btnLogout.setActionCommand("GESTOR_LOGOUT");
		btnLogout.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnLogout.setForeground(new Color(0xC0392B));
		btnLogout.setContentAreaFilled(false);
		btnLogout.setBorderPainted(false);
		btnLogout.setFocusPainted(false);
		btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		panelDerecho.add(btnPerfil);
		panelDerecho.add(btnNotificaciones);
		panelDerecho.add(btnLogout);
		this.add(panelIzquierdo, BorderLayout.WEST);
		this.add(panelCentral, BorderLayout.CENTER);
		this.add(panelDerecho, BorderLayout.EAST);
	}

	/**
	 * Abre el dialogo modal de perfil del gestor. Muestra los datos del gestor
	 * (usuario y DNI) y un formulario para cambiar la contraseña con validacion.
	 */
	private void abrirDialogoPerfil() {
		JDialog dialogo = new JDialog(SwingUtilities.getWindowAncestor(this), "Mi perfil",
				java.awt.Dialog.ModalityType.APPLICATION_MODAL);
		dialogo.setSize(400, 340);
		dialogo.setLocationRelativeTo(this);
		dialogo.setResizable(false);
		dialogo.setLayout(new BorderLayout(0, 0));

		JPanel contenido = new JPanel();
		contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
		contenido.setBackground(Color.WHITE);
		contenido.setBorder(new EmptyBorder(20, 25, 15, 25));

		JPanel panelAvatar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		panelAvatar.setOpaque(false);
		panelAvatar.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblAvatar = new JLabel("👤");
		lblAvatar.setFont(new Font("SansSerif", Font.PLAIN, 40));
		lblAvatar.setForeground(new Color(100, 100, 100));
		lblAvatar.setBorder(new EmptyBorder(0, 0, 0, 15));

		JPanel panelDatos = new JPanel();
		panelDatos.setLayout(new BoxLayout(panelDatos, BoxLayout.Y_AXIS));
		panelDatos.setOpaque(false);

		JLabel lblNombreUsuario = new JLabel(gestor.getUsuario());
		lblNombreUsuario.setFont(new Font("SansSerif", Font.BOLD, 16));

		JLabel lblRol = new JLabel("Gestor del sistema");
		lblRol.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblRol.setForeground(Color.GRAY);

		JLabel lblDNI = new JLabel("DNI: " + gestor.getDNI());
		lblDNI.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblDNI.setForeground(new Color(100, 100, 100));

		panelDatos.add(lblNombreUsuario);
		panelDatos.add(Box.createVerticalStrut(2));
		panelDatos.add(lblRol);
		panelDatos.add(Box.createVerticalStrut(2));
		panelDatos.add(lblDNI);

		panelAvatar.add(lblAvatar);
		panelAvatar.add(panelDatos);

		JSeparator separador = new JSeparator();
		separador.setAlignmentX(Component.LEFT_ALIGNMENT);
		separador.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));

		JLabel lblTituloClave = new JLabel("Cambiar contraseña");
		lblTituloClave.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblTituloClave.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPasswordField campoAntigua = crearCampoPassword("Contraseña actual");
		JPasswordField campoCampoNueva = crearCampoPassword("Nueva contraseña");
		JPasswordField campoConfirmar = crearCampoPassword("Confirmar nueva contraseña");

		JLabel lblError = new JLabel(" ");
		lblError.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblError.setForeground(new Color(200, 40, 40));
		lblError.setAlignmentX(Component.LEFT_ALIGNMENT);

		contenido.add(panelAvatar);
		contenido.add(Box.createVerticalStrut(15));
		contenido.add(separador);
		contenido.add(Box.createVerticalStrut(12));
		contenido.add(lblTituloClave);
		contenido.add(Box.createVerticalStrut(8));
		contenido.add(campoAntigua);
		contenido.add(Box.createVerticalStrut(6));
		contenido.add(campoCampoNueva);
		contenido.add(Box.createVerticalStrut(6));
		contenido.add(campoConfirmar);
		contenido.add(Box.createVerticalStrut(6));
		contenido.add(lblError);

		JPanel panelBotones = new JPanel(new GridLayout(1, 2, 10, 0));
		panelBotones.setBackground(new Color(245, 245, 245));
		panelBotones.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)),
				new EmptyBorder(12, 25, 12, 25)));

		JButton btnCancelar = new JButton("Cancelar");
		btnCancelar.setFont(new Font("SansSerif", Font.PLAIN, 12));
		btnCancelar.setFocusPainted(false);
		btnCancelar.addActionListener(e -> dialogo.dispose());

		JButton btnCambiar = new JButton("Cambiar contraseña");
		btnCambiar.setFont(new Font("SansSerif", Font.BOLD, 12));
		btnCambiar.setBackground(new Color(50, 50, 50));
		btnCambiar.setForeground(Color.WHITE);
		btnCambiar.setOpaque(true);
		btnCambiar.setBorderPainted(false);
		btnCambiar.setFocusPainted(false);
		btnCambiar.addActionListener(e -> {
			String antigua = new String(campoAntigua.getPassword()).trim();
			String nueva = new String(campoCampoNueva.getPassword()).trim();
			String confirmar = new String(campoConfirmar.getPassword()).trim();

			if (antigua.isEmpty() || nueva.isEmpty() || confirmar.isEmpty()) {
				lblError.setText("Rellena todos los campos.");
				return;
			}
			if (!nueva.equals(confirmar)) {
				lblError.setText("La nueva contraseña y la confirmación no coinciden.");
				return;
			}
			if (nueva.length() < 4) {
				lblError.setText("La contraseña debe tener al menos 4 caracteres.");
				return;
			}

			boolean exito = gestor.cambiarMiContraseña(antigua, nueva);

			if (exito) {
				dialogo.dispose();
				JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(PanelHeaderGestor.this),
						"Contraseña cambiada correctamente.", "Contraseña actualizada",
						JOptionPane.INFORMATION_MESSAGE);
			} else {
				lblError.setText("La contraseña actual introducida es incorrecta.");
			}
		});

		panelBotones.add(btnCancelar);
		panelBotones.add(btnCambiar);

		dialogo.add(contenido, BorderLayout.CENTER);
		dialogo.add(panelBotones, BorderLayout.SOUTH);
		dialogo.setVisible(true);
	}

	/**
	 * Crea un JPasswordField con el estilo estandar del proyecto.
	 */
	private JPasswordField crearCampoPassword(String placeholder) {
		JPasswordField campo = new JPasswordField();
		campo.setEchoChar((char) 0); // mostrar placeholder como texto legible
		campo.setText(placeholder);
		campo.setForeground(Color.GRAY);
		campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		campo.setAlignmentX(Component.LEFT_ALIGNMENT);
		campo.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				if (campo.getForeground().equals(Color.GRAY)) {
					campo.setText("");
					campo.setForeground(Color.BLACK);
					campo.setEchoChar('•');
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				if (new String(campo.getPassword()).isEmpty()) {
					campo.setText(placeholder);
					campo.setForeground(Color.GRAY);
					campo.setEchoChar((char) 0);
				}
			}
		});
		return campo;
	}

	/**
	 * Registra el controlador de navegacion en los botones del header.
	 *
	 * @param controlador el ActionListener que gestiona la navegacion
	 */
	public void setControlador(ActionListener controlador) {
		btnCatalogo.addActionListener(controlador);
		btnPanelControl.addActionListener(controlador);
		btnNotificaciones.addActionListener(controlador);
		btnLogout.addActionListener(controlador);
	}

	/**
	 * Actualiza el aspecto visual de los botones segun la vista activa.
	 *
	 * @param vistaActiva "CATALOGO" o "PANEL_CONTROL"
	 */
	public void marcarVistaActiva(String vistaActiva) {
		btnCatalogo.setBackground(null);
		btnCatalogo.setForeground(Color.BLACK);
		btnCatalogo.setOpaque(false);

		btnPanelControl.setBackground(null);
		btnPanelControl.setForeground(Color.BLACK);
		btnPanelControl.setOpaque(false);

		if ("CATALOGO".equals(vistaActiva)) {
			btnCatalogo.setBackground(new Color(60, 60, 60));
			btnCatalogo.setForeground(Color.WHITE);
			btnCatalogo.setOpaque(true);
		} else if ("PANEL_CONTROL".equals(vistaActiva)) {
			btnPanelControl.setBackground(new Color(60, 60, 60));
			btnPanelControl.setForeground(Color.WHITE);
			btnPanelControl.setOpaque(true);
		}

		this.repaint();
	}
}
