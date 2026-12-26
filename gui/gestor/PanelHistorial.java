package gestor;

import pedidos.Pedido;
import pedidos.ProductoCarrito;
import sistema.Sistema;
import usuarios.Cliente;
import usuarios.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Panel del panel de control que muestra el historial de todos los pedidos
 * realizados en el sistema, ordenados del mas reciente al mas antiguo.
 *
 * Cada pedido se representa como una tarjeta con: ID abreviado, nombre del
 * primer producto comprado, descripcion, precio pagado, etiqueta verde
 * "Vendido" y el tiempo transcurrido desde que se realizo el pedido.
 */
public class PanelHistorial extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final int COLUMNAS = 5;
	private JScrollPane scroll;

	/**
	 * Construye el panel de historial cargando todos los pedidos del sistema.
	 */
	public PanelHistorial() {
		this.setLayout(new BorderLayout());
		this.setBackground(new Color(245, 245, 245));
		this.setBorder(new EmptyBorder(10, 10, 10, 10));
		scroll = new JScrollPane();
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		this.add(scroll, BorderLayout.CENTER);
		refrescarHistorial();
		this.addComponentListener(new java.awt.event.ComponentAdapter() {
			@Override
			public void componentShown(java.awt.event.ComponentEvent e) {
				refrescarHistorial();
			}
		});
	}

	/**
	 * Recarga todos los pedidos y actualiza el contenido del scroll.
	 */
	public void refrescarHistorial() {
		scroll.setViewportView(construirGrid());
		scroll.revalidate();
		scroll.repaint();
	}

	/**
	 * Recopila todos los pedidos del sistema, los ordena por fecha descendente y
	 * construye el grid de tarjetas.
	 */
	private JPanel construirGrid() {
		List<Pedido> todos = obtenerTodosLosPedidosOrdenados();

		JPanel grid = new JPanel(new GridLayout(0, COLUMNAS, 10, 10));
		grid.setBackground(new Color(245, 245, 245));
		grid.setBorder(new EmptyBorder(5, 5, 5, 5));

		for (Pedido p : todos) {
			grid.add(construirTarjeta(p));
		}

		// Rellenar huecos de la ultima fila para que el grid quede alineado
		int resto = todos.size() % COLUMNAS;
		if (resto != 0) {
			for (int i = 0; i < COLUMNAS - resto; i++) {
				JPanel vacio = new JPanel();
				vacio.setOpaque(false);
				grid.add(vacio);
			}
		}

		return grid;
	}

	/**
	 * Construye la tarjeta visual de un pedido individual.
	 */
	private JPanel construirTarjeta(Pedido pedido) {
		JPanel tarjeta = new JPanel();
		tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
		tarjeta.setBackground(Color.WHITE);
		tarjeta.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)),
				new EmptyBorder(10, 10, 10, 10)));

		// ID abreviado del pedido
		String idCorto = String.valueOf(Math.abs(pedido.getId().hashCode()) % 10000);
		JLabel lblId = new JLabel("ID: " + idCorto);
		lblId.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblId.setForeground(Color.GRAY);
		lblId.setAlignmentX(Component.LEFT_ALIGNMENT);

		// Nombre y descripcion del primer producto del pedido
		String nombreProducto = "(Sin productos)";
		String descripcion = "";
		if (!pedido.getProductosComprados().isEmpty()) {
			ProductoCarrito pc = pedido.getProductosComprados().get(0);
			nombreProducto = pc.getProducto().getNombre();
			descripcion = pc.getProducto().getDescripcion();
			if (descripcion != null && descripcion.length() > 80) {
				descripcion = descripcion.substring(0, 77) + "...";
			}
		}

		JLabel lblNombre = new JLabel("<html><b>" + nombreProducto + "</b></html>");
		lblNombre.setFont(new Font("SansSerif", Font.BOLD, 12));
		lblNombre.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblDescripcion = new JLabel("<html><p style='width:120px'>" + descripcion + "</p></html>");
		lblDescripcion.setFont(new Font("SansSerif", Font.PLAIN, 10));
		lblDescripcion.setForeground(new Color(80, 80, 80));
		lblDescripcion.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblPrecio = new JLabel(String.format("$%.2f", pedido.getPrecioPagado()));
		lblPrecio.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblPrecio.setAlignmentX(Component.LEFT_ALIGNMENT);

		// Panel verde "Vendido"
		JPanel panelVendido = new JPanel(new BorderLayout());
		panelVendido.setBackground(new Color(34, 160, 70));
		panelVendido.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
		panelVendido.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel lblVendido = new JLabel("✓  Vendido", SwingConstants.CENTER);
		lblVendido.setFont(new Font("SansSerif", Font.BOLD, 11));
		lblVendido.setForeground(Color.WHITE);
		panelVendido.add(lblVendido, BorderLayout.CENTER);

		JLabel lblTiempo = new JLabel(calcularTiempoTranscurrido(pedido.getFechaPedido()));
		lblTiempo.setFont(new Font("SansSerif", Font.PLAIN, 10));
		lblTiempo.setForeground(Color.GRAY);
		lblTiempo.setAlignmentX(Component.LEFT_ALIGNMENT);

		JButton btnDetalles = new JButton("Ver detalles del pedido");
		btnDetalles.setFont(new Font("SansSerif", Font.PLAIN, 10));
		btnDetalles.setBackground(new Color(50, 50, 80));
		btnDetalles.setForeground(Color.WHITE);
		btnDetalles.setOpaque(true);
		btnDetalles.setBorderPainted(false);
		btnDetalles.setFocusPainted(false);
		btnDetalles.setAlignmentX(Component.LEFT_ALIGNMENT);
		btnDetalles.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		btnDetalles.addActionListener(e -> mostrarDetallesPedido(pedido));

		tarjeta.add(lblId);
		tarjeta.add(Box.createVerticalStrut(4));
		tarjeta.add(lblNombre);
		tarjeta.add(Box.createVerticalStrut(4));
		tarjeta.add(lblDescripcion);
		tarjeta.add(Box.createVerticalGlue());
		tarjeta.add(lblPrecio);
		tarjeta.add(Box.createVerticalStrut(6));
		tarjeta.add(panelVendido);
		tarjeta.add(Box.createVerticalStrut(4));
		tarjeta.add(lblTiempo);
		tarjeta.add(Box.createVerticalStrut(6));
		tarjeta.add(btnDetalles);

		return tarjeta;
	}

	/**
	 * Muestra un dialogo modal con el detalle completo de un pedido: comprador,
	 * lista de productos, descuento aplicado y total pagado.
	 */
	private void mostrarDetallesPedido(Pedido pedido) {
		JDialog dialogo = new JDialog(SwingUtilities.getWindowAncestor(this), "Detalle del pedido",
				java.awt.Dialog.ModalityType.APPLICATION_MODAL);
		dialogo.setSize(500, 480);
		dialogo.setLocationRelativeTo(this);
		dialogo.setLayout(new BorderLayout());

		JPanel contenido = new JPanel();
		contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
		contenido.setBackground(Color.WHITE);
		contenido.setBorder(new EmptyBorder(15, 18, 15, 18));

		// Cabecera: ID y fecha
		String idCorto = String.valueOf(Math.abs(pedido.getId().hashCode()) % 10000);
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

		JLabel lblId = new JLabel("Pedido #" + idCorto);
		lblId.setFont(new Font("SansSerif", Font.BOLD, 16));
		lblId.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblFecha = new JLabel("Fecha: " + pedido.getFechaPedido().format(fmt));
		lblFecha.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblFecha.setForeground(Color.GRAY);
		lblFecha.setAlignmentX(Component.LEFT_ALIGNMENT);

		contenido.add(lblId);
		contenido.add(Box.createVerticalStrut(3));
		contenido.add(lblFecha);
		contenido.add(Box.createVerticalStrut(12));
		contenido.add(sepDetalle());
		contenido.add(Box.createVerticalStrut(8));

		// Comprador
		contenido.add(tituloSeccion("Comprador"));
		contenido.add(Box.createVerticalStrut(6));
		usuarios.Cliente comprador = pedido.getComprador();
		if (comprador != null) {
			contenido.add(filaDetalle("Usuario:", comprador.getUsuario()));
			contenido.add(Box.createVerticalStrut(3));
			contenido.add(filaDetalle("DNI:", comprador.getDNI()));
		} else {
			JLabel lblSin = new JLabel("Comprador no disponible");
			lblSin.setFont(new Font("SansSerif", Font.ITALIC, 11));
			lblSin.setForeground(Color.GRAY);
			lblSin.setAlignmentX(Component.LEFT_ALIGNMENT);
			contenido.add(lblSin);
		}
		contenido.add(Box.createVerticalStrut(12));
		contenido.add(sepDetalle());
		contenido.add(Box.createVerticalStrut(8));

		// Productos
		contenido.add(tituloSeccion("Productos (" + pedido.getProductosComprados().size() + ")"));
		contenido.add(Box.createVerticalStrut(6));

		double totalSinDescuento = 0;
		for (ProductoCarrito pc : pedido.getProductosComprados()) {
			double subtotal = pc.getCantidad() * pc.getProducto().getPrecio();
			totalSinDescuento += subtotal;

			JPanel fila = new JPanel(new BorderLayout(8, 0));
			fila.setOpaque(false);
			fila.setAlignmentX(Component.LEFT_ALIGNMENT);
			fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
			JLabel lblProd = new JLabel(pc.getCantidad() + "x  " + pc.getProducto().getNombre());
			lblProd.setFont(new Font("SansSerif", Font.PLAIN, 11));
			JLabel lblSub = new JLabel(String.format("%.2f €", subtotal));
			lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
			fila.add(lblProd, BorderLayout.WEST);
			fila.add(lblSub, BorderLayout.EAST);
			contenido.add(fila);
			contenido.add(Box.createVerticalStrut(3));
		}

		contenido.add(Box.createVerticalStrut(10));
		contenido.add(sepDetalle());
		contenido.add(Box.createVerticalStrut(8));

		contenido.add(tituloSeccion("Resumen económico"));
		contenido.add(Box.createVerticalStrut(6));
		contenido.add(filaDetalle("Precio sin descuento:", String.format("%.2f €", totalSinDescuento)));
		contenido.add(Box.createVerticalStrut(3));

		double descuento = totalSinDescuento - pedido.getPrecioPagado();
		if (descuento > 0.01) {
			JPanel filaDesc = new JPanel(new BorderLayout(8, 0));
			filaDesc.setOpaque(false);
			filaDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
			filaDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
			JLabel etqDesc = new JLabel("Descuento aplicado:");
			etqDesc.setFont(new Font("SansSerif", Font.BOLD, 11));
			JLabel valDesc = new JLabel(String.format("-%.2f €", descuento));
			valDesc.setFont(new Font("SansSerif", Font.BOLD, 11));
			valDesc.setForeground(new Color(34, 160, 70));
			filaDesc.add(etqDesc, BorderLayout.WEST);
			filaDesc.add(valDesc, BorderLayout.EAST);
			contenido.add(filaDesc);
		} else {
			contenido.add(filaDetalle("Descuento aplicado:", "Ninguno"));
		}
		contenido.add(Box.createVerticalStrut(5));

		JPanel filaTotal = new JPanel(new BorderLayout(8, 0));
		filaTotal.setOpaque(false);
		filaTotal.setAlignmentX(Component.LEFT_ALIGNMENT);
		filaTotal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
		JLabel etqTotal = new JLabel("TOTAL PAGADO:");
		etqTotal.setFont(new Font("SansSerif", Font.BOLD, 13));
		JLabel valTotal = new JLabel(String.format("%.2f €", pedido.getPrecioPagado()));
		valTotal.setFont(new Font("SansSerif", Font.BOLD, 13));
		filaTotal.add(etqTotal, BorderLayout.WEST);
		filaTotal.add(valTotal, BorderLayout.EAST);
		contenido.add(filaTotal);

		contenido.add(Box.createVerticalStrut(12));
		contenido.add(sepDetalle());
		contenido.add(Box.createVerticalStrut(8));

		contenido.add(tituloSeccion("Estado del pedido"));
		contenido.add(Box.createVerticalStrut(6));
		contenido.add(filaDetalle("Estado actual:", pedido.getEstado().toString()));
		contenido.add(Box.createVerticalStrut(3));
		contenido.add(filaDetalle("Código de recogida:", pedido.getCodigoRecogida()));

		JScrollPane scroll = new JScrollPane(contenido);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getVerticalScrollBar().setUnitIncrement(12);
		scroll.getViewport().setBackground(Color.WHITE);
		dialogo.add(scroll, BorderLayout.CENTER);

		JPanel panelBot = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		panelBot.setBackground(new Color(245, 245, 245));
		panelBot.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));
		JButton btnCerrar = new JButton("Cerrar");
		btnCerrar.setFocusPainted(false);
		btnCerrar.addActionListener(e -> dialogo.dispose());
		panelBot.add(btnCerrar);
		dialogo.add(panelBot, BorderLayout.SOUTH);

		dialogo.setVisible(true);
	}

	private JLabel tituloSeccion(String texto) {
		JLabel lbl = new JLabel(texto);
		lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
		lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
		return lbl;
	}

	private JPanel filaDetalle(String etiqueta, String valor) {
		JPanel fila = new JPanel(new BorderLayout(8, 0));
		fila.setOpaque(false);
		fila.setAlignmentX(Component.LEFT_ALIGNMENT);
		fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
		JLabel lbl = new JLabel(etiqueta);
		lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
		JLabel val = new JLabel(valor);
		val.setFont(new Font("SansSerif", Font.PLAIN, 11));
		fila.add(lbl, BorderLayout.WEST);
		fila.add(val, BorderLayout.EAST);
		return fila;
	}

	private JSeparator sepDetalle() {
		JSeparator sep = new JSeparator();
		sep.setAlignmentX(Component.LEFT_ALIGNMENT);
		sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
		return sep;
	}

	/**
	 * Recorre todos los clientes del sistema, recopila sus pedidos en una lista
	 * unica y la ordena del mas reciente al mas antiguo.
	 */
	private List<Pedido> obtenerTodosLosPedidosOrdenados() {
		List<Pedido> todos = new ArrayList<>();
		for (Usuario u : Sistema.getInstancia().getUsuarios()) {
			if (u instanceof Cliente) {
				todos.addAll(((Cliente) u).getPedidosCliente());
			}
		}
		Collections.sort(todos, (a, b) -> b.getFechaPedido().compareTo(a.getFechaPedido()));
		return todos;
	}

	/**
	 * Calcula el tiempo transcurrido desde una fecha hasta ahora como cadena
	 * legible.
	 */
	private String calcularTiempoTranscurrido(LocalDateTime fecha) {
		LocalDateTime ahora = LocalDateTime.now();
		long minutos = ChronoUnit.MINUTES.between(fecha, ahora);
		long horas = ChronoUnit.HOURS.between(fecha, ahora);
		long dias = ChronoUnit.DAYS.between(fecha, ahora);
		long meses = ChronoUnit.MONTHS.between(fecha, ahora);

		if (minutos < 60)
			return "hace " + minutos + " min";
		if (horas < 24)
			return "hace " + horas + " h";
		if (dias < 30)
			return "hace " + dias + " días";
		return "hace " + meses + " m";
	}
}
