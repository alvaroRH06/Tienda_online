package cliente;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

import enums.EstadoObjeto;
import intercambios.Intercambio;
import intercambios.Oferta;
import productos.ObjetoIntercambio;

/**
 * Vista MVC del diálogo "Ofertas para tu producto". Se abre desde PanelCartera
 * cuando el cliente pulsa "Ver Ofertas" en una tarjeta con estado
 * Intercambiandose.
 */
public class DialogVerOfertas extends JDialog {

	private static final long serialVersionUID = 1L;

	public static final String CMD_VER_DETALLES_OFERTA = "VER_DETALLES_OFERTA_";
	public static final String CMD_ACEPTAR_OFERTA = "ACEPTAR_OFERTA_";
	public static final String CMD_RECHAZAR_OFERTA = "RECHAZAR_OFERTA_";

	private static final Color COLOR_VERDE = new Color(0x2E8B57);
	private static final Color COLOR_ROJO = new Color(0xC0392B);
	private static final Color COLOR_BORDE = new Color(0xC8C8C8);
	private static final Color COLOR_IMG_BG = new Color(0xE0E0E0);
	private static final Color COLOR_GRIS_TEXTO = new Color(0x6C6C6C);

	private final Intercambio intercambio;
	private JPanel panelLista;
	private ActionListener controlador;

	/**
	 * @param parent      ventana padre (para centrar el diálogo)
	 * @param intercambio intercambio cuyas ofertas se van a mostrar
	 */
	public DialogVerOfertas(Frame parent, Intercambio intercambio) {
		super(parent, true);
		this.intercambio = intercambio;

		setUndecorated(true);
		setSize(700, 480);
		setLocationRelativeTo(parent);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(Color.WHITE);
		root.setBorder(new LineBorder(new Color(0x33AA33), 2));

		root.add(crearCabecera(), BorderLayout.NORTH);
		root.add(crearScrollLista(), BorderLayout.CENTER);

		setContentPane(root);
	}

	private JPanel crearCabecera() {
		String nombreProd = intercambio.getObjetoPrincipal().getNombre();
		String tituloTexto = "Ofertas para tu producto \""
				+ (nombreProd.length() > 20 ? nombreProd.substring(0, 20) + "..." : nombreProd) + "\":";

		JPanel cabecera = new JPanel(new BorderLayout());
		cabecera.setBackground(Color.WHITE);
		cabecera.setBorder(new EmptyBorder(12, 16, 10, 12));

		JLabel lblTitulo = new JLabel(tituloTexto);
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));

		JButton btnCerrar = new JButton("✕");
		btnCerrar.setFont(new Font("SansSerif", Font.BOLD, 13));
		btnCerrar.setBackground(new Color(0xDDDDDD));
		btnCerrar.setFocusPainted(false);
		btnCerrar.setBorderPainted(false);
		btnCerrar.setOpaque(true);
		btnCerrar.setPreferredSize(new Dimension(32, 32));
		btnCerrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnCerrar.addActionListener(e -> dispose());

		cabecera.add(lblTitulo, BorderLayout.CENTER);
		cabecera.add(btnCerrar, BorderLayout.EAST);

		JPanel wrapper = new JPanel(new BorderLayout());
		wrapper.setBackground(Color.WHITE);
		wrapper.add(cabecera, BorderLayout.CENTER);
		wrapper.add(new JSeparator(), BorderLayout.SOUTH);
		return wrapper;
	}

	private JScrollPane crearScrollLista() {
		panelLista = new JPanel();
		panelLista.setLayout(new BoxLayout(panelLista, BoxLayout.Y_AXIS));
		panelLista.setBackground(Color.WHITE);

		JScrollPane scroll = new JScrollPane(panelLista);
		scroll.setBorder(null);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		return scroll;
	}

	private void cargarOfertas(List<Oferta> ofertas) {
		panelLista.removeAll();

		if (ofertas == null || ofertas.isEmpty()) {
			JLabel lbl = new JLabel("No hay ofertas para este producto todavía.");
			lbl.setFont(new Font("SansSerif", Font.ITALIC, 14));
			lbl.setForeground(COLOR_GRIS_TEXTO);
			lbl.setBorder(new EmptyBorder(30, 20, 30, 20));
			panelLista.add(lbl);
		} else {
			for (int i = 0; i < ofertas.size(); i++) {
				panelLista.add(crearTarjetaOferta(ofertas.get(i), i));
				if (i < ofertas.size() - 1) {
					panelLista.add(new JSeparator());
				}
			}
		}
		panelLista.revalidate();
		panelLista.repaint();
	}

	private JPanel crearTarjetaOferta(Oferta oferta, int indice) {
		JPanel card = new JPanel(new BorderLayout(12, 0));
		card.setBackground(Color.WHITE);
		card.setBorder(new EmptyBorder(12, 16, 12, 16));
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));
		card.setAlignmentX(LEFT_ALIGNMENT);

		JPanel imgPanel = new JPanel(new BorderLayout());
		imgPanel.setBackground(COLOR_IMG_BG);
		imgPanel.setBorder(new LineBorder(COLOR_BORDE, 1));
		imgPanel.setPreferredSize(new Dimension(80, 80));
		JLabel imgLabel = new JLabel("✕", SwingConstants.CENTER);
		imgLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
		imgLabel.setForeground(new Color(0x999999));
		imgPanel.add(imgLabel, BorderLayout.CENTER);
		card.add(imgPanel, BorderLayout.WEST);

		card.add(crearInfoOferta(oferta), BorderLayout.CENTER);

		card.add(crearBotonesOferta(indice), BorderLayout.EAST);

		return card;
	}

	private JPanel crearInfoOferta(Oferta oferta) {
		JPanel info = new JPanel();
		info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
		info.setOpaque(false);

		String nombre = "Sin productos ofertados";
		String cat = "—";
		String precio = "0";
		String estado = "—";

		if (!oferta.getObjetosOfertados().isEmpty()) {
			ObjetoIntercambio obj = oferta.getObjetosOfertados().get(0);
			nombre = obj.getNombre();
			cat = obj.getCategorias().isEmpty() ? "Sin categoría" : obj.getCategorias().get(0).getNombre();
			precio = String.format("%.0f", obj.getPrecio());
			estado = etiquetaEstado(obj.getEstadoObjeto());
		}

		JLabel lblNombre = infoLabel(nombre, true);
		JLabel lblCat = infoLabel("Categoría: " + cat, false);
		JLabel lblPrecio = infoLabel("Precio Estimado: $" + precio, false);
		JLabel lblEstado = infoLabel("Estado: " + estado, false);

		info.add(lblNombre);
		info.add(Box.createVerticalStrut(3));
		info.add(lblCat);
		info.add(Box.createVerticalStrut(2));
		info.add(lblPrecio);
		info.add(Box.createVerticalStrut(2));
		info.add(lblEstado);

		return info;
	}

	private JPanel crearBotonesOferta(int indice) {
		JPanel p = new JPanel(new GridLayout(3, 1, 0, 5));
		p.setOpaque(false);
		p.setPreferredSize(new Dimension(165, 0));

		JButton btnDetalles = botonOferta("Detalles del Producto", CMD_VER_DETALLES_OFERTA + indice,
				new Color(0xDDDDDD), Color.BLACK);
		JButton btnAceptar = botonOferta("Aceptar", CMD_ACEPTAR_OFERTA + indice, COLOR_VERDE, Color.WHITE);
		JButton btnRechazar = botonOferta("Rechazar", CMD_RECHAZAR_OFERTA + indice, COLOR_ROJO, Color.WHITE);

		p.add(btnDetalles);
		p.add(btnAceptar);
		p.add(btnRechazar);
		return p;
	}

	private JButton botonOferta(String texto, String cmd, Color fondo, Color letra) {
		JButton b = new JButton(texto);
		b.setActionCommand(cmd);
		b.setBackground(fondo);
		b.setForeground(letra);
		b.setFont(new Font("SansSerif", Font.BOLD, 12));
		b.setFocusPainted(false);
		b.setOpaque(true);
		b.setBorderPainted(false);
		b.setBorder(new EmptyBorder(4, 8, 4, 8));
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		if (controlador != null)
			b.addActionListener(controlador);
		return b;
	}

	private JLabel infoLabel(String texto, boolean negrita) {
		JLabel l = new JLabel(texto);
		l.setFont(new Font("SansSerif", negrita ? Font.BOLD : Font.PLAIN, 12));
		l.setAlignmentX(LEFT_ALIGNMENT);
		return l;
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

	public Intercambio getIntercambio() {
		return intercambio;
	}

	/** Recarga las tarjetas después de que el controlador modifique una oferta. */
	public void refrescarOfertas() {
		cargarOfertas(intercambio.getOfertas());
	}

	/**
	 * Enlaza el controlador y carga las tarjetas (que necesitan el listener).
	 * Llamar siempre ANTES de setVisible(true).
	 */
	public void setControlador(ActionListener c) {
		this.controlador = c;
		cargarOfertas(intercambio.getOfertas());
	}
}
