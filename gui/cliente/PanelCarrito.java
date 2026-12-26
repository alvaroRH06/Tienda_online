package cliente;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

import pedidos.ProductoCarrito;

/**
 * Vista MVC del panel de carrito de compras. Muestra los artículos, controla la
 * vista de totales y emite comandos a su controlador.
 */
public class PanelCarrito extends JPanel {

	private static final long serialVersionUID = 1L;

	public static final String CMD_ELIMINAR = "CARRITO_ELIMINAR_";
	public static final String CMD_AUMENTAR = "CARRITO_AUMENTAR_";
	public static final String CMD_DISMINUIR = "CARRITO_DISMINUIR_";
	public static final String CMD_PAGAR = "CARRITO_PAGAR";

	private static final double GASTOS_ENVIO = 10.0;

	private static final Color COLOR_FONDO = new Color(0xF8F8F8);
	private static final Color COLOR_CARD = Color.WHITE;
	private static final Color COLOR_BORDE = new Color(0xDDDDDD);
	private static final Color COLOR_VERDE = new Color(0x27AE60);
	private static final Color COLOR_ROJO = new Color(0xE74C3C);
	private static final Color COLOR_OSCURO = new Color(0x2B2B2B);
	private static final Color COLOR_GRIS = new Color(0x888888);
	private static final Color COLOR_IMG_BG = new Color(0xDDDDDD);

	private JPanel panelItems;
	private JLabel lblSubtotal;
	private JLabel lblTotal;
	private JButton btnPagar;
	private ActionListener controlador;

	public PanelCarrito() {
		setLayout(new BorderLayout());
		setBackground(COLOR_FONDO);

		add(crearTitulo(), BorderLayout.NORTH);
		add(crearAreaItems(), BorderLayout.CENTER);
		add(crearAreaResumen(), BorderLayout.SOUTH);
	}

	private JPanel crearTitulo() {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
		p.setBackground(COLOR_CARD);
		p.setBorder(new MatteBorder(0, 0, 1, 0, COLOR_BORDE));
		JLabel lbl = new JLabel("Carrito");
		lbl.setFont(new Font("SansSerif", Font.BOLD, 18));
		p.add(lbl);
		return p;
	}

	private JScrollPane crearAreaItems() {
		panelItems = new JPanel();
		panelItems.setLayout(new BoxLayout(panelItems, BoxLayout.Y_AXIS));
		panelItems.setBackground(COLOR_FONDO);
		panelItems.setBorder(new EmptyBorder(12, 20, 12, 20));

		JScrollPane scroll = new JScrollPane(panelItems);
		scroll.setBorder(null);
		scroll.setBackground(COLOR_FONDO);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		return scroll;
	}

	private JPanel crearAreaResumen() {
		JPanel contenedor = new JPanel(new BorderLayout());
		contenedor.setBackground(COLOR_CARD);
		contenedor.setBorder(new MatteBorder(1, 0, 0, 0, COLOR_BORDE));

		JPanel precios = new JPanel(new GridLayout(3, 2, 0, 4));
		precios.setBackground(COLOR_CARD);
		precios.setBorder(new EmptyBorder(12, 24, 8, 24));

		precios.add(etiquetaResumen("Subtotal:"));
		lblSubtotal = valorResumen("$0.00");
		precios.add(lblSubtotal);

		precios.add(etiquetaResumen("Gastos de envio:"));
		precios.add(valorResumen(String.format("$%.2f", GASTOS_ENVIO)));

		JLabel lblTotalTitulo = etiquetaResumen("Total:");
		lblTotalTitulo.setFont(new Font("SansSerif", Font.BOLD, 14));
		precios.add(lblTotalTitulo);
		lblTotal = valorResumen("$0.00");
		lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
		precios.add(lblTotal);

		btnPagar = new JButton("Pagar todo");
		btnPagar.setActionCommand(CMD_PAGAR);
		btnPagar.setFont(new Font("SansSerif", Font.BOLD, 15));
		btnPagar.setBackground(COLOR_VERDE);
		btnPagar.setForeground(Color.WHITE);
		btnPagar.setFocusPainted(false);
		btnPagar.setBorderPainted(false);
		btnPagar.setOpaque(true);
		btnPagar.setPreferredSize(new Dimension(0, 46));
		btnPagar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		contenedor.add(precios, BorderLayout.CENTER);
		contenedor.add(btnPagar, BorderLayout.SOUTH);
		return contenedor;
	}

	public void actualizarVista(List<ProductoCarrito> items) {
		panelItems.removeAll();

		if (items.isEmpty()) {
			JLabel vacio = new JLabel("El carrito esta vacio.", SwingConstants.CENTER);
			vacio.setFont(new Font("SansSerif", Font.ITALIC, 14));
			vacio.setForeground(COLOR_GRIS);
			vacio.setAlignmentX(CENTER_ALIGNMENT);
			panelItems.add(Box.createVerticalStrut(40));
			panelItems.add(vacio);
		} else {
			for (ProductoCarrito pc : items) {
				panelItems.add(crearTarjetaItem(pc));
				panelItems.add(Box.createVerticalStrut(10));
			}
		}

		double subtotal = items.stream().mapToDouble(pc -> pc.getProducto().getPrecio() * pc.getCantidad()).sum();
		double total = subtotal + GASTOS_ENVIO;

		lblSubtotal.setText(String.format("$%.2f", subtotal));
		lblTotal.setText(String.format("$%.2f", total));
		btnPagar.setEnabled(!items.isEmpty());

		panelItems.revalidate();
		panelItems.repaint();
	}

	private JPanel crearTarjetaItem(ProductoCarrito pc) {
		JPanel card = new JPanel(new BorderLayout(12, 0));
		card.setBackground(COLOR_CARD);
		card.setBorder(
				BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(12, 14, 12, 14)));
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

		JPanel img = new JPanel(new BorderLayout());
		img.setBackground(COLOR_IMG_BG);
		img.setPreferredSize(new Dimension(90, 90));
		img.setBorder(new LineBorder(COLOR_BORDE, 1));
		JLabel cross = new JLabel("✕", SwingConstants.CENTER);
		cross.setFont(new Font("SansSerif", Font.BOLD, 18));
		cross.setForeground(new Color(0xAAAAAA));
		img.add(cross, BorderLayout.CENTER);

		JPanel info = new JPanel();
		info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
		info.setOpaque(false);

		JLabel lblNombre = new JLabel(pc.getProducto().getNombre());
		lblNombre.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblNombre.setAlignmentX(LEFT_ALIGNMENT);

		String descCorta = pc.getProducto().getDescripcion();
		if (descCorta != null && descCorta.length() > 60)
			descCorta = descCorta.substring(0, 60) + "…";
		JLabel lblDesc = new JLabel("<html><span style='color:#888888'>" + descCorta + "</span></html>");
		lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblDesc.setAlignmentX(LEFT_ALIGNMENT);

		JPanel ctrlCantidad = new JPanel();
		ctrlCantidad.setLayout(new BoxLayout(ctrlCantidad, BoxLayout.X_AXIS));
		ctrlCantidad.setOpaque(false);
		ctrlCantidad.setAlignmentX(LEFT_ALIGNMENT);
		ctrlCantidad.setMaximumSize(new Dimension(160, 32));

		String uid = pc.getProducto().getID().toString();

		JButton btnMenos = btnCantidad("-", CMD_DISMINUIR + uid);
		JLabel lblQty = new JLabel(String.valueOf(pc.getCantidad()), SwingConstants.CENTER);
		lblQty.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblQty.setPreferredSize(new Dimension(32, 28));
		lblQty.setMinimumSize(new Dimension(32, 28));
		lblQty.setMaximumSize(new Dimension(32, 28));
		JButton btnMas = btnCantidad("+", CMD_AUMENTAR + uid);

		if (controlador != null) {
			btnMenos.addActionListener(controlador);
			btnMas.addActionListener(controlador);
		}

		ctrlCantidad.add(btnMenos);
		ctrlCantidad.add(Box.createHorizontalStrut(4));
		ctrlCantidad.add(lblQty);
		ctrlCantidad.add(Box.createHorizontalStrut(4));
		ctrlCantidad.add(btnMas);

		info.add(lblNombre);
		info.add(Box.createVerticalStrut(4));
		info.add(lblDesc);
		info.add(Box.createVerticalStrut(8));
		info.add(ctrlCantidad);

		JPanel derecha = new JPanel(new BorderLayout(0, 8));
		derecha.setOpaque(false);
		derecha.setPreferredSize(new Dimension(100, 0));

		JLabel lblPrecio = new JLabel(String.format("$%.2f", pc.getProducto().getPrecio() * pc.getCantidad()),
				SwingConstants.RIGHT);
		lblPrecio.setFont(new Font("SansSerif", Font.BOLD, 14));
		lblPrecio.setForeground(COLOR_OSCURO);

		JButton btnEliminar = new JButton("X");
		btnEliminar.setActionCommand(CMD_ELIMINAR + uid);
		btnEliminar.setFont(new Font("SansSerif", Font.BOLD, 14));
		btnEliminar.setMargin(new Insets(0, 0, 0, 0));
		btnEliminar.setBorder(new EmptyBorder(0, 0, 0, 0));
		btnEliminar.setBackground(COLOR_ROJO);
		btnEliminar.setForeground(Color.WHITE);
		btnEliminar.setFocusPainted(false);
		btnEliminar.setBorderPainted(false);
		btnEliminar.setOpaque(true);
		btnEliminar.setPreferredSize(new Dimension(42, 42));
		btnEliminar.setMinimumSize(new Dimension(42, 42));
		btnEliminar.setMaximumSize(new Dimension(42, 42));
		btnEliminar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		if (controlador != null)
			btnEliminar.addActionListener(controlador);

		JPanel topDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		topDer.setOpaque(false);
		topDer.add(lblPrecio);

		JPanel botDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		botDer.setOpaque(false);
		botDer.add(btnEliminar);

		derecha.add(topDer, BorderLayout.NORTH);
		derecha.add(botDer, BorderLayout.SOUTH);

		card.add(img, BorderLayout.WEST);
		card.add(info, BorderLayout.CENTER);
		card.add(derecha, BorderLayout.EAST);
		return card;
	}

	private JButton btnCantidad(String texto, String cmd) {
		JButton b = new JButton(texto);
		b.setActionCommand(cmd);
		b.setFont(new Font("SansSerif", Font.BOLD, 14));
		b.setPreferredSize(new Dimension(42, 30));
		b.setMinimumSize(new Dimension(42, 30));
		b.setMaximumSize(new Dimension(42, 30));
		b.setMargin(new Insets(0, 0, 0, 0));
		b.setBorder(new EmptyBorder(0, 0, 0, 0));
		b.setFocusPainted(false);
		b.setBackground(new Color(0xEEEEEE));
		b.setForeground(COLOR_OSCURO);
		b.setBorderPainted(false);
		b.setOpaque(true);
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return b;
	}

	private JLabel etiquetaResumen(String texto) {
		JLabel l = new JLabel(texto);
		l.setFont(new Font("SansSerif", Font.PLAIN, 13));
		l.setForeground(COLOR_GRIS);
		return l;
	}

	private JLabel valorResumen(String valor) {
		JLabel l = new JLabel(valor, SwingConstants.RIGHT);
		l.setFont(new Font("SansSerif", Font.PLAIN, 13));
		l.setForeground(COLOR_OSCURO);
		return l;
	}

	public void setControlador(ActionListener c) {
		this.controlador = c;
		btnPagar.addActionListener(c);
	}
}
