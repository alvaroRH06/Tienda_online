package cliente;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Vista MVC del panel "Mi Perfil" del cliente. Estructura: sidebar izquierdo
 * con navegación + área derecha con CardLayout que alterna entre tres
 * secciones: Seguridad, Información y Personalización.
 */
public class PanelMiPerfil extends JPanel {

	private static final long serialVersionUID = 1L;
	private ActionListener controlador;

	public static final String CARD_SEGURIDAD = "SEGURIDAD";
	public static final String CARD_INFO_CUENTA = "INFO_CUENTA";
	public static final String CARD_PERSONALIZACION = "PERSONALIZACION";

	public static final String CMD_NAV_SEGURIDAD = "NAV_SEGURIDAD";
	public static final String CMD_NAV_INFO_CUENTA = "NAV_INFO_CUENTA";
	public static final String CMD_NAV_PERSONALIZACION = "NAV_PERSONALIZACION";
	public static final String CARD_TARJETA = "TARJETA";
	public static final String CMD_NAV_TARJETA = "NAV_TARJETA";
	public static final String CMD_CAMBIAR_CONTRASENA = "CAMBIAR_CONTRASENA";
	public static final String CMD_GUARDAR_INTERESES = "GUARDAR_INTERESES";
	public static final String CMD_GUARDAR_TARJETA = "GUARDAR_TARJETA";

	private static final Color COLOR_SIDEBAR = new Color(0x808080);
	private static final Color COLOR_BTN_ACTIVO = new Color(0x555555);
	private static final Color COLOR_BTN_NORMAL = new Color(0x9A9A9A);
	private static final Color COLOR_FONDO_GRIS = new Color(0xD8D8D8);
	private static final Color COLOR_AZUL = new Color(0x3A7BD5);
	private static final Color COLOR_BORDE_CAMPO = new Color(0xC8C8C8);
	private static final Color COLOR_CAMPO_INFO = new Color(0xEEEEEE);

	private JButton btnSeguridad;
	private JButton btnInfoCuenta;
	private JButton btnPersonalizacion;
	private JButton btnTarjeta;

	private CardLayout cardLayout;
	private JPanel panelContenido;

	private JPasswordField txtContrasenaActual;
	private JPasswordField txtNuevaContrasena;
	private JPasswordField txtConfirmarContrasena;
	private JButton btnCambiarContrasena;

	private JTextField txtFechaCreacion;
	private JTextField txtNombreUsuario;
	private JTextField txtDNI;

	private JTextField txtTarjetaActual;
	private JTextField txtNuevaTarjeta;
	private JButton btnGuardarTarjeta;

	private JComboBox<String> comboTipoOfertas;
	private JComboBox<String> comboCategoriaOfertas;
	private JComboBox<String> comboTipoRecomendaciones;
	private JComboBox<String> comboCategoriaRecomendaciones;
	private JButton btnGuardarIntereses;

	public PanelMiPerfil() {
		setLayout(new BorderLayout());
		setBackground(COLOR_FONDO_GRIS);

		add(crearSidebar(), BorderLayout.WEST);
		add(crearAreaContenido(), BorderLayout.CENTER);

		seleccionarSeccion(CARD_SEGURIDAD);
	}

	private JPanel crearSidebar() {
		JPanel sidebar = new JPanel(new BorderLayout());
		sidebar.setBackground(COLOR_SIDEBAR);
		sidebar.setPreferredSize(new Dimension(260, 0));
		sidebar.setBorder(new MatteBorder(0, 0, 0, 1, COLOR_BTN_ACTIVO));

		JPanel titulo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 14));
		titulo.setBackground(COLOR_SIDEBAR);
		JLabel icono = new JLabel("⚙");
		icono.setFont(new Font("SansSerif", Font.PLAIN, 20));
		icono.setForeground(Color.WHITE);
		JLabel lblTitulo = new JLabel("Mi Perfil");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
		lblTitulo.setForeground(Color.WHITE);
		titulo.add(icono);
		titulo.add(lblTitulo);
		sidebar.add(titulo, BorderLayout.NORTH);

		JPanel btnPanel = new JPanel();
		btnPanel.setLayout(new BoxLayout(btnPanel, BoxLayout.Y_AXIS));
		btnPanel.setBackground(COLOR_SIDEBAR);

		btnSeguridad = crearBotonNav("Seguridad", CMD_NAV_SEGURIDAD);
		btnInfoCuenta = crearBotonNav("Información de la cuenta", CMD_NAV_INFO_CUENTA);
		btnPersonalizacion = crearBotonNav("<html><center>Personalización de<br>recomendaciones</center></html>",
				CMD_NAV_PERSONALIZACION);
		btnTarjeta = crearBotonNav("Tarjeta de Pago", CMD_NAV_TARJETA);

		btnPanel.add(btnSeguridad);
		btnPanel.add(Box.createVerticalStrut(2));
		btnPanel.add(btnInfoCuenta);
		btnPanel.add(Box.createVerticalStrut(2));
		btnPanel.add(btnPersonalizacion);
		btnPanel.add(Box.createVerticalStrut(2));
		btnPanel.add(btnTarjeta);

		sidebar.add(btnPanel, BorderLayout.CENTER);
		return sidebar;
	}

	private JButton crearBotonNav(String texto, String cmd) {
		JButton b = new JButton(texto);
		b.setActionCommand(cmd);
		b.setBackground(COLOR_BTN_NORMAL);
		b.setForeground(Color.WHITE);
		b.setFont(new Font("SansSerif", Font.BOLD, 14));
		b.setFocusPainted(false);
		b.setBorderPainted(false);
		b.setOpaque(true);
		b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
		b.setPreferredSize(new Dimension(260, 65));
		b.setAlignmentX(Component.LEFT_ALIGNMENT);
		b.setHorizontalAlignment(SwingConstants.CENTER);
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return b;
	}

	private JPanel crearAreaContenido() {
		cardLayout = new CardLayout();
		panelContenido = new JPanel(cardLayout);
		panelContenido.setBackground(Color.WHITE);

		panelContenido.add(crearPanelSeguridad(), CARD_SEGURIDAD);
		panelContenido.add(crearPanelInfoCuenta(), CARD_INFO_CUENTA);
		panelContenido.add(crearPanelPersonalizacion(), CARD_PERSONALIZACION);
		panelContenido.add(crearPanelTarjeta(), CARD_TARJETA);

		return panelContenido;
	}

	private JPanel crearPanelSeguridad() {
		JPanel p = new JPanel(new BorderLayout());
		p.setBackground(Color.WHITE);
		p.setBorder(new EmptyBorder(30, 40, 30, 40));

		JLabel titulo = new JLabel("Cambiar Contraseña");
		titulo.setFont(new Font("SansSerif", Font.PLAIN, 22));
		titulo.setBorder(new EmptyBorder(0, 0, 20, 0));

		JPanel form = new JPanel(new GridBagLayout());
		form.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		gbc.gridx = 0;

		txtContrasenaActual = new JPasswordField();
		txtNuevaContrasena = new JPasswordField();
		txtConfirmarContrasena = new JPasswordField();
		estilizarCampo(txtContrasenaActual);
		estilizarCampo(txtNuevaContrasena);
		estilizarCampo(txtConfirmarContrasena);

		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 4, 0);
		form.add(etiqueta("Contraseña Actual:"), gbc);
		gbc.gridy = 1;
		gbc.insets = new Insets(0, 0, 12, 0);
		form.add(txtContrasenaActual, gbc);
		gbc.gridy = 2;
		gbc.insets = new Insets(0, 0, 4, 0);
		form.add(etiqueta("Nueva Contraseña:"), gbc);
		gbc.gridy = 3;
		gbc.insets = new Insets(0, 0, 12, 0);
		form.add(txtNuevaContrasena, gbc);
		gbc.gridy = 4;
		gbc.insets = new Insets(0, 0, 4, 0);
		form.add(etiqueta("Confirmar Nueva Contraseña:"), gbc);
		gbc.gridy = 5;
		gbc.insets = new Insets(0, 0, 20, 0);
		form.add(txtConfirmarContrasena, gbc);

		btnCambiarContrasena = new JButton("Aceptar Cambios de Contraseña");
		btnCambiarContrasena.setActionCommand(CMD_CAMBIAR_CONTRASENA);
		estilizarBotonPrimario(btnCambiarContrasena);
		gbc.gridy = 6;
		gbc.insets = new Insets(0, 0, 0, 0);
		form.add(btnCambiarContrasena, gbc);

		gbc.gridy = 7;
		gbc.weighty = 1.0;
		form.add(Box.createVerticalGlue(), gbc);

		p.add(titulo, BorderLayout.NORTH);
		p.add(form, BorderLayout.CENTER);
		return p;
	}

	private JPanel crearPanelInfoCuenta() {
		JPanel p = new JPanel(new BorderLayout());
		p.setBackground(Color.WHITE);
		p.setBorder(new EmptyBorder(30, 40, 30, 40));

		JLabel titulo = new JLabel("Información de la Cuenta");
		titulo.setFont(new Font("SansSerif", Font.PLAIN, 22));
		titulo.setBorder(new EmptyBorder(0, 0, 20, 0));

		JPanel form = new JPanel(new GridBagLayout());
		form.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		gbc.gridx = 0;

		txtFechaCreacion = crearCampoSoloLectura();
		txtNombreUsuario = crearCampoSoloLectura();
		txtDNI = crearCampoSoloLectura();

		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 4, 0);
		form.add(etiquetaConIcono("📅", "Fecha de Creación:"), gbc);
		gbc.gridy = 1;
		gbc.insets = new Insets(0, 0, 16, 0);
		form.add(txtFechaCreacion, gbc);

		gbc.gridy = 2;
		gbc.insets = new Insets(0, 0, 4, 0);
		form.add(etiquetaConIcono("👤", "Nombre de Usuario:"), gbc);
		gbc.gridy = 3;
		gbc.insets = new Insets(0, 0, 16, 0);
		form.add(txtNombreUsuario, gbc);

		gbc.gridy = 4;
		gbc.insets = new Insets(0, 0, 4, 0);
		form.add(etiquetaConIcono("🪪", "DNI:"), gbc);
		gbc.gridy = 5;
		gbc.insets = new Insets(0, 0, 0, 0);
		form.add(txtDNI, gbc);

		gbc.gridy = 6;
		gbc.weighty = 1.0;
		form.add(Box.createVerticalGlue(), gbc);

		p.add(titulo, BorderLayout.NORTH);
		p.add(form, BorderLayout.CENTER);
		return p;
	}

	private JPanel crearPanelPersonalizacion() {
		JPanel outer = new JPanel(new GridBagLayout());
		outer.setBackground(COLOR_FONDO_GRIS);

		JPanel formulario = new JPanel(new GridBagLayout());
		formulario.setBackground(Color.WHITE);
		formulario.setBorder(new EmptyBorder(25, 30, 25, 30));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		gbc.gridx = 0;

		JLabel lblTitulo = new JLabel("Configurar Intereses");
		lblTitulo.setFont(new Font("SansSerif", Font.PLAIN, 20));
		lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);

		comboTipoOfertas = comboTipo();
		comboCategoriaOfertas = comboCat();
		comboTipoRecomendaciones = comboTipo();
		comboCategoriaRecomendaciones = comboCat();

		btnGuardarIntereses = new JButton("Guardar Cambios");
		btnGuardarIntereses.setActionCommand(CMD_GUARDAR_INTERESES);
		estilizarBotonPrimario(btnGuardarIntereses);

		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 16, 0);
		formulario.add(lblTitulo, gbc);

		gbc.gridy = 1;
		gbc.insets = new Insets(0, 0, 6, 0);
		formulario.add(seccionLabel("Ofertas"), gbc);
		gbc.gridy = 2;
		gbc.insets = new Insets(0, 0, 8, 0);
		formulario.add(comboTipoOfertas, gbc);
		gbc.gridy = 3;
		formulario.add(comboCategoriaOfertas, gbc);

		gbc.gridy = 4;
		gbc.insets = new Insets(14, 0, 6, 0);
		formulario.add(seccionLabel("Recomendaciones"), gbc);
		gbc.gridy = 5;
		gbc.insets = new Insets(0, 0, 8, 0);
		formulario.add(comboTipoRecomendaciones, gbc);
		gbc.gridy = 6;
		formulario.add(comboCategoriaRecomendaciones, gbc);

		gbc.gridy = 7;
		gbc.insets = new Insets(20, 0, 0, 0);
		formulario.add(btnGuardarIntereses, gbc);

		outer.add(formulario, new GridBagConstraints());
		return outer;
	}

	private JPanel crearPanelTarjeta() {
		JPanel p = new JPanel(new BorderLayout());
		p.setBackground(Color.WHITE);
		p.setBorder(new EmptyBorder(30, 40, 30, 40));

		JLabel titulo = new JLabel("Tarjeta de Pago");
		titulo.setFont(new Font("SansSerif", Font.PLAIN, 22));
		titulo.setBorder(new EmptyBorder(0, 0, 20, 0));

		JPanel form = new JPanel(new GridBagLayout());
		form.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		gbc.gridx = 0;

		txtTarjetaActual = crearCampoSoloLectura();
		txtNuevaTarjeta = new JTextField();
		estilizarCampo(txtNuevaTarjeta);

		btnGuardarTarjeta = new JButton("Guardar Tarjeta");
		btnGuardarTarjeta.setActionCommand(CMD_GUARDAR_TARJETA);
		estilizarBotonPrimario(btnGuardarTarjeta);

		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 4, 0);
		form.add(etiquetaConIcono("💳", "Tarjeta registrada:"), gbc);
		gbc.gridy = 1;
		gbc.insets = new Insets(0, 0, 20, 0);
		form.add(txtTarjetaActual, gbc);
		gbc.gridy = 2;
		gbc.insets = new Insets(0, 0, 4, 0);
		form.add(etiqueta("Nueva tarjeta (16 dígitos):"), gbc);
		gbc.gridy = 3;
		gbc.insets = new Insets(0, 0, 20, 0);
		form.add(txtNuevaTarjeta, gbc);
		gbc.gridy = 4;
		gbc.insets = new Insets(0, 0, 0, 0);
		form.add(btnGuardarTarjeta, gbc);

		gbc.gridy = 5;
		gbc.weighty = 1.0;
		form.add(Box.createVerticalGlue(), gbc);

		p.add(titulo, BorderLayout.NORTH);
		p.add(form, BorderLayout.CENTER);
		return p;
	}

	private JComboBox<String> comboTipo() {
		JComboBox<String> c = new JComboBox<>(new String[] { "Seleccionar Tipo", "Intercambios", "Descuentos" });
		c.setFont(new Font("SansSerif", Font.PLAIN, 13));
		c.setBackground(Color.WHITE);
		return c;
	}

	private JComboBox<String> comboCat() {
		JComboBox<String> c = new JComboBox<>(new String[] { "Categoría" });
		c.setFont(new Font("SansSerif", Font.PLAIN, 13));
		c.setBackground(Color.WHITE);
		return c;
	}

	private JLabel seccionLabel(String texto) {
		JLabel l = new JLabel(texto);
		l.setFont(new Font("SansSerif", Font.PLAIN, 15));
		return l;
	}

	private JTextField crearCampoSoloLectura() {
		JTextField tf = new JTextField();
		tf.setEditable(false);
		tf.setBackground(COLOR_CAMPO_INFO);
		tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
		tf.setBorder(
				BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE_CAMPO, 1), new EmptyBorder(6, 8, 6, 8)));
		return tf;
	}

	private void estilizarCampo(JComponent campo) {
		campo.setFont(new Font("SansSerif", Font.PLAIN, 13));
		campo.setBorder(
				BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE_CAMPO, 1), new EmptyBorder(6, 8, 6, 8)));
	}

	private JLabel etiqueta(String texto) {
		JLabel l = new JLabel(texto);
		l.setFont(new Font("SansSerif", Font.PLAIN, 13));
		return l;
	}

	private JPanel etiquetaConIcono(String icono, String texto) {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
		p.setOpaque(false);
		JLabel lblIcono = new JLabel(icono);
		lblIcono.setFont(new Font("SansSerif", Font.PLAIN, 14));
		JLabel lbl = new JLabel(texto);
		lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
		p.add(lblIcono);
		p.add(lbl);
		return p;
	}

	private void estilizarBotonPrimario(JButton b) {
		b.setBackground(COLOR_AZUL);
		b.setForeground(Color.WHITE);
		b.setFont(new Font("SansSerif", Font.BOLD, 13));
		b.setFocusPainted(false);
		b.setOpaque(true);
		b.setBorderPainted(false);
		b.setBorder(new EmptyBorder(10, 20, 10, 20));
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
	}

	public void seleccionarSeccion(String nombreCard) {
		cardLayout.show(panelContenido, nombreCard);
		btnSeguridad.setBackground(CARD_SEGURIDAD.equals(nombreCard) ? COLOR_BTN_ACTIVO : COLOR_BTN_NORMAL);
		btnInfoCuenta.setBackground(CARD_INFO_CUENTA.equals(nombreCard) ? COLOR_BTN_ACTIVO : COLOR_BTN_NORMAL);
		btnPersonalizacion.setBackground(CARD_PERSONALIZACION.equals(nombreCard) ? COLOR_BTN_ACTIVO : COLOR_BTN_NORMAL);
		btnTarjeta.setBackground(CARD_TARJETA.equals(nombreCard) ? COLOR_BTN_ACTIVO : COLOR_BTN_NORMAL);
	}

	public void setFechaCreacion(String fecha) {
		txtFechaCreacion.setText(fecha);
	}

	public void setNombreUsuario(String nombre) {
		txtNombreUsuario.setText(nombre);
	}

	public void setDNI(String dni) {
		txtDNI.setText(dni);
	}

	public void rellenarCategorias(List<String> nombres) {
		comboCategoriaOfertas.removeAllItems();
		comboCategoriaRecomendaciones.removeAllItems();
		comboCategoriaOfertas.addItem("Categoría");
		comboCategoriaRecomendaciones.addItem("Categoría");
		for (String n : nombres) {
			comboCategoriaOfertas.addItem(n);
			comboCategoriaRecomendaciones.addItem(n);
		}
	}

	public void limpiarCamposContrasena() {
		txtContrasenaActual.setText("");
		txtNuevaContrasena.setText("");
		txtConfirmarContrasena.setText("");
	}

	public String getContrasenaActual() {
		return new String(txtContrasenaActual.getPassword());
	}

	public String getNuevaContrasena() {
		return new String(txtNuevaContrasena.getPassword());
	}

	public String getConfirmarContrasena() {
		return new String(txtConfirmarContrasena.getPassword());
	}

	public void setTarjetaActual(String mascara) {
		txtTarjetaActual.setText(mascara);
	}

	public String getNuevaTarjeta() {
		return txtNuevaTarjeta.getText().trim();
	}

	public void limpiarTarjeta() {
		txtNuevaTarjeta.setText("");
	}

	public String getTipoOfertasSeleccionado() {
		return (String) comboTipoOfertas.getSelectedItem();
	}

	public String getCategoriaOfertasSeleccionada() {
		return (String) comboCategoriaOfertas.getSelectedItem();
	}

	public String getTipoRecomendacionesSeleccionado() {
		return (String) comboTipoRecomendaciones.getSelectedItem();
	}

	public String getCategoriaRecomendacionesSeleccionada() {
		return (String) comboCategoriaRecomendaciones.getSelectedItem();
	}

	public void setControlador(ActionListener c) {
		this.controlador = c;
		btnSeguridad.addActionListener(c);
		btnInfoCuenta.addActionListener(c);
		btnPersonalizacion.addActionListener(c);
		btnTarjeta.addActionListener(c);
		btnCambiarContrasena.addActionListener(c);
		btnGuardarIntereses.addActionListener(c);
		btnGuardarTarjeta.addActionListener(c);
	}
}
