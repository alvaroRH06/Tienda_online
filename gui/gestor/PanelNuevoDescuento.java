package gestor;

import catalogos.CatalogoTienda;
import descuentos.*;
import productos.Categoria;
import productos.ProductoTienda;
import sistema.Sistema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Panel para crear un nuevo descuento. Campos comunes: seleccion de producto o
 * categoria, descripcion, fecha inicio, fecha fin. Campos especificos por tipo
 * (gestionados con CardLayout): - Rebajas (DescuentoFijoPorcentaje): valor,
 * tipo fijo/porcentaje - Umbral de gastos (DescuentoUmbral): umbral minimo,
 * valor descuento, tipo fijo/porcentaje - X por Y (DescuentoXporY): valor X,
 * valor Y - Regalo (DescuentoXRegalo): producto regalado (combo del catalogo)
 */
public class PanelNuevoDescuento extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final String TIPO_REBAJAS = "Rebajas";
	private static final String TIPO_UMBRAL = "Umbral de gastos";
	private static final String TIPO_XPORY = "X por Y";
	private static final String TIPO_REGALO = "Regalo";
	private JComboBox<String> comboProductoOCategoria;
	private JTextField campoDescripcion;
	private JTextField campoFechaInicio;
	private JTextField campoFechaFin;
	private JComboBox<String> comboTipo;
	private JPanel panelEspecifico;
	private CardLayout cardEspecifico;
	private JTextField campoValorRebaja;
	private JRadioButton rbFijo;
	private JRadioButton rbPorcentaje;
	private JTextField campoUmbral;
	private JTextField campoValorUmbral;
	private JRadioButton rbUmbralFijo;
	private JRadioButton rbUmbralPorcentaje;
	private JTextField campoX;
	private JTextField campoY;
	private JComboBox<ProductoTienda> comboRegalo;
	private JButton btnPublicar;

	/**
	 * Construye el formulario de nuevo descuento.
	 */
	public PanelNuevoDescuento() {
		this.setLayout(new BorderLayout(0, 10));
		this.setBackground(Color.WHITE);
		this.setBorder(new EmptyBorder(15, 15, 15, 15));
		JLabel titulo = new JLabel("Subir Nuevo descuento");
		titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
		titulo.setBorder(new EmptyBorder(0, 0, 5, 0));
		this.add(titulo, BorderLayout.NORTH);
		JScrollPane scroll = new JScrollPane(construirFormulario());
		scroll.setBorder(BorderFactory.createEmptyBorder());
		this.add(scroll, BorderLayout.CENTER);
		btnPublicar = new JButton("Publicar descuento");
		btnPublicar.setFont(new Font("SansSerif", Font.BOLD, 13));
		btnPublicar.setBackground(new Color(34, 160, 70));
		btnPublicar.setForeground(Color.WHITE);
		btnPublicar.setOpaque(true);
		btnPublicar.setBorderPainted(false);
		btnPublicar.setFocusPainted(false);
		btnPublicar.setPreferredSize(new Dimension(0, 38));
		btnPublicar.setActionCommand("PUBLICAR_DESCUENTO");
		this.add(btnPublicar, BorderLayout.SOUTH);
	}

	private JPanel construirFormulario() {
		JPanel formulario = new JPanel();
		formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
		formulario.setBackground(Color.WHITE);
		formulario.setBorder(new EmptyBorder(5, 0, 5, 0));

		formulario.add(construirComboProductoCategoria());
		formulario.add(Box.createVerticalStrut(8));

		campoDescripcion = crearCampo("Descripción del descuento");
		formulario.add(campoDescripcion);
		formulario.add(Box.createVerticalStrut(8));

		JPanel filaFechas = new JPanel(new GridLayout(1, 2, 10, 0));
		filaFechas.setOpaque(false);
		filaFechas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
		filaFechas.setAlignmentX(Component.LEFT_ALIGNMENT);
		campoFechaInicio = crearCampo("Fecha inicio (dd/MM/yyyy)");
		campoFechaFin = crearCampo("Fecha fin (dd/MM/yyyy)");
		campoFechaInicio.setMaximumSize(null);
		campoFechaFin.setMaximumSize(null);
		filaFechas.add(campoFechaInicio);
		filaFechas.add(campoFechaFin);
		formulario.add(filaFechas);
		formulario.add(Box.createVerticalStrut(8));

		JLabel lblTipo = new JLabel("Tipo de descuento");
		lblTipo.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblTipo.setAlignmentX(Component.LEFT_ALIGNMENT);
		formulario.add(lblTipo);
		formulario.add(Box.createVerticalStrut(3));

		comboTipo = new JComboBox<>(new String[] { TIPO_REBAJAS, TIPO_UMBRAL, TIPO_XPORY, TIPO_REGALO });
		comboTipo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		comboTipo.setAlignmentX(Component.LEFT_ALIGNMENT);
		comboTipo.addItemListener(e -> {
			if (e.getStateChange() == ItemEvent.SELECTED) {
				cardEspecifico.show(panelEspecifico, (String) comboTipo.getSelectedItem());
			}
		});
		formulario.add(comboTipo);
		formulario.add(Box.createVerticalStrut(8));

		cardEspecifico = new CardLayout();
		panelEspecifico = new JPanel(cardEspecifico);
		panelEspecifico.setOpaque(false);
		panelEspecifico.setAlignmentX(Component.LEFT_ALIGNMENT);
		panelEspecifico.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
		panelEspecifico.add(construirCamposRebajas(), TIPO_REBAJAS);
		panelEspecifico.add(construirCamposUmbral(), TIPO_UMBRAL);
		panelEspecifico.add(construirCamposXporY(), TIPO_XPORY);
		panelEspecifico.add(construirCamposRegalo(), TIPO_REGALO);
		formulario.add(panelEspecifico);

		return formulario;
	}

	/**
	 * Construye el combo que permite seleccionar un producto concreto o una
	 * categoria entera.
	 */
	private JComboBox<String> construirComboProductoCategoria() {
		List<String> opciones = new ArrayList<>();
		opciones.add("— Selecciona producto o categoría —");

		for (Categoria c : Sistema.getInstancia().getCategorias()) {
			opciones.add("[Categoría] " + c.getNombre());
		}
		for (ProductoTienda p : CatalogoTienda.getInstancia().getProductos()) {
			opciones.add(p.getNombre());
		}

		comboProductoOCategoria = new JComboBox<>(opciones.toArray(new String[0]));
		comboProductoOCategoria.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		comboProductoOCategoria.setAlignmentX(Component.LEFT_ALIGNMENT);
		return comboProductoOCategoria;
	}

	private JPanel construirCamposRebajas() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);
		panel.setBorder(new TitledBorder("Datos de la rebaja"));

		campoValorRebaja = crearCampo("Valor del descuento");
		panel.add(campoValorRebaja);
		panel.add(Box.createVerticalStrut(6));

		JPanel filaRadio = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		filaRadio.setOpaque(false);
		filaRadio.setAlignmentX(Component.LEFT_ALIGNMENT);

		rbFijo = new JRadioButton("Importe fijo (€)");
		rbPorcentaje = new JRadioButton("Porcentaje (%)");
		rbPorcentaje.setSelected(true);
		ButtonGroup grupo = new ButtonGroup();
		grupo.add(rbFijo);
		grupo.add(rbPorcentaje);
		filaRadio.add(rbFijo);
		filaRadio.add(rbPorcentaje);
		panel.add(filaRadio);

		return panel;
	}

	private JPanel construirCamposUmbral() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);
		panel.setBorder(new TitledBorder("Datos del umbral de gastos"));

		campoUmbral = crearCampo("Gasto mínimo para activar el descuento (€)");
		campoValorUmbral = crearCampo("Valor del descuento");
		panel.add(campoUmbral);
		panel.add(Box.createVerticalStrut(5));
		panel.add(campoValorUmbral);
		panel.add(Box.createVerticalStrut(6));

		JPanel filaRadio = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		filaRadio.setOpaque(false);
		filaRadio.setAlignmentX(Component.LEFT_ALIGNMENT);
		rbUmbralFijo = new JRadioButton("Importe fijo (€)");
		rbUmbralPorcentaje = new JRadioButton("Porcentaje (%)");
		rbUmbralPorcentaje.setSelected(true);
		ButtonGroup grupoUmbral = new ButtonGroup();
		grupoUmbral.add(rbUmbralFijo);
		grupoUmbral.add(rbUmbralPorcentaje);
		filaRadio.add(rbUmbralFijo);
		filaRadio.add(rbUmbralPorcentaje);
		panel.add(filaRadio);

		return panel;
	}

	private JPanel construirCamposXporY() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		panel.setOpaque(false);
		panel.setBorder(new TitledBorder("Datos X por Y"));
		panel.setAlignmentX(Component.LEFT_ALIGNMENT);

		campoX = new JTextField(5);
		campoY = new JTextField(5);

		panel.add(new JLabel("Lleva"));
		panel.add(campoX);
		panel.add(new JLabel("unidades y paga"));
		panel.add(campoY);

		return panel;
	}

	private JPanel construirCamposRegalo() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		panel.setOpaque(false);
		panel.setBorder(new TitledBorder("Producto regalado"));
		panel.setAlignmentX(Component.LEFT_ALIGNMENT);

		comboRegalo = new JComboBox<>();
		for (ProductoTienda p : CatalogoTienda.getInstancia().getProductos()) {
			comboRegalo.addItem(p);
		}
		comboRegalo.setPreferredSize(new Dimension(300, 28));
		panel.add(new JLabel("Producto regalo:"));
		panel.add(comboRegalo);

		return panel;
	}

	private JTextField crearCampo(String placeholder) {
		JTextField campo = new JTextField(placeholder);
		campo.setForeground(Color.GRAY);
		campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		campo.setAlignmentX(Component.LEFT_ALIGNMENT);
		campo.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				if (campo.getForeground().equals(Color.GRAY)) {
					campo.setText("");
					campo.setForeground(Color.BLACK);
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				if (campo.getText().isEmpty()) {
					campo.setText(placeholder);
					campo.setForeground(Color.GRAY);
				}
			}
		});
		return campo;
	}

	private String getTexto(JTextField campo) {
		return campo.getForeground().equals(Color.GRAY) ? "" : campo.getText().trim();
	}

	/**
	 * Valida los campos y crea el descuento correspondiente llamando a
	 * Sistema.crearDescuento(). Muestra JOptionPane de error si alguna validacion
	 * falla.
	 *
	 * @return true si el descuento se creo correctamente, false si hubo algun error
	 */
	public boolean ejecutarPublicar() {
		int idxSel = comboProductoOCategoria.getSelectedIndex();
		if (idxSel == 0) {
			JOptionPane.showMessageDialog(this, "Selecciona un producto o categoría.", "Campo vacío",
					JOptionPane.WARNING_MESSAGE);
			return false;
		}

		List<ProductoTienda> productosAfectados = obtenerProductosAfectados(idxSel);
		if (productosAfectados.isEmpty()) {
			JOptionPane.showMessageDialog(this, "No hay productos asociados a la seleccion.", "Sin productos",
					JOptionPane.WARNING_MESSAGE);
			return false;
		}

		String descripcion = getTexto(campoDescripcion);
		if (descripcion.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Introduce una descripción.", "Campo vacío",
					JOptionPane.WARNING_MESSAGE);
			return false;
		}

		Date fechaInicio = parsearFecha(getTexto(campoFechaInicio));
		Date fechaFin = parsearFecha(getTexto(campoFechaFin));

		if (fechaInicio == null || fechaFin == null) {
			JOptionPane.showMessageDialog(this, "Las fechas deben tener el formato dd/MM/yyyy.", "Fecha inválida",
					JOptionPane.WARNING_MESSAGE);
			return false;
		}
		if (fechaFin.before(fechaInicio)) {
			JOptionPane.showMessageDialog(this, "La fecha de fin no puede ser anterior a la de inicio.",
					"Fecha inválida", JOptionPane.WARNING_MESSAGE);
			return false;
		}

		long id = System.currentTimeMillis();
		String tipo = (String) comboTipo.getSelectedItem();
		Descuento nuevo = null;

		switch (tipo) {
		case TIPO_REBAJAS: {
			String valorStr = getTexto(campoValorRebaja);
			if (valorStr.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Introduce el valor del descuento.", "Campo vacío",
						JOptionPane.WARNING_MESSAGE);
				return false;
			}
			int valor;
			try {
				valor = Integer.parseInt(valorStr);
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "El valor debe ser un número entero.", "Formato incorrecto",
						JOptionPane.WARNING_MESSAGE);
				return false;
			}
			nuevo = new DescuentoFijoPorcentaje(id, fechaInicio, fechaFin, descripcion, productosAfectados, valor,
					rbFijo.isSelected());
			break;
		}
		case TIPO_UMBRAL: {
			String umbralStr = getTexto(campoUmbral);
			String valorStr = getTexto(campoValorUmbral);
			if (umbralStr.isEmpty() || valorStr.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Rellena el umbral y el valor del descuento.", "Campo vacío",
						JOptionPane.WARNING_MESSAGE);
				return false;
			}
			double umbral, valor;
			try {
				umbral = Double.parseDouble(umbralStr.replace(",", "."));
				valor = Double.parseDouble(valorStr.replace(",", "."));
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "El umbral y el valor deben ser números.", "Formato incorrecto",
						JOptionPane.WARNING_MESSAGE);
				return false;
			}
			nuevo = new DescuentoUmbral(id, fechaInicio, fechaFin, descripcion, productosAfectados, umbral, valor,
					rbUmbralPorcentaje.isSelected());
			break;
		}
		case TIPO_XPORY: {
			String xStr = campoX.getText().trim();
			String yStr = campoY.getText().trim();
			if (xStr.isEmpty() || yStr.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Rellena los valores X e Y.", "Campo vacío",
						JOptionPane.WARNING_MESSAGE);
				return false;
			}
			int x, y;
			try {
				x = Integer.parseInt(xStr);
				y = Integer.parseInt(yStr);
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "X e Y deben ser números enteros.", "Formato incorrecto",
						JOptionPane.WARNING_MESSAGE);
				return false;
			}
			if (y >= x) {
				JOptionPane.showMessageDialog(this, "Y debe ser menor que X (pagas menos de lo que llevas).",
						"Valor inválido", JOptionPane.WARNING_MESSAGE);
				return false;
			}
			nuevo = new DescuentoXporY(id, fechaInicio, fechaFin, descripcion, productosAfectados, x, y);
			break;
		}
		case TIPO_REGALO: {
			ProductoTienda regalo = (ProductoTienda) comboRegalo.getSelectedItem();
			if (regalo == null) {
				JOptionPane.showMessageDialog(this, "Selecciona el producto regalado.", "Campo vacío",
						JOptionPane.WARNING_MESSAGE);
				return false;
			}
			nuevo = new DescuentoXRegalo(id, fechaInicio, fechaFin, descripcion, productosAfectados, regalo);
			break;
		}
		}

		if (nuevo != null) {
			Sistema.getInstancia().crearDescuento(nuevo);
			limpiarFormulario();
			return true;
		}
		return false;
	}

	/**
	 * Traduce la seleccion del combo (producto individual o categoria) a una lista
	 * de productos.
	 */
	private List<ProductoTienda> obtenerProductosAfectados(int indiceCombo) {
		List<ProductoTienda> resultado = new ArrayList<>();
		String seleccion = (String) comboProductoOCategoria.getSelectedItem();

		if (seleccion.startsWith("[Categoría] ")) {
			String nombreCat = seleccion.replace("[Categoría] ", "");
			for (Categoria c : Sistema.getInstancia().getCategorias()) {
				if (c.getNombre().equals(nombreCat)) {
					for (productos.Producto p : c.getProductos()) {
						if (p instanceof ProductoTienda) {
							resultado.add((ProductoTienda) p);
						}
					}
					break;
				}
			}
		} else {
			for (ProductoTienda p : CatalogoTienda.getInstancia().getProductos()) {
				if (p.getNombre().equals(seleccion)) {
					resultado.add(p);
					break;
				}
			}
		}
		return resultado;
	}

	private Date parsearFecha(String texto) {
		try {
			return new SimpleDateFormat("dd/MM/yyyy").parse(texto);
		} catch (ParseException e) {
			return null;
		}
	}

	public void limpiarFormulario() {
		comboProductoOCategoria.setSelectedIndex(0);
		limpiarCampo(campoDescripcion, "Descripción del descuento");
		limpiarCampo(campoFechaInicio, "Fecha inicio (dd/MM/yyyy)");
		limpiarCampo(campoFechaFin, "Fecha fin (dd/MM/yyyy)");
		comboTipo.setSelectedIndex(0);
		limpiarCampo(campoValorRebaja, "Valor del descuento");
		rbPorcentaje.setSelected(true);
		limpiarCampo(campoUmbral, "Gasto mínimo para activar el descuento (€)");
		limpiarCampo(campoValorUmbral, "Valor del descuento");
		rbUmbralPorcentaje.setSelected(true);
		campoX.setText("");
		campoY.setText("");
	}

	private void limpiarCampo(JTextField campo, String placeholder) {
		campo.setText(placeholder);
		campo.setForeground(Color.GRAY);
	}

	public void setControlador(ActionListener controlador) {
		btnPublicar.addActionListener(controlador);
	}
}
