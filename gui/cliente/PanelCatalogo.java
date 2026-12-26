package cliente;

import util.FotoUtil;
import catalogos.CatalogoTienda;
import productos.ProductoTienda;
import sistema.Sistema;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Vista MVC del panel "Catálogo de Tienda". Muestra un grid de productos con
 * filtros de búsqueda, categoría, precio, valoración y ordenación. Puro MVC:
 * sin lógica de negocio.
 */
public class PanelCatalogo extends JPanel {

	private static final long serialVersionUID = 1L;

	public static final String CMD_BUSCAR = "CAT_BUSCAR";
	public static final String CMD_FILTRAR = "CAT_FILTRAR";
	public static final String CMD_VER_DETALLES = "CAT_VER_DETALLES_";
	public static final String CMD_AÑADIR_CARRITO = "CAT_AÑADIR_CARRITO_";

	public static final String ORD_PUNTUACION = "Puntuación";
	public static final String ORD_COMENTARIOS = "Número de comentarios";
	public static final String ORD_VENTAS = "Número de ventas";
	public static final String ORD_AZ = "Alfabético (A-Z)";
	public static final String ORD_ZA = "Alfabético (Z-A)";

	private static final Color COLOR_FONDO = new Color(0xF4F4F4);
	private static final Color COLOR_CARD = Color.WHITE;
	private static final Color COLOR_BORDE = new Color(0xDDDDDD);
	private static final Color COLOR_OSCURO = new Color(0x2B2B2B);
	private static final Color COLOR_BADGE = new Color(0xEEEEEE);
	private static final Color COLOR_ESTRELLAS = new Color(0xFFAA00);
	private static final Color COLOR_GRIS_TEXTO = new Color(0x6C6C6C);
	private static final Color COLOR_IMG_BG = new Color(0xDDDDDD);
	private static final Color COLOR_BTN_LIGHT = new Color(0xF0F0F0);

	private JTextField txtBusqueda;
	private JButton btnBuscar;
	private JButton btnCategoria;
	private JButton btnPrecio;
	private JButton btnValoracion;
	private JButton btnOrdenar;
	private JPanel panelGrid;

	private JPopupMenu popupCategorias;
	private JPopupMenu popupPrecio;
	private JPopupMenu popupValoracion;
	private JPopupMenu popupOrden;

	private final List<JCheckBoxMenuItem> checksCategorias = new ArrayList<>();
	private JSpinner spinPrecioMin;
	private JSpinner spinPrecioMax;
	private JRadioButtonMenuItem[] radiosValoracion;
	private JRadioButtonMenuItem[] radiosOrden;

	private ActionListener controlador;

	public PanelCatalogo() {
		setLayout(new BorderLayout());
		setBackground(COLOR_FONDO);

		add(crearBarraFiltros(), BorderLayout.NORTH);
		add(crearAreaProductos(), BorderLayout.CENTER);
	}

	private JPanel crearBarraFiltros() {
		JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
		barra.setBackground(Color.WHITE);
		barra.setBorder(new MatteBorder(0, 0, 1, 0, COLOR_BORDE));

		txtBusqueda = new JTextField(28);
		txtBusqueda.setFont(new Font("SansSerif", Font.PLAIN, 13));
		txtBusqueda.setBorder(
				BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(5, 8, 5, 8)));
		txtBusqueda.setActionCommand(CMD_BUSCAR);

		btnBuscar = new JButton("🔍");
		btnBuscar.setActionCommand(CMD_BUSCAR);
		btnBuscar.setFont(new Font("SansSerif", Font.PLAIN, 14));
		btnBuscar.setFocusPainted(false);
		btnBuscar.setContentAreaFilled(false);
		btnBuscar.setBorderPainted(false);
		btnBuscar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		btnCategoria = botonFiltro("Categoría ▾");
		btnPrecio = botonFiltro("Precio ▾");
		btnValoracion = botonFiltro("Valoración ▾");
		btnOrdenar = botonFiltro("Ordenar por ▾");

		popupCategorias = crearPopupCategorias();
		popupPrecio = crearPopupPrecio();
		popupValoracion = crearPopupValoracion();
		popupOrden = crearPopupOrden();

		btnCategoria.addActionListener(e -> popupCategorias.show(btnCategoria, 0, btnCategoria.getHeight()));
		btnPrecio.addActionListener(e -> popupPrecio.show(btnPrecio, 0, btnPrecio.getHeight()));
		btnValoracion.addActionListener(e -> popupValoracion.show(btnValoracion, 0, btnValoracion.getHeight()));
		btnOrdenar.addActionListener(e -> popupOrden.show(btnOrdenar, 0, btnOrdenar.getHeight()));

		barra.add(txtBusqueda);
		barra.add(btnBuscar);
		barra.add(Box.createHorizontalStrut(6));
		barra.add(btnCategoria);
		barra.add(btnPrecio);
		barra.add(btnValoracion);
		barra.add(btnOrdenar);

		return barra;
	}

	private JPopupMenu crearPopupCategorias() {
		JPopupMenu popup = new JPopupMenu();
		List<productos.Categoria> cats = Sistema.getInstancia().getCategorias();
		for (productos.Categoria cat : cats) {
			JCheckBoxMenuItem item = new JCheckBoxMenuItem(cat.getNombre());
			item.addActionListener(e -> disparar(CMD_FILTRAR));
			checksCategorias.add(item);
			popup.add(item);
		}
		return popup;
	}

	private JPopupMenu crearPopupPrecio() {
		JPopupMenu popup = new JPopupMenu();
		JPanel p = new JPanel(new GridLayout(2, 2, 8, 4));
		p.setBorder(new EmptyBorder(8, 12, 8, 12));
		p.setOpaque(false);

		spinPrecioMin = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));
		spinPrecioMax = new JSpinner(new SpinnerNumberModel(1000, 0, 100000, 1));
		formatSpinner(spinPrecioMin);
		formatSpinner(spinPrecioMax);

		spinPrecioMin.addChangeListener(e -> disparar(CMD_FILTRAR));
		spinPrecioMax.addChangeListener(e -> disparar(CMD_FILTRAR));

		p.add(etiqueta("Mín (€):"));
		p.add(etiqueta("Máx (€):"));
		p.add(spinPrecioMin);
		p.add(spinPrecioMax);
		popup.add(p);
		return popup;
	}

	private JPopupMenu crearPopupValoracion() {
		JPopupMenu popup = new JPopupMenu();
		ButtonGroup grupo = new ButtonGroup();
		String[] opciones = { "Cualquier valoración", "★★★★★ (5 estrellas)", "★★★★  (≥ 4)", "★★★   (≥ 3)",
				"★★    (≥ 2)", "★     (≥ 1)" };
		radiosValoracion = new JRadioButtonMenuItem[opciones.length];
		for (int i = 0; i < opciones.length; i++) {
			JRadioButtonMenuItem r = new JRadioButtonMenuItem(opciones[i]);
			if (i == 0)
				r.setSelected(true);
			grupo.add(r);
			radiosValoracion[i] = r;
			r.addActionListener(e -> disparar(CMD_FILTRAR));
			popup.add(r);
		}
		return popup;
	}

	private JPopupMenu crearPopupOrden() {
		JPopupMenu popup = new JPopupMenu();
		ButtonGroup grupo = new ButtonGroup();
		String[] opciones = { ORD_PUNTUACION, ORD_COMENTARIOS, ORD_VENTAS, ORD_AZ, ORD_ZA };
		radiosOrden = new JRadioButtonMenuItem[opciones.length];
		for (int i = 0; i < opciones.length; i++) {
			JRadioButtonMenuItem r = new JRadioButtonMenuItem(opciones[i]);
			if (i == 0)
				r.setSelected(true);
			grupo.add(r);
			radiosOrden[i] = r;
			r.addActionListener(e -> disparar(CMD_FILTRAR));
			popup.add(r);
		}
		return popup;
	}

	private JScrollPane crearAreaProductos() {
		panelGrid = new JPanel(new WrapLayout(WrapLayout.LEFT, 12, 12));
		panelGrid.setBackground(COLOR_FONDO);
		panelGrid.setBorder(new EmptyBorder(14, 16, 14, 16));

		JScrollPane scroll = new JScrollPane(panelGrid);
		scroll.setBorder(null);
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		scroll.setBackground(COLOR_FONDO);
		return scroll;
	}

	public void actualizarProductos(List<ProductoTienda> productos) {
		panelGrid.removeAll();
		for (ProductoTienda p : productos) {
			panelGrid.add(crearTarjetaProducto(p));
		}
		panelGrid.revalidate();
		panelGrid.repaint();
	}

	private JPanel crearTarjetaProducto(ProductoTienda p) {
		JPanel card = new JPanel(new BorderLayout(0, 0));
		card.setBackground(COLOR_CARD);
		card.setBorder(new LineBorder(COLOR_BORDE, 1));
		card.setPreferredSize(new Dimension(200, 295));

		JPanel imgPanel = new JPanel(new BorderLayout());
		imgPanel.setBackground(COLOR_IMG_BG);
		imgPanel.setPreferredSize(new Dimension(0, 95));
		ImageIcon iconProd = FotoUtil.cargar(p.getFoto(), 200, 95);
		JLabel imgLabel = iconProd != null ? new JLabel(iconProd, SwingConstants.CENTER)
				: new JLabel("✕", SwingConstants.CENTER);
		if (iconProd == null) {
			imgLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
			imgLabel.setForeground(new Color(0xAAAAAA));
		}
		imgPanel.add(imgLabel, BorderLayout.CENTER);

		JPanel info = new JPanel();
		info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
		info.setBackground(COLOR_CARD);
		info.setBorder(new EmptyBorder(8, 8, 4, 8));

		JLabel lblNombre = new JLabel("<html><b>" + trunc(p.getNombre(), 22) + "</b></html>");
		lblNombre.setFont(new Font("SansSerif", Font.BOLD, 12));
		lblNombre.setAlignmentX(LEFT_ALIGNMENT);

		JLabel lblDesc = new JLabel(
				"<html><span style='color:#6C6C6C'>" + trunc(p.getDescripcion(), 55) + "</span></html>");
		lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblDesc.setAlignmentX(LEFT_ALIGNMENT);

		JLabel lblBadge = new JLabel(primeraCat(p));
		lblBadge.setFont(new Font("SansSerif", Font.PLAIN, 10));
		lblBadge.setBackground(COLOR_BADGE);
		lblBadge.setOpaque(true);
		lblBadge.setBorder(new EmptyBorder(2, 6, 2, 6));
		lblBadge.setAlignmentX(LEFT_ALIGNMENT);

		JLabel lblPrecio = new JLabel(String.format("$%.2f", p.getPrecio()));
		lblPrecio.setFont(new Font("SansSerif", Font.BOLD, 14));
		lblPrecio.setForeground(COLOR_OSCURO);
		lblPrecio.setAlignmentX(LEFT_ALIGNMENT);

		JLabel lblStars = new JLabel(estrellas(p.getValoracionMedia()));
		lblStars.setFont(new Font("SansSerif", Font.PLAIN, 13));
		lblStars.setForeground(COLOR_ESTRELLAS);
		lblStars.setAlignmentX(LEFT_ALIGNMENT);

		info.add(lblNombre);
		info.add(Box.createVerticalStrut(3));
		info.add(lblDesc);
		info.add(Box.createVerticalStrut(6));
		info.add(lblBadge);
		info.add(Box.createVerticalStrut(6));
		info.add(lblPrecio);
		info.add(Box.createVerticalStrut(3));
		info.add(lblStars);

		JPanel botones = new JPanel(new GridLayout(1, 2, 4, 0));
		botones.setBackground(COLOR_CARD);
		botones.setBorder(new EmptyBorder(0, 8, 8, 8));

		String uid = p.getID().toString();

		JButton btnVer = new JButton("Ver Detalles");
		btnVer.setActionCommand(CMD_VER_DETALLES + uid);
		estilizarBtnVer(btnVer);
		if (controlador != null)
			btnVer.addActionListener(controlador);

		JButton btnCarrito = new JButton("Añadir al Carrito");
		btnCarrito.setActionCommand(CMD_AÑADIR_CARRITO + uid);
		estilizarBtnCarrito(btnCarrito);
		if (controlador != null)
			btnCarrito.addActionListener(controlador);

		botones.add(btnVer);
		botones.add(btnCarrito);

		card.add(imgPanel, BorderLayout.NORTH);
		card.add(info, BorderLayout.CENTER);
		card.add(botones, BorderLayout.SOUTH);
		return card;
	}

	private JButton botonFiltro(String texto) {
		JButton b = new JButton(texto);
		b.setFont(new Font("SansSerif", Font.PLAIN, 12));
		b.setFocusPainted(false);
		b.setBackground(Color.WHITE);
		b.setForeground(COLOR_OSCURO);
		b.setBorder(new LineBorder(COLOR_BORDE, 1));
		b.setOpaque(true);
		b.setPreferredSize(new Dimension(130, 30));
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return b;
	}

	private void estilizarBtnVer(JButton b) {
		b.setFont(new Font("SansSerif", Font.PLAIN, 10));
		b.setFocusPainted(false);
		b.setBackground(COLOR_BTN_LIGHT);
		b.setForeground(COLOR_OSCURO);
		b.setOpaque(true);
		b.setBorderPainted(false);
		b.setBorder(new EmptyBorder(5, 4, 5, 4));
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
	}

	private void estilizarBtnCarrito(JButton b) {
		b.setFont(new Font("SansSerif", Font.BOLD, 10));
		b.setFocusPainted(false);
		b.setBackground(COLOR_OSCURO);
		b.setForeground(Color.WHITE);
		b.setOpaque(true);
		b.setBorderPainted(false);
		b.setBorder(new EmptyBorder(5, 4, 5, 4));
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
	}

	private void formatSpinner(JSpinner s) {
		((JSpinner.DefaultEditor) s.getEditor()).getTextField().setColumns(6);
	}

	private JLabel etiqueta(String t) {
		JLabel l = new JLabel(t);
		l.setFont(new Font("SansSerif", Font.PLAIN, 12));
		return l;
	}

	private String trunc(String s, int max) {
		return s != null && s.length() > max ? s.substring(0, max) + "…" : s;
	}

	private String primeraCat(ProductoTienda p) {
		return p.getCategorias().isEmpty() ? "Categoría" : p.getCategorias().get(0).getNombre();
	}

	private String estrellas(float val) {
		int n = Math.round(val);
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < 5; i++)
			sb.append(i < n ? "★" : "☆");
		return sb.toString();
	}

	private void disparar(String cmd) {
		if (controlador != null) {
			controlador.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, cmd));
		}
	}

	public String getTextoBusqueda() {
		return txtBusqueda.getText().trim();
	}

	public List<String> getCategoriasSeleccionadas() {
		List<String> sel = new ArrayList<>();
		for (JCheckBoxMenuItem c : checksCategorias) {
			if (c.isSelected())
				sel.add(c.getText());
		}
		return sel;
	}

	public double getPrecioMin() {
		return ((Number) spinPrecioMin.getValue()).doubleValue();
	}

	public double getPrecioMax() {
		return ((Number) spinPrecioMax.getValue()).doubleValue();
	}

	public int getValoracionMinima() {
		if (radiosValoracion == null)
			return 0;
		for (int i = 1; i < radiosValoracion.length; i++) {
			if (radiosValoracion[i].isSelected())
				return 6 - i;
		}
		return 0;
	}

	public String getOrdenSeleccionado() {
		if (radiosOrden == null)
			return ORD_PUNTUACION;
		for (JRadioButtonMenuItem r : radiosOrden) {
			if (r.isSelected())
				return r.getText();
		}
		return ORD_PUNTUACION;
	}

	public void setControlador(ActionListener c) {
		this.controlador = c;
		txtBusqueda.addActionListener(c);
		btnBuscar.addActionListener(c);
	}
}
