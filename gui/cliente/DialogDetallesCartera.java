package cliente;

import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.*;

import enums.EstadoObjeto;
import intercambios.Intercambio;
import productos.ObjetoIntercambio;

/**
 * Vista MVC del diálogo de detalles de un producto de la cartera Se abre desde
 * PanelCartera al pulsar "Ver Detalles" en un producto con estado
 * Intercambiandose. Muestra datos del intercambio y permite retirarlo.
 */
public class DialogDetallesCartera extends JDialog {

	private static final long serialVersionUID = 1L;

	public static final String CMD_RETIRAR_OFERTA = "RETIRAR_OFERTA_CARTERA";
	public static final String CMD_CERRAR = "CERRAR_DETALLES_CARTERA";

	private static final Color COLOR_FONDO = new Color(0x2D2D2D);
	private static final Color COLOR_TEXTO = Color.WHITE;
	private static final Color COLOR_TEXTO_GRIS = new Color(0xCCCCCC);
	private static final Color COLOR_ROJO = new Color(0xC0392B);
	private static final Color COLOR_VERDE = new Color(0x27AE60);

	private JButton btnRetirar;
	private JButton btnCerrar;

	/**
	 * @param parent      ventana padre
	 * @param obj         objeto de intercambio cuyos detalles se muestran
	 * @param intercambio intercambio activo asociado al objeto (puede ser null si
	 *                    el estado no es Intercambiandose)
	 */
	public DialogDetallesCartera(Frame parent, ObjetoIntercambio obj, Intercambio intercambio) {
		super(parent, true);
		setUndecorated(true);
		setSize(490, 420);
		setLocationRelativeTo(parent);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(COLOR_FONDO);
		root.setBorder(new LineBorder(new Color(0x555555), 1));

		root.add(crearCabecera(), BorderLayout.NORTH);
		root.add(crearContenido(obj, intercambio), BorderLayout.CENTER);
		root.add(crearPieBotones(obj, intercambio), BorderLayout.SOUTH);

		setContentPane(root);
	}

	private JPanel crearCabecera() {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
		p.setBackground(COLOR_FONDO);

		btnCerrar = new JButton("✕");
		btnCerrar.setActionCommand(CMD_CERRAR);
		btnCerrar.setBackground(new Color(0x555555));
		btnCerrar.setForeground(Color.WHITE);
		btnCerrar.setFont(new Font("SansSerif", Font.BOLD, 12));
		btnCerrar.setFocusPainted(false);
		btnCerrar.setBorderPainted(false);
		btnCerrar.setOpaque(true);
		btnCerrar.setPreferredSize(new Dimension(28, 28));
		btnCerrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnCerrar.addActionListener(e -> dispose());

		p.add(btnCerrar);
		return p;
	}

	private JPanel crearContenido(ObjetoIntercambio obj, Intercambio intercambio) {
		JPanel p = new JPanel(new GridBagLayout());
		p.setBackground(COLOR_FONDO);
		p.setBorder(new EmptyBorder(0, 30, 15, 30));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		gbc.gridx = 0;
		gbc.insets = new Insets(10, 0, 0, 0);

		String descripcion = obj.getDescripcion() != null ? obj.getDescripcion() : "Sin descripción";
		gbc.gridy = 0;
		p.add(filaIcono("ℹ", "Descripción del Producto:", descripcion, true), gbc);

		String precio = String.format("%.2f€", obj.getPrecio());
		gbc.gridy = 1;
		p.add(filaIcono("€", "Precio Estimado: " + precio, null, false), gbc);

		String textoEstado = "Estado: " + etiquetaEstado(obj.getEstadoObjeto());
		gbc.gridy = 2;
		p.add(filaIconoColor("✔", textoEstado, COLOR_VERDE), gbc);

		String cat = obj.getCategorias().isEmpty() ? "Sin categoría" : obj.getCategorias().get(0).getNombre();
		gbc.gridy = 3;
		p.add(filaIcono("▶", "Categoría: " + cat, null, false), gbc);

		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		String fechaFin = (intercambio != null && intercambio.getFechafin() != null)
				? intercambio.getFechafin().format(fmt)
				: "XX/XX/XXXX";
		gbc.gridy = 4;
		p.add(filaIcono("📅", "Fecha Final del Intercambio: " + fechaFin, null, false), gbc);

		String fechaPub = (obj.getFechaTasacion() != null)
				? obj.getFechaTasacion().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
				: "XX/XX/XXXX";
		gbc.gridy = 5;
		p.add(filaIcono("📅", "Fecha de Publicación: " + fechaPub, null, false), gbc);

		return p;
	}

	private JPanel crearPieBotones(ObjetoIntercambio obj, Intercambio intercambio) {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 15));
		p.setBackground(COLOR_FONDO);

		btnRetirar = new JButton("✕  Retirar Oferta");
		btnRetirar.setActionCommand(CMD_RETIRAR_OFERTA);
		btnRetirar.setBackground(COLOR_ROJO);
		btnRetirar.setForeground(Color.WHITE);
		btnRetirar.setFont(new Font("SansSerif", Font.BOLD, 14));
		btnRetirar.setFocusPainted(false);
		btnRetirar.setOpaque(true);
		btnRetirar.setBorderPainted(false);
		btnRetirar.setBorder(new EmptyBorder(10, 20, 10, 20));
		btnRetirar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		if (intercambio == null) {
			btnRetirar.setEnabled(false);
			btnRetirar.setToolTipText("No hay intercambio activo para retirar.");
		}

		p.add(btnRetirar);
		return p;
	}

	private JPanel filaIcono(String icono, String textoLabel, String textoSub, boolean negrita) {
		JPanel fila = new JPanel(new BorderLayout(12, 2));
		fila.setBackground(COLOR_FONDO);

		JLabel lblIcono = new JLabel(icono);
		lblIcono.setFont(new Font("SansSerif", Font.PLAIN, 18));
		lblIcono.setForeground(COLOR_TEXTO_GRIS);
		lblIcono.setVerticalAlignment(SwingConstants.TOP);
		lblIcono.setPreferredSize(new Dimension(28, 0));

		JPanel textos = new JPanel();
		textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
		textos.setBackground(COLOR_FONDO);

		JLabel lblPrincipal = new JLabel(textoLabel);
		lblPrincipal.setFont(new Font("SansSerif", negrita ? Font.BOLD : Font.PLAIN, 14));
		lblPrincipal.setForeground(COLOR_TEXTO);

		textos.add(lblPrincipal);
		if (textoSub != null && !textoSub.isEmpty()) {
			JLabel lblSub = new JLabel("<html><body style='width:360px'>" + textoSub + "</body></html>");
			lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
			lblSub.setForeground(COLOR_TEXTO_GRIS);
			textos.add(Box.createVerticalStrut(3));
			textos.add(lblSub);
		}

		fila.add(lblIcono, BorderLayout.WEST);
		fila.add(textos, BorderLayout.CENTER);
		return fila;
	}

	private JPanel filaIconoColor(String icono, String texto, Color colorTexto) {
		JPanel fila = new JPanel(new BorderLayout(12, 0));
		fila.setBackground(COLOR_FONDO);

		JLabel lblIcono = new JLabel(icono);
		lblIcono.setFont(new Font("SansSerif", Font.PLAIN, 18));
		lblIcono.setForeground(colorTexto);
		lblIcono.setPreferredSize(new Dimension(28, 0));

		JLabel lblTexto = new JLabel(texto);
		lblTexto.setFont(new Font("SansSerif", Font.BOLD, 14));
		lblTexto.setForeground(colorTexto);

		fila.add(lblIcono, BorderLayout.WEST);
		fila.add(lblTexto, BorderLayout.CENTER);
		return fila;
	}

	private String etiquetaEstado(EstadoObjeto e) {
		if (e == EstadoObjeto.Perfecto)
			return "Perfecto";
		if (e == EstadoObjeto.MuyBueno)
			return "Muy Bueno";
		if (e == EstadoObjeto.UsoLigero)
			return "Uso Ligero";
		if (e == EstadoObjeto.UsoEvidente)
			return "Uso Evidente";
		if (e == EstadoObjeto.MuyUsado)
			return "Muy Usado";
		if (e == EstadoObjeto.Dañado)
			return "Dañado";
		return "No valorado";
	}

	public void setControlador(ActionListener c) {
		btnRetirar.addActionListener(c);

	}
}
