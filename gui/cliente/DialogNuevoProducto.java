package cliente;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Vista MVC del formulario "Subir un nuevo producto a mi cartera" Layout: panel
 * izquierdo con zona de imagen + panel derecho con formulario. PROHIBIDO: no
 * contiene lógica de negocio ni ActionListeners propios.
 */
public class DialogNuevoProducto extends JDialog {

	private static final long serialVersionUID = 1L;

	public static final String CMD_SELECCIONAR_IMAGEN = "SELECCIONAR_IMAGEN";
	public static final String CMD_SUBIR = "SUBIR_PRODUCTO_CARTERA";
	public static final String CMD_SUBIR_CON_VALORACION = "SUBIR_Y_SOLICITAR_VALORACION";

	private static final Color COLOR_FONDO = new Color(0xF0F0F0);
	private static final Color COLOR_IMG_BG = new Color(0xD8D8D8);
	private static final Color COLOR_VERDE = new Color(0x2E8B57);
	private static final Color COLOR_VERDE_OSCURO = new Color(0x1B5E35);
	private static final Color COLOR_BORDE = new Color(0xC8C8C8);
	private static final Color COLOR_GRIS_TEXTO = new Color(0x6C6C6C);

	private JPanel panelImagen;
	private JLabel lblImagenPreview;
	private JLabel lblTextoImagen;

	private JTextField txtNombre;
	private JTextArea txtDescripcion;
	private JComboBox<String> comboCategoria;

	private JButton btnSubir;
	private JButton btnSubirConValoracion;

	private String rutaImagenSeleccionada = "";

	public DialogNuevoProducto(Frame parent) {
		super(parent, "Subir producto a mi cartera", true);
		setSize(800, 600);
		setLocationRelativeTo(parent);
		setResizable(false);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(COLOR_FONDO);
		root.add(crearPanelImagen(), BorderLayout.WEST);
		root.add(crearPanelFormulario(), BorderLayout.CENTER);
		setContentPane(root);
	}

	private JPanel crearPanelImagen() {
		JPanel outer = new JPanel(new BorderLayout());
		outer.setBackground(COLOR_FONDO);
		outer.setBorder(new EmptyBorder(20, 20, 20, 10));
		outer.setPreferredSize(new Dimension(290, 0));

		panelImagen = new JPanel(new GridBagLayout());
		panelImagen.setBackground(COLOR_IMG_BG);
		panelImagen.setBorder(BorderFactory.createDashedBorder(COLOR_GRIS_TEXTO, 4, 4));
		panelImagen.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		JPanel contenido = new JPanel();
		contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
		contenido.setOpaque(false);

		lblImagenPreview = new JLabel("🖼", SwingConstants.CENTER);
		lblImagenPreview.setFont(new Font("SansSerif", Font.PLAIN, 60));
		lblImagenPreview.setAlignmentX(CENTER_ALIGNMENT);

		lblTextoImagen = new JLabel("<html><center>Arrastra tus fotos aquí<br>o haz clic para subir</center></html>",
				SwingConstants.CENTER);
		lblTextoImagen.setFont(new Font("SansSerif", Font.PLAIN, 13));
		lblTextoImagen.setForeground(COLOR_GRIS_TEXTO);
		lblTextoImagen.setAlignmentX(CENTER_ALIGNMENT);

		contenido.add(lblImagenPreview);
		contenido.add(Box.createVerticalStrut(10));
		contenido.add(lblTextoImagen);

		panelImagen.add(contenido, new GridBagConstraints());
		outer.add(panelImagen, BorderLayout.CENTER);
		return outer;
	}

	private JPanel crearPanelFormulario() {
		JPanel outer = new JPanel(new BorderLayout());
		outer.setBackground(COLOR_FONDO);
		outer.setBorder(new EmptyBorder(20, 10, 20, 20));

		JPanel form = new JPanel(new GridBagLayout());
		form.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		gbc.gridx = 0;

		txtNombre = new JTextField();
		estilizarCampo(txtNombre);

		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 4, 0);
		form.add(etiqueta("Nombre del Producto"), gbc);
		gbc.gridy = 1;
		gbc.insets = new Insets(0, 0, 16, 0);
		form.add(txtNombre, gbc);

		txtDescripcion = new JTextArea(8, 20);
		txtDescripcion.setFont(new Font("SansSerif", Font.PLAIN, 13));
		txtDescripcion.setLineWrap(true);
		txtDescripcion.setWrapStyleWord(true);
		txtDescripcion.setBorder(
				BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(6, 8, 6, 8)));
		JScrollPane scrollDesc = new JScrollPane(txtDescripcion);
		scrollDesc.setBorder(null);

		gbc.gridy = 2;
		gbc.insets = new Insets(0, 0, 4, 0);
		form.add(etiqueta("Descripción"), gbc);
		gbc.gridy = 3;
		gbc.weighty = 1.0;
		gbc.fill = GridBagConstraints.BOTH;
		gbc.insets = new Insets(0, 0, 16, 0);
		form.add(scrollDesc, gbc);

		comboCategoria = new JComboBox<>(new String[] { "Seleccionar categoría" });
		comboCategoria.setFont(new Font("SansSerif", Font.PLAIN, 13));
		comboCategoria.setBackground(Color.WHITE);

		gbc.gridy = 4;
		gbc.weighty = 0;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(0, 0, 4, 0);
		form.add(etiqueta("Categoría"), gbc);
		gbc.gridy = 5;
		gbc.insets = new Insets(0, 0, 20, 0);
		form.add(comboCategoria, gbc);

		btnSubir = new JButton("Subir Producto");
		btnSubir.setActionCommand(CMD_SUBIR);
		estilizarBoton(btnSubir, COLOR_VERDE, Color.WHITE);

		btnSubirConValoracion = new JButton("Subir Producto y Solicitar Valoración (coste: — €)");
		btnSubirConValoracion.setActionCommand(CMD_SUBIR_CON_VALORACION);
		estilizarBoton(btnSubirConValoracion, COLOR_VERDE_OSCURO, Color.WHITE);
		btnSubirConValoracion.setFont(new Font("SansSerif", Font.BOLD, 12));

		JPanel panelBotones = new JPanel(new GridLayout(1, 2, 10, 0));
		panelBotones.setOpaque(false);
		panelBotones.add(btnSubir);
		panelBotones.add(btnSubirConValoracion);

		gbc.gridy = 6;
		gbc.insets = new Insets(0, 0, 0, 0);
		form.add(panelBotones, gbc);

		outer.add(form, BorderLayout.CENTER);
		return outer;
	}

	private JLabel etiqueta(String texto) {
		JLabel l = new JLabel(texto);
		l.setFont(new Font("SansSerif", Font.PLAIN, 13));
		return l;
	}

	private void estilizarCampo(JComponent c) {
		c.setFont(new Font("SansSerif", Font.PLAIN, 13));
		c.setBorder(BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(6, 8, 6, 8)));
	}

	private void estilizarBoton(JButton b, Color fondo, Color letra) {
		b.setBackground(fondo);
		b.setForeground(letra);
		b.setFont(new Font("SansSerif", Font.BOLD, 13));
		b.setFocusPainted(false);
		b.setOpaque(true);
		b.setBorderPainted(false);
		b.setBorder(new EmptyBorder(10, 12, 10, 12));
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
	}

	public void rellenarCategorias(List<String> nombres) {
		comboCategoria.removeAllItems();
		comboCategoria.addItem("Seleccionar categoría");
		for (String n : nombres)
			comboCategoria.addItem(n);
	}

	public void setCostoValoracion(float coste) {
		btnSubirConValoracion.setText(String.format("Subir Producto y Solicitar Valoración (coste: %.0f €)", coste));
	}

	public void mostrarImagenSeleccionada(String ruta) {
		this.rutaImagenSeleccionada = ruta;
		String nombreArchivo = ruta.contains("\\") ? ruta.substring(ruta.lastIndexOf('\\') + 1)
				: ruta.substring(ruta.lastIndexOf('/') + 1);
		lblTextoImagen.setText("<html><center>Imagen seleccionada:<br><b>" + nombreArchivo + "</b></center></html>");
		lblImagenPreview.setText("✅");
	}

	public void limpiarFormulario() {
		txtNombre.setText("");
		txtDescripcion.setText("");
		comboCategoria.setSelectedIndex(0);
		rutaImagenSeleccionada = "";
		lblImagenPreview.setText("🖼");
		lblTextoImagen.setText("<html><center>Arrastra tus fotos aquí<br>o haz clic para subir</center></html>");
	}

	public String getNombreProducto() {
		return txtNombre.getText().trim();
	}

	public String getDescripcion() {
		return txtDescripcion.getText().trim();
	}

	public String getCategoriaSeleccionada() {
		return (String) comboCategoria.getSelectedItem();
	}

	public String getRutaImagen() {
		return rutaImagenSeleccionada;
	}

	public JPanel getPanelImagen() {
		return panelImagen;
	}

	public void setControlador(ActionListener c) {
		btnSubir.addActionListener(c);
		btnSubirConValoracion.addActionListener(c);
		panelImagen.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				c.actionPerformed(new ActionEvent(panelImagen, ActionEvent.ACTION_PERFORMED, CMD_SELECCIONAR_IMAGEN));
			}
		});
	}
}
