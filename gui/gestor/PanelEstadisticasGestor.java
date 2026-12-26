package gestor;

import estadisticas.PanelEstadisticas;
import productos.ProductoTienda;
import usuarios.Cliente;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Panel del panel de control que muestra las estadisticas del sistema al
 * gestor.
 *
 * Tiene tres vistas gestionadas con CardLayout: - Vista de resumen: ganancias
 * totales, por ventas y por tasaciones del mes seleccionado - Ranking de
 * productos: tabla con ventas, porcentaje y ganancia por producto - Ranking de
 * usuarios: tabla con compras, intercambios e interacciones totales
 *
 * Los dos botones superiores actuan como toggles para alternar entre los
 * rankings. El resumen mensual se muestra siempre encima de los botones.
 */
public class PanelEstadisticasGestor extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final String VISTA_RESUMEN = "RESUMEN";
	private static final String VISTA_PRODUCTOS = "PRODUCTOS";
	private static final String VISTA_USUARIOS = "USUARIOS";
	private JComboBox<String> comboMes;
	private JSpinner spinnerAño;
	private JButton btnRankingProductos;
	private JButton btnRankingUsuarios;
	private JButton btnVolver;
	private JLabel lblTotal;
	private JLabel lblVentas;
	private JLabel lblTasaciones;
	private JTable tablaProductos;
	private JTable tablaUsuarios;
	private DefaultTableModel modeloProductos;
	private DefaultTableModel modeloUsuarios;
	private JPanel areaCentral;
	private CardLayout cardCentral;

	/**
	 * Construye el panel de estadisticas.
	 */
	public PanelEstadisticasGestor() {
		this.setLayout(new BorderLayout(0, 10));
		this.setBackground(new Color(245, 245, 245));
		this.setBorder(new EmptyBorder(15, 15, 15, 15));
		this.add(construirPanelSuperior(), BorderLayout.NORTH);
		this.add(construirAreaCentral(), BorderLayout.CENTER);
		actualizarDatos();
		mostrarVista(VISTA_RESUMEN);
	}

	/**
	 * Construye el panel superior con el selector de mes/año, los botones toggle y
	 * el resumen de ganancias mensuales.
	 */
	private JPanel construirPanelSuperior() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);

		JPanel filaMes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		filaMes.setOpaque(false);

		String[] meses = { "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre",
				"Octubre", "Noviembre", "Diciembre" };
		comboMes = new JComboBox<>(meses);
		comboMes.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
		comboMes.setPreferredSize(new Dimension(120, 26));

		spinnerAño = new JSpinner(new SpinnerNumberModel(LocalDate.now().getYear(), 2000, 2100, 1));
		spinnerAño.setPreferredSize(new Dimension(70, 26));
		((JSpinner.DefaultEditor) spinnerAño.getEditor()).getTextField().setEditable(false);

		JButton btnActualizar = new JButton("Actualizar");
		btnActualizar.setFocusPainted(false);
		btnActualizar.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnActualizar.addActionListener(e -> actualizarDatos());

		filaMes.add(new JLabel("Mes:"));
		filaMes.add(comboMes);
		filaMes.add(new JLabel("Año:"));
		filaMes.add(spinnerAño);
		filaMes.add(btnActualizar);
		JPanel filaBotones = new JPanel(new GridLayout(1, 2, 15, 0));
		filaBotones.setOpaque(false);
		filaBotones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
		filaBotones.setAlignmentX(Component.LEFT_ALIGNMENT);

		btnRankingProductos = new JButton("Ranking de productos");
		btnRankingProductos.setFocusPainted(false);
		btnRankingProductos.setFont(new Font("SansSerif", Font.PLAIN, 12));
		btnRankingProductos.setActionCommand("TOGGLE_PRODUCTOS");

		btnRankingUsuarios = new JButton("Ranking de usuarios");
		btnRankingUsuarios.setFocusPainted(false);
		btnRankingUsuarios.setFont(new Font("SansSerif", Font.PLAIN, 12));
		btnRankingUsuarios.setActionCommand("TOGGLE_USUARIOS");

		ActionListener toggleListener = e -> {
			if ("TOGGLE_PRODUCTOS".equals(e.getActionCommand())) {
				mostrarVista(VISTA_PRODUCTOS);
			} else {
				mostrarVista(VISTA_USUARIOS);
			}
		};
		btnRankingProductos.addActionListener(toggleListener);
		btnRankingUsuarios.addActionListener(toggleListener);

		filaBotones.add(btnRankingProductos);
		filaBotones.add(btnRankingUsuarios);

		btnVolver = new JButton("← Volver al resumen");
		btnVolver.setFocusPainted(false);
		btnVolver.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnVolver.setAlignmentX(Component.LEFT_ALIGNMENT);
		btnVolver.setVisible(false);
		btnVolver.addActionListener(e -> mostrarVista(VISTA_RESUMEN));

		panel.add(filaMes);
		panel.add(Box.createVerticalStrut(8));
		panel.add(filaBotones);
		panel.add(Box.createVerticalStrut(4));
		panel.add(btnVolver);
		panel.add(Box.createVerticalStrut(6));

		return panel;
	}

	/**
	 * Construye el area central con CardLayout que alterna entre el resumen y las
	 * dos tablas de ranking.
	 */
	private JPanel construirAreaCentral() {
		cardCentral = new CardLayout();
		areaCentral = new JPanel(cardCentral);
		areaCentral.setOpaque(false);

		areaCentral.add(construirVistaResumen(), VISTA_RESUMEN);
		areaCentral.add(construirVistaProductos(), VISTA_PRODUCTOS);
		areaCentral.add(construirVistaUsuarios(), VISTA_USUARIOS);

		return areaCentral;
	}

	/**
	 * Construye la vista de resumen con las tres filas de ganancias.
	 */
	private JPanel construirVistaResumen() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);

		lblTotal = new JLabel("—");
		lblVentas = new JLabel("—");
		lblTasaciones = new JLabel("—");

		panel.add(crearFilaResumen("Total de ganancias mensuales", lblTotal));
		panel.add(Box.createVerticalStrut(8));
		panel.add(crearFilaResumen("Recaudación mensual de ventas de productos", lblVentas));
		panel.add(Box.createVerticalStrut(8));
		panel.add(crearFilaResumen("Recaudación mensual de tasaciones", lblTasaciones));

		return panel;
	}

	/**
	 * Crea una fila del resumen con la descripcion a la izquierda y el valor a la
	 * derecha.
	 *
	 * @param descripcion texto descriptivo de la metrica
	 * @param lblValor    etiqueta donde se mostrara el valor
	 * @return el panel de la fila
	 */
	private JPanel crearFilaResumen(String descripcion, JLabel lblValor) {
		JPanel fila = new JPanel(new BorderLayout());
		fila.setBackground(Color.WHITE);
		fila.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)),
				new EmptyBorder(12, 15, 12, 15)));
		fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
		fila.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblDesc = new JLabel(descripcion);
		lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 12));

		lblValor.setFont(new Font("SansSerif", Font.BOLD, 12));
		lblValor.setHorizontalAlignment(SwingConstants.CENTER);
		lblValor.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)),
				new EmptyBorder(4, 12, 4, 12)));

		fila.add(lblDesc, BorderLayout.WEST);
		fila.add(lblValor, BorderLayout.EAST);

		return fila;
	}

	/**
	 * Construye la vista de ranking de productos con su JTable.
	 */
	private JPanel construirVistaProductos() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setOpaque(false);

		String[] columnas = { "Ranking", "Producto", "Ventas", "Porcentaje de Ventas", "Ganancia Total" };
		modeloProductos = new DefaultTableModel(columnas, 0) {
			@Override
			public boolean isCellEditable(int row, int col) {
				return false;
			}
		};

		tablaProductos = new JTable(modeloProductos);
		configurarTabla(tablaProductos);

		JScrollPane scroll = new JScrollPane(tablaProductos);
		scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
		panel.add(scroll, BorderLayout.CENTER);

		return panel;
	}

	/**
	 * Construye la vista de ranking de usuarios con su JTable.
	 */
	private JPanel construirVistaUsuarios() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setOpaque(false);

		String[] columnas = { "Ranking", "Usuario", "Compras", "Intercambios", "Interacciones Totales" };
		modeloUsuarios = new DefaultTableModel(columnas, 0) {
			@Override
			public boolean isCellEditable(int row, int col) {
				return false;
			}
		};

		tablaUsuarios = new JTable(modeloUsuarios);
		configurarTabla(tablaUsuarios);

		JScrollPane scroll = new JScrollPane(tablaUsuarios);
		scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
		panel.add(scroll, BorderLayout.CENTER);

		return panel;
	}

	/**
	 * Aplica la configuracion visual comun a las dos tablas: cabecera con fondo
	 * gris, filas alternas, sin lineas de rejilla visibles y anchos de columna
	 * ajustados.
	 *
	 * @param tabla la JTable a configurar
	 */
	private void configurarTabla(JTable tabla) {
		tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));
		tabla.setRowHeight(24);
		tabla.setShowGrid(false);
		tabla.setIntercellSpacing(new Dimension(0, 0));
		tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
		tabla.getTableHeader().setBackground(new Color(235, 235, 235));
		tabla.getTableHeader().setReorderingAllowed(false);

		tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus,
					int row, int col) {
				Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
				if (!isSelected) {
					c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 245, 245));
				}
				return c;
			}
		});

		tabla.getColumnModel().getColumn(0).setPreferredWidth(60);
		tabla.getColumnModel().getColumn(1).setPreferredWidth(220);
		for (int i = 2; i < tabla.getColumnCount(); i++) {
			tabla.getColumnModel().getColumn(i).setPreferredWidth(120);
		}
	}

	/**
	 * Lee el mes y año del selector, consulta el PanelEstadisticas y actualiza las
	 * etiquetas del resumen y las filas de las dos tablas.
	 */
	private void actualizarDatos() {
		int mes = comboMes.getSelectedIndex() + 1;
		int año = (int) spinnerAño.getValue();

		PanelEstadisticas stats = PanelEstadisticas.getInstancia();

		double total = stats.gananciasMensualesTotal(mes, año);
		double ventas = stats.recaudacionMensualProductos(mes, año);
		double tasaciones = stats.recaudacionMensualTasaciones(mes, año);

		lblTotal.setText(String.format("%.2f €", total));
		lblVentas.setText(String.format("%.2f €", ventas));
		lblTasaciones.setText(String.format("%.2f €", tasaciones));

		// Actualizar ranking de productos
		modeloProductos.setRowCount(0);
		List<Map.Entry<ProductoTienda, int[]>> rankingProd = stats.rankingProductos(mes, año);
		int totalVentas = rankingProd.stream().mapToInt(e -> e.getValue()[0]).sum();

		for (int i = 0; i < rankingProd.size(); i++) {
			Map.Entry<ProductoTienda, int[]> entry = rankingProd.get(i);
			int ventas_prod = entry.getValue()[0];
			int ganancia = entry.getValue()[1];
			double porcentaje = totalVentas > 0 ? (ventas_prod * 100.0 / totalVentas) : 0;

			modeloProductos.addRow(new Object[] { i + 1, entry.getKey().getNombre(), ventas_prod,
					String.format("%.1f%%", porcentaje), String.format("%.2f €", (double) ganancia) });
		}

		// Actualizar ranking de usuarios
		modeloUsuarios.setRowCount(0);
		List<Map.Entry<Cliente, int[]>> rankingUs = stats.rankingUsuarios(mes, año);

		for (int i = 0; i < rankingUs.size(); i++) {
			Map.Entry<Cliente, int[]> entry = rankingUs.get(i);
			modeloUsuarios.addRow(new Object[] { i + 1, entry.getKey().getUsuario(), entry.getValue()[0], // compras
					entry.getValue()[1], // intercambios
					entry.getValue()[2] // total
			});
		}
	}

	/**
	 * Cambia la vista del area central y actualiza el estilo de los botones toggle.
	 * Si se pide RESUMEN, simplemente muestra la vista de resumen sin activar
	 * ningun toggle.
	 *
	 * @param vista VISTA_RESUMEN, VISTA_PRODUCTOS o VISTA_USUARIOS
	 */
	private void mostrarVista(String vista) {
		cardCentral.show(areaCentral, vista);

		btnRankingProductos.setBackground(null);
		btnRankingProductos.setForeground(Color.BLACK);
		btnRankingProductos.setOpaque(false);

		btnRankingUsuarios.setBackground(null);
		btnRankingUsuarios.setForeground(Color.BLACK);
		btnRankingUsuarios.setOpaque(false);

		if (VISTA_PRODUCTOS.equals(vista)) {
			btnRankingProductos.setBackground(new Color(50, 50, 50));
			btnRankingProductos.setForeground(Color.WHITE);
			btnRankingProductos.setOpaque(true);
		} else if (VISTA_USUARIOS.equals(vista)) {
			btnRankingUsuarios.setBackground(new Color(50, 50, 50));
			btnRankingUsuarios.setForeground(Color.WHITE);
			btnRankingUsuarios.setOpaque(true);
		}

		btnVolver.setVisible(!VISTA_RESUMEN.equals(vista));
		revalidate();
		repaint();
	}
}
