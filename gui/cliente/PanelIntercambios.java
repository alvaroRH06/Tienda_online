package cliente;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

import enums.EstadoObjeto;
import productos.ObjetoIntercambio;

/**
 * Vista MVC del catálogo de intercambios. No contiene lógica de negocio ni
 * ActionListeners propios — todo se delega al ControladorIntercambios mediante
 * setControlador().
 */
public class PanelIntercambios extends JPanel {

	private static final long serialVersionUID = 1L;

	public static final String CMD_CARTERA = "CARTERA";
	public static final String CMD_NUEVO_INTERCAMBIO = "NUEVO_INTERCAMBIO";
	public static final String CMD_BUSCAR = "BUSCAR";
	public static final String CMD_FILTRAR = "FILTRAR";
	public static final String CMD_VER_DETALLES = "VER_DETALLES_";
	public static final String CMD_REALIZAR_OFERTA = "REALIZAR_OFERTA_";

	private static final Color COLOR_FONDO = new Color(0xFDF5E6);
	private static final Color COLOR_OSCURO = new Color(0x2B2B2B);
	private static final Color COLOR_DORADO = new Color(0xC8A44A);
	private static final Color COLOR_BORDE = new Color(0xC8C8C8);
	private static final Color COLOR_GRIS_TEXTO = new Color(0x6C6C6C);

	private static final Color EST_PERFECTO = new Color(0x2E8B57);
	private static final Color EST_MUY_BUENO = new Color(0x4CAF50);
	private static final Color EST_USO_LIGERO = new Color(0xFFC107);
	private static final Color EST_USO_EVIDENTE = new Color(0xFF9800);
	private static final Color EST_MUY_USADO = new Color(0xF44336);
	private static final Color EST_DANIADO = new Color(0x7B0000);

	private static final String PLACEHOLDER = "Busca entre más de 15000 productos en el catálogo de intercambios";

	private JButton btnCartera;
	private JButton btnNuevoIntercambio;
	private JTextField txtBusqueda;
	private JButton btnBuscar;

	private JButton btnFiltroCategoria;
	private JButton btnFiltroEstado;
	private JTextField txtPrecioMin;
	private JTextField txtPrecioMax;
	private JComboBox<String> comboOrden;
	private JPopupMenu popupCategorias;
	private JPopupMenu popupEstados;
	private final List<JCheckBoxMenuItem> checksCategorias = new ArrayList<>();
	private final List<JCheckBoxMenuItem> checksEstados = new ArrayList<>();

	private JPanel panelGrid;

	private ActionListener controlador;

	public PanelIntercambios() {
		setLayout(new BorderLayout(0, 10));
		setBackground(COLOR_FONDO);
		setBorder(new EmptyBorder(15, 20, 15, 20));

		add(crearPanelSuperior(), BorderLayout.NORTH);
		add(crearPanelContenido(), BorderLayout.CENTER);
	}

	private JPanel crearPanelSuperior() {
		JPanel p = new JPanel(new BorderLayout());
		p.setOpaque(false);
		p.setBorder(new EmptyBorder(0, 0, 10, 0));

		btnCartera = new JButton("Cartera de productos");
		btnCartera.setActionCommand(CMD_CARTERA);
		estilizarBoton(btnCartera, COLOR_OSCURO, Color.WHITE, true);
		btnCartera.setPreferredSize(new Dimension(210, 60));

		btnNuevoIntercambio = new JButton("Realizar un nuevo intercambio");
		btnNuevoIntercambio.setActionCommand(CMD_NUEVO_INTERCAMBIO);
		estilizarBoton(btnNuevoIntercambio, COLOR_DORADO, Color.WHITE, true);
		btnNuevoIntercambio.setFont(new Font("SansSerif", Font.BOLD, 16));

		p.add(btnCartera, BorderLayout.WEST);
		p.add(btnNuevoIntercambio, BorderLayout.EAST);
		return p;
	}

	private JPanel crearPanelContenido() {
		JPanel p = new JPanel(new BorderLayout(0, 10));
		p.setOpaque(false);

		JPanel barra = new JPanel(new BorderLayout(0, 8));
		barra.setOpaque(false);
		barra.add(crearBarraBusqueda(), BorderLayout.NORTH);
		barra.add(crearBarraFiltros(), BorderLayout.SOUTH);

		panelGrid = new JPanel(new GridLayout(0, 3, 12, 12));
		panelGrid.setBackground(COLOR_FONDO);

		JScrollPane scroll = new JScrollPane(panelGrid);
		scroll.setBorder(null);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		scroll.getViewport().setBackground(COLOR_FONDO);

		p.add(barra, BorderLayout.NORTH);
		p.add(scroll, BorderLayout.CENTER);
		return p;
	}

	private JPanel crearBarraBusqueda() {
		JPanel p = new JPanel(new BorderLayout(6, 0));
		p.setBackground(Color.WHITE);
		p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1, true),
				new EmptyBorder(6, 12, 6, 12)));

		txtBusqueda = new JTextField(PLACEHOLDER);
		txtBusqueda.setFont(new Font("SansSerif", Font.PLAIN, 13));
		txtBusqueda.setForeground(COLOR_GRIS_TEXTO);
		txtBusqueda.setBorder(null);
		txtBusqueda.setActionCommand(CMD_BUSCAR);
		txtBusqueda.addFocusListener(new FocusAdapter() {
			public void focusGained(FocusEvent e) {
				if (PLACEHOLDER.equals(txtBusqueda.getText())) {
					txtBusqueda.setText("");
					txtBusqueda.setForeground(Color.BLACK);
				}
			}

			public void focusLost(FocusEvent e) {
				if (txtBusqueda.getText().isEmpty()) {
					txtBusqueda.setText(PLACEHOLDER);
					txtBusqueda.setForeground(COLOR_GRIS_TEXTO);
				}
			}
		});

		btnBuscar = new JButton("🔍");
		btnBuscar.setActionCommand(CMD_BUSCAR);
		btnBuscar.setBorder(null);
		btnBuscar.setContentAreaFilled(false);
		btnBuscar.setFocusPainted(false);
		btnBuscar.setFont(new Font("SansSerif", Font.PLAIN, 15));
		btnBuscar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		p.add(txtBusqueda, BorderLayout.CENTER);
		p.add(btnBuscar, BorderLayout.EAST);
		return p;
	}

	private JPanel crearBarraFiltros() {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
		p.setOpaque(false);

		btnFiltroCategoria = crearBotonFiltro("Categorías ▾");
		popupCategorias = new JPopupMenu();
		String[] nombresCategoria = { "Complementos de juego", "Protección y archivo", "Transporte y Viaje",
				"Mobiliario de Colección", "Iluminación Temática", "Modelismo y Pintura", "Decoración de Pared",
				"Dados y Azar" };
		for (String nombre : nombresCategoria) {
			JCheckBoxMenuItem item = new JCheckBoxMenuItem(nombre);
			item.addActionListener(ev -> notificarFiltro());
			checksCategorias.add(item);
			popupCategorias.add(item);
		}
		btnFiltroCategoria
				.addActionListener(e -> popupCategorias.show(btnFiltroCategoria, 0, btnFiltroCategoria.getHeight()));

		btnFiltroEstado = crearBotonFiltro("Estado ▾");
		popupEstados = new JPopupMenu();
		String[] etiquetasEstado = { "Perfecto", "Muy bueno", "Uso ligero", "Uso evidente", "Muy usado", "Dañado" };
		Color[] coloresEstado = { EST_PERFECTO, EST_MUY_BUENO, EST_USO_LIGERO, EST_USO_EVIDENTE, EST_MUY_USADO,
				EST_DANIADO };
		for (int i = 0; i < etiquetasEstado.length; i++) {
			JCheckBoxMenuItem item = new JCheckBoxMenuItem(etiquetasEstado[i]);
			item.setForeground(coloresEstado[i]);
			item.addActionListener(ev -> notificarFiltro());
			checksEstados.add(item);
			popupEstados.add(item);
		}
		btnFiltroEstado.addActionListener(e -> popupEstados.show(btnFiltroEstado, 0, btnFiltroEstado.getHeight()));

		JLabel lblPrecio = new JLabel("Precio estimado");
		lblPrecio.setFont(new Font("SansSerif", Font.PLAIN, 13));
		txtPrecioMin = crearCampoPrecio("10");
		txtPrecioMax = crearCampoPrecio("150");
		JLabel sep = new JLabel("€ –");
		sep.setFont(new Font("SansSerif", Font.PLAIN, 13));

		comboOrden = new JComboBox<>(new String[] { "Ordenar por", "Estado (ascendente)", "Estado (descendente)",
				"Precio (ascendente)", "Precio (descendente)" });
		comboOrden.setFont(new Font("SansSerif", Font.PLAIN, 13));
		comboOrden.setBackground(Color.WHITE);
		comboOrden.addActionListener(e -> notificarFiltro());

		p.add(btnFiltroCategoria);
		p.add(btnFiltroEstado);
		p.add(lblPrecio);
		p.add(txtPrecioMin);
		p.add(sep);
		p.add(txtPrecioMax);
		p.add(comboOrden);
		return p;
	}

	private JButton crearBotonFiltro(String texto) {
		JButton b = new JButton(texto);
		b.setFont(new Font("SansSerif", Font.PLAIN, 13));
		b.setBackground(Color.WHITE);
		b.setFocusPainted(false);
		b.setOpaque(true);
		b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(5, 10, 5, 10)));
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return b;
	}

	private JTextField crearCampoPrecio(String valor) {
		JTextField tf = new JTextField(valor, 4);
		tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
		tf.setHorizontalAlignment(JTextField.CENTER);
		tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(4, 6, 4, 6)));
		tf.addActionListener(e -> notificarFiltro());
		return tf;
	}

	private JPanel crearTarjetaProducto(ObjetoIntercambio obj) {
		JPanel card = new JPanel(new BorderLayout(0, 8));
		card.setBackground(Color.WHITE);
		card.setBorder(
				BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(10, 10, 10, 10)));

		JPanel imgPanel = new JPanel();
		imgPanel.setBackground(new Color(0xEEEEEE));
		imgPanel.setBorder(new LineBorder(COLOR_BORDE, 1));
		imgPanel.setPreferredSize(new Dimension(0, 90));
		card.add(imgPanel, BorderLayout.NORTH);

		JPanel info = new JPanel();
		info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
		info.setOpaque(false);

		JLabel lblNombre = new JLabel("<html><b>" + obj.getNombre() + "</b></html>");
		lblNombre.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblNombre.setAlignmentX(LEFT_ALIGNMENT);

		JLabel lblDesc = new JLabel(
				"<html><body style='width:150px;color:#6C6C6C'>" + obj.getDescripcion() + "</body></html>");
		lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblDesc.setAlignmentX(LEFT_ALIGNMENT);

		String catNombre = obj.getCategorias().isEmpty() ? "Sin categoría" : obj.getCategorias().get(0).getNombre();
		JLabel lblCat = crearBadge("Categoría: " + catNombre, new Color(0x555555), Color.WHITE);
		JLabel lblEstado = crearBadge("Estado: " + etiquetaEstado(obj.getEstadoObjeto()),
				colorParaEstado(obj.getEstadoObjeto()), Color.WHITE);
		JLabel lblPrecio = crearBadge(String.format("Precio Estimado %.2f $", obj.getPrecio()), COLOR_OSCURO,
				Color.WHITE);

		info.add(lblNombre);
		info.add(Box.createVerticalStrut(4));
		info.add(lblDesc);
		info.add(Box.createVerticalStrut(8));
		info.add(lblCat);
		info.add(Box.createVerticalStrut(3));
		info.add(lblEstado);
		info.add(Box.createVerticalStrut(3));
		info.add(lblPrecio);
		card.add(info, BorderLayout.CENTER);

		JPanel botonesPanel = new JPanel(new GridLayout(1, 2, 6, 0));
		botonesPanel.setOpaque(false);

		JButton btnDetalle = new JButton("Ver Detalles");
		btnDetalle.setActionCommand(CMD_VER_DETALLES + obj.getID());
		estilizarBoton(btnDetalle, new Color(0xDDDDDD), Color.BLACK, false);

		JButton btnOferta = new JButton("Realizar Oferta");
		btnOferta.setActionCommand(CMD_REALIZAR_OFERTA + obj.getID());
		estilizarBoton(btnOferta, COLOR_OSCURO, Color.WHITE, true);

		if (controlador != null) {
			btnDetalle.addActionListener(controlador);
			btnOferta.addActionListener(controlador);
		}

		botonesPanel.add(btnDetalle);
		botonesPanel.add(btnOferta);
		card.add(botonesPanel, BorderLayout.SOUTH);

		return card;
	}

	private JLabel crearBadge(String texto, Color fondo, Color letra) {
		JLabel l = new JLabel(texto);
		l.setFont(new Font("SansSerif", Font.PLAIN, 11));
		l.setForeground(letra);
		l.setBackground(fondo);
		l.setOpaque(true);
		l.setBorder(new EmptyBorder(3, 7, 3, 7));
		l.setAlignmentX(LEFT_ALIGNMENT);
		return l;
	}

	private void estilizarBoton(JButton b, Color fondo, Color letra, boolean negrita) {
		b.setBackground(fondo);
		b.setForeground(letra);
		b.setFont(new Font("SansSerif", negrita ? Font.BOLD : Font.PLAIN, 13));
		b.setFocusPainted(false);
		b.setOpaque(true);
		b.setBorderPainted(false);
		b.setBorder(new EmptyBorder(8, 16, 8, 16));
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
	}

	private Color colorParaEstado(EstadoObjeto e) {
		if (e == EstadoObjeto.Perfecto)
			return EST_PERFECTO;
		if (e == EstadoObjeto.MuyBueno)
			return EST_MUY_BUENO;
		if (e == EstadoObjeto.UsoLigero)
			return EST_USO_LIGERO;
		if (e == EstadoObjeto.UsoEvidente)
			return EST_USO_EVIDENTE;
		if (e == EstadoObjeto.MuyUsado)
			return EST_MUY_USADO;
		if (e == EstadoObjeto.Dañado)
			return EST_DANIADO;
		return COLOR_GRIS_TEXTO;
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
		return e == null ? "Desconocido" : e.name();
	}

	public void actualizarProductos(List<ObjetoIntercambio> productos) {
		panelGrid.removeAll();
		if (productos == null || productos.isEmpty()) {
			panelGrid.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 30));
			JLabel lbl = new JLabel("No se encontraron productos de intercambio.");
			lbl.setFont(new Font("SansSerif", Font.ITALIC, 14));
			lbl.setForeground(COLOR_GRIS_TEXTO);
			panelGrid.add(lbl);
		} else {
			panelGrid.setLayout(new GridLayout(0, 3, 12, 12));
			for (ObjetoIntercambio obj : productos) {
				panelGrid.add(crearTarjetaProducto(obj));
			}
		}
		panelGrid.revalidate();
		panelGrid.repaint();
	}

	public String getTextoBusqueda() {
		String t = txtBusqueda.getText().trim();
		return PLACEHOLDER.equals(t) ? "" : t;
	}

	public List<String> getCategoriasSeleccionadas() {
		List<String> sel = new ArrayList<>();
		for (JCheckBoxMenuItem cb : checksCategorias) {
			if (cb.isSelected())
				sel.add(cb.getText());
		}
		return sel;
	}

	public List<EstadoObjeto> getEstadosSeleccionados() {
		EstadoObjeto[] vals = { EstadoObjeto.Perfecto, EstadoObjeto.MuyBueno, EstadoObjeto.UsoLigero,
				EstadoObjeto.UsoEvidente, EstadoObjeto.MuyUsado, EstadoObjeto.Dañado };
		List<EstadoObjeto> sel = new ArrayList<>();
		for (int i = 0; i < checksEstados.size(); i++) {
			if (checksEstados.get(i).isSelected())
				sel.add(vals[i]);
		}
		return sel;
	}

	public double getPrecioMin() {
		try {
			return Double.parseDouble(txtPrecioMin.getText().trim());
		} catch (NumberFormatException ex) {
			return 0;
		}
	}

	public double getPrecioMax() {
		try {
			return Double.parseDouble(txtPrecioMax.getText().trim());
		} catch (NumberFormatException ex) {
			return Double.MAX_VALUE;
		}
	}

	public String getOrdenSeleccionado() {
		return (String) comboOrden.getSelectedItem();
	}

	public void setControlador(ActionListener c) {
		this.controlador = c;
		btnCartera.addActionListener(c);
		btnNuevoIntercambio.addActionListener(c);
		btnBuscar.addActionListener(c);
		txtBusqueda.addActionListener(c);
	}

	private void notificarFiltro() {
		if (controlador != null) {
			controlador.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, CMD_FILTRAR));
		}
	}
}
