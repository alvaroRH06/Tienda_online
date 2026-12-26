package cliente;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.swing.*;
import javax.swing.border.*;

import enums.EstadoObjeto;
import enums.EstadoObjetoMiCartera;
import productos.ObjetoIntercambio;

/**
 * Vista MVC del panel "Cartera de productos" del cliente. Muestra los objetos
 * de intercambio propios del cliente con botones que varían según el
 * EstadoObjetoMiCartera de cada producto.
 */
public class PanelCartera extends JPanel {

	private static final long serialVersionUID = 1L;

	public static final String CMD_SUBIR_PRODUCTO = "SUBIR_PRODUCTO";
	public static final String CMD_BUSCAR = "BUSCAR_CARTERA";
	public static final String CMD_FILTRAR = "FILTRAR_CARTERA";
	public static final String CMD_VER_DETALLES = "VER_DETALLES_CARTERA_";
	public static final String CMD_VER_OFERTAS = "VER_OFERTAS_";
	public static final String CMD_PUBLICAR_INTERCAMBIO = "PUBLICAR_INTERCAMBIO_";
	public static final String CMD_SOLICITAR_TASACION = "SOLICITAR_TASACION_";

	private static final Color COLOR_FONDO = new Color(0xFDF5E6);
	private static final Color COLOR_OSCURO = new Color(0x2B2B2B);
	private static final Color COLOR_AZUL = new Color(0x3A7BD5);
	private static final Color COLOR_VERDE = new Color(0x2E8B57);
	private static final Color COLOR_NARANJA = new Color(0xD35400);
	private static final Color COLOR_BORDE = new Color(0xC8C8C8);
	private static final Color COLOR_GRIS_TEXTO = new Color(0x6C6C6C);

	private static final Color EST_PERFECTO = new Color(0x2E8B57);
	private static final Color EST_MUY_BUENO = new Color(0x4CAF50);
	private static final Color EST_USO_LIGERO = new Color(0xFFC107);
	private static final Color EST_USO_EVIDENTE = new Color(0xFF9800);
	private static final Color EST_MUY_USADO = new Color(0xF44336);
	private static final Color EST_DANIADO = new Color(0x7B0000);

	private static final String PLACEHOLDER = "Busca entre todos los productos que tienes en tu cartera";

	private JButton btnCartera;
	private JButton btnSubirProducto;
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

	private Set<UUID> idsConOfertasNuevas = java.util.Collections.emptySet();

	private ActionListener controlador;

	public PanelCartera() {
		setLayout(new BorderLayout(0, 10));
		setBackground(COLOR_FONDO);
		setBorder(new EmptyBorder(15, 20, 15, 20));

		add(crearPanelSuperior(), BorderLayout.NORTH);
		add(crearPanelContenido(), BorderLayout.CENTER);
	}

	private JPanel crearPanelSuperior() {
		JPanel p = new JPanel(new BorderLayout(10, 0));
		p.setOpaque(false);
		p.setBorder(new EmptyBorder(0, 0, 10, 0));

		btnCartera = new JButton("Cartera de productos");
		btnCartera.setEnabled(false);
		estilizarBoton(btnCartera, COLOR_OSCURO, Color.WHITE, true);
		btnCartera.setPreferredSize(new Dimension(210, 60));

		btnSubirProducto = new JButton("Subir un nuevo producto a mi cartera");
		btnSubirProducto.setActionCommand(CMD_SUBIR_PRODUCTO);
		estilizarBoton(btnSubirProducto, COLOR_AZUL, Color.WHITE, true);
		btnSubirProducto.setFont(new Font("SansSerif", Font.BOLD, 15));

		p.add(btnCartera, BorderLayout.WEST);
		p.add(btnSubirProducto, BorderLayout.CENTER);
		return p;
	}

	private JPanel crearPanelContenido() {
		JPanel p = new JPanel(new BorderLayout(0, 10));
		p.setOpaque(false);

		JPanel barra = new JPanel(new BorderLayout(0, 8));
		barra.setOpaque(false);
		barra.add(crearBarraBusqueda(), BorderLayout.NORTH);
		barra.add(crearBarraFiltros(), BorderLayout.SOUTH);

		panelGrid = new JPanel(new GridLayout(0, 5, 10, 10));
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
		for (String nombre : new String[] { "Complementos de juego", "Protección y archivo", "Transporte y Viaje",
				"Mobiliario de Colección", "Iluminación Temática", "Modelismo y Pintura", "Decoración de Pared",
				"Dados y Azar" }) {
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
		txtPrecioMin = crearCampoPrecio("0");
		txtPrecioMax = crearCampoPrecio("999");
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
		JPanel card = new JPanel(new BorderLayout(0, 6));
		card.setBackground(Color.WHITE);
		card.setBorder(
				BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(10, 10, 10, 10)));

		JPanel imgPanel = new JPanel();
		imgPanel.setBackground(new Color(0xEEEEEE));
		imgPanel.setBorder(new LineBorder(COLOR_BORDE, 1));
		imgPanel.setPreferredSize(new Dimension(0, 85));
		card.add(imgPanel, BorderLayout.NORTH);

		JPanel info = new JPanel();
		info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
		info.setOpaque(false);

		JLabel lblNombre = new JLabel("<html><b>" + obj.getNombre() + "</b></html>");
		lblNombre.setFont(new Font("SansSerif", Font.BOLD, 12));
		lblNombre.setAlignmentX(LEFT_ALIGNMENT);

		JLabel lblDesc = new JLabel(
				"<html><body style='width:110px;color:#6C6C6C'>" + obj.getDescripcion() + "</body></html>");
		lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 10));
		lblDesc.setAlignmentX(LEFT_ALIGNMENT);

		String catNombre = obj.getCategorias().isEmpty() ? "Sin categoría" : obj.getCategorias().get(0).getNombre();
		JLabel lblCat = crearBadge("Categoría: " + catNombre, new Color(0x555555), Color.WHITE);

		EstadoObjeto est = obj.getEstadoObjeto();
		String textoEstado = (est == EstadoObjeto.NoValorado) ? "Desconocido" : etiquetaEstado(est);
		Color colorEstado = (est == EstadoObjeto.NoValorado) ? COLOR_GRIS_TEXTO : colorParaEstado(est);
		JLabel lblEstado = crearBadge("Estado: " + textoEstado, colorEstado, Color.WHITE);

		JLabel lblPrecio = crearBadge(String.format("Precio Estimado %.2f $", obj.getPrecio()), COLOR_OSCURO,
				Color.WHITE);

		info.add(lblNombre);
		info.add(Box.createVerticalStrut(3));
		info.add(lblDesc);
		info.add(Box.createVerticalStrut(6));
		info.add(lblCat);
		info.add(Box.createVerticalStrut(3));
		info.add(lblEstado);
		info.add(Box.createVerticalStrut(3));
		info.add(lblPrecio);
		card.add(info, BorderLayout.CENTER);

		card.add(crearZonaBotones(obj), BorderLayout.SOUTH);
		return card;
	}

	/**
	 * Zona inferior de cada tarjeta: botones o badge según EstadoObjetoMiCartera.
	 */
	private JPanel crearZonaBotones(ObjetoIntercambio obj) {
		JPanel zona = new JPanel();
		UUID id = obj.getID();
		EstadoObjetoMiCartera estado = obj.getEstadoEnCartera();

		switch (estado) {

		case SinPedirValoracion: {
			zona.setLayout(new GridLayout(1, 2, 6, 0));
			zona.setOpaque(false);
			zona.add(crearBotonAccion("Ver Detalles", CMD_VER_DETALLES + id, new Color(0xDDDDDD), Color.BLACK, false));
			zona.add(crearBotonAccion("Solicitar Valoración", CMD_SOLICITAR_TASACION + id, COLOR_VERDE, Color.WHITE,
					true));
			break;
		}

		case PendienteValorar: {
			zona.setLayout(new BorderLayout());
			zona.setOpaque(false);
			zona.add(crearBadgeBoton("Pendiente de Valoración", COLOR_NARANJA), BorderLayout.CENTER);
			break;
		}

		case ValoradoSinIntercambio: {
			zona.setLayout(new GridLayout(2, 1, 0, 4));
			zona.setOpaque(false);
			zona.add(crearBotonAccion("<html><center>Valorado (apto para solicitar intercambio)</center></html>",
					CMD_PUBLICAR_INTERCAMBIO + id, COLOR_VERDE, Color.WHITE, true));
			zona.add(crearBotonAccion("Ver Ofertas", CMD_VER_OFERTAS + id, COLOR_OSCURO, Color.WHITE, true));
			break;
		}

		case Intercambiandose: {
			zona.setLayout(new GridLayout(1, 2, 6, 0));
			zona.setOpaque(false);
			zona.add(crearBotonAccion("Ver Detalles", CMD_VER_DETALLES + id, new Color(0xDDDDDD), Color.BLACK, false));
			// Botón "Ver Ofertas" con punto rojo si hay nuevas ofertas sin leer
			boolean hayNuevas = idsConOfertasNuevas.contains(id);
			JButton btnOfertas = crearBotonAccion("Ver Ofertas", CMD_VER_OFERTAS + id, COLOR_OSCURO, Color.WHITE, true);
			if (hayNuevas) {
				btnOfertas.setText("<html>Ver Ofertas <font color='red'>●</font></html>");
			}
			zona.add(btnOfertas);
			break;
		}

		case Intercambiado: {
			zona.setLayout(new BorderLayout());
			zona.setOpaque(false);
			zona.add(crearBadgeBoton("Intercambiado ✓", COLOR_VERDE), BorderLayout.CENTER);
			break;
		}

		default: {
			zona.setOpaque(false);
			break;
		}
		}

		return zona;
	}

	private JButton crearBotonAccion(String texto, String cmd, Color fondo, Color letra, boolean negrita) {
		JButton b = new JButton(texto);
		b.setActionCommand(cmd);
		b.setBackground(fondo);
		b.setForeground(letra);
		b.setFont(new Font("SansSerif", negrita ? Font.BOLD : Font.PLAIN, 11));
		b.setFocusPainted(false);
		b.setOpaque(true);
		b.setBorderPainted(false);
		b.setBorder(new EmptyBorder(6, 4, 6, 4));
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		if (controlador != null) {
			b.addActionListener(controlador);
		}
		return b;
	}

	/** JLabel con aspecto de botón desactivado usado para estados sin acción. */
	private JLabel crearBadgeBoton(String texto, Color fondo) {
		JLabel l = new JLabel(texto, SwingConstants.CENTER);
		l.setFont(new Font("SansSerif", Font.BOLD, 11));
		l.setForeground(Color.WHITE);
		l.setBackground(fondo);
		l.setOpaque(true);
		l.setBorder(new EmptyBorder(8, 6, 8, 6));
		return l;
	}

	private JLabel crearBadge(String texto, Color fondo, Color letra) {
		JLabel l = new JLabel(texto);
		l.setFont(new Font("SansSerif", Font.PLAIN, 10));
		l.setForeground(letra);
		l.setBackground(fondo);
		l.setOpaque(true);
		l.setBorder(new EmptyBorder(3, 6, 3, 6));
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

	/**
	 * Refresca el grid con la lista de objetos dada.
	 * 
	 * @param objetos          productos a mostrar
	 * @param idsNuevasOfertas IDs cuyos botones "Ver Ofertas" mostrarán punto rojo
	 */
	public void actualizarCartera(List<ObjetoIntercambio> objetos, Set<UUID> idsNuevasOfertas) {
		this.idsConOfertasNuevas = (idsNuevasOfertas != null) ? idsNuevasOfertas : java.util.Collections.emptySet();

		panelGrid.removeAll();
		if (objetos == null || objetos.isEmpty()) {
			panelGrid.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 30));
			JLabel lbl = new JLabel("Tu cartera está vacía. ¡Sube tu primer producto!");
			lbl.setFont(new Font("SansSerif", Font.ITALIC, 14));
			lbl.setForeground(COLOR_GRIS_TEXTO);
			panelGrid.add(lbl);
		} else {
			panelGrid.setLayout(new GridLayout(0, 5, 10, 10));
			for (ObjetoIntercambio obj : objetos) {
				panelGrid.add(crearTarjetaProducto(obj));
			}
		}
		panelGrid.revalidate();
		panelGrid.repaint();
	}

	/** Sobrecarga sin notificaciones de ofertas nuevas. */
	public void actualizarCartera(List<ObjetoIntercambio> objetos) {
		actualizarCartera(objetos, null);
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
		btnSubirProducto.addActionListener(c);
		btnBuscar.addActionListener(c);
		txtBusqueda.addActionListener(c);
	}

	private void notificarFiltro() {
		if (controlador != null) {
			controlador.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, CMD_FILTRAR));
		}
	}
}
