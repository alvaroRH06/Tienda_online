package cliente;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

import enums.EstadoPedido;
import pedidos.Pedido;
import pedidos.ProductoCarrito;

/**
 * Vista MVC de la sección de pedidos del cliente. Muestra la lista de pedidos
 * paginados y permite navegar entre páginas.
 */
public class PanelMisPedidos extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final int PEDIDOS_POR_PAG = 5;

	private static final Color COLOR_FONDO = new Color(0xF8F8F8);
	private static final Color COLOR_CARD = Color.WHITE;
	private static final Color COLOR_BORDE = new Color(0xDDDDDD);
	private static final Color COLOR_VERDE = new Color(0x27AE60);
	private static final Color COLOR_NARANJA = new Color(0xE67E22);
	private static final Color COLOR_ROJO = new Color(0xE74C3C);
	private static final Color COLOR_GRIS = new Color(0x888888);

	private JPanel panelLista;
	private JPanel panelPaginacion;
	private JLabel lblTitulo;

	private List<Pedido> todosPedidos = new ArrayList<>();
	private int paginaActual = 0;

	public PanelMisPedidos() {
		setLayout(new BorderLayout());
		setBackground(COLOR_FONDO);

		add(crearCabecera(), BorderLayout.NORTH);
		add(crearAreaLista(), BorderLayout.CENTER);
		add(crearPaginacion(), BorderLayout.SOUTH);
	}

	private JPanel crearCabecera() {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 14));
		p.setBackground(COLOR_CARD);
		p.setBorder(new MatteBorder(0, 0, 1, 0, COLOR_BORDE));
		lblTitulo = new JLabel("Gestión de Pedidos");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
		p.add(lblTitulo);
		return p;
	}

	private JScrollPane crearAreaLista() {
		panelLista = new JPanel();
		panelLista.setLayout(new BoxLayout(panelLista, BoxLayout.Y_AXIS));
		panelLista.setBackground(COLOR_FONDO);
		panelLista.setBorder(new EmptyBorder(14, 20, 14, 20));

		JScrollPane scroll = new JScrollPane(panelLista);
		scroll.setBorder(null);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		return scroll;
	}

	private JPanel crearPaginacion() {
		panelPaginacion = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 10));
		panelPaginacion.setBackground(COLOR_CARD);
		panelPaginacion.setBorder(new MatteBorder(1, 0, 0, 0, COLOR_BORDE));
		return panelPaginacion;
	}

	public void actualizarVista(List<Pedido> pedidos) {
		this.todosPedidos = new ArrayList<>(pedidos);
		this.paginaActual = 0;
		refrescar();
	}

	private void refrescar() {
		panelLista.removeAll();

		if (todosPedidos.isEmpty()) {
			JLabel vacio = new JLabel("No tienes pedidos todavía.", SwingConstants.CENTER);
			vacio.setFont(new Font("SansSerif", Font.ITALIC, 14));
			vacio.setForeground(COLOR_GRIS);
			vacio.setAlignmentX(CENTER_ALIGNMENT);
			panelLista.add(Box.createVerticalStrut(50));
			panelLista.add(vacio);
		} else {
			int desde = paginaActual * PEDIDOS_POR_PAG;
			int hasta = Math.min(desde + PEDIDOS_POR_PAG, todosPedidos.size());

			for (int i = desde; i < hasta; i++) {
				panelLista.add(crearTarjeta(todosPedidos.get(i)));
				panelLista.add(Box.createVerticalStrut(10));
			}
		}

		panelLista.revalidate();
		panelLista.repaint();
		refrescarPaginacion();
	}

	private JPanel crearTarjeta(Pedido p) {
		JPanel card = new JPanel(new BorderLayout(0, 8));
		card.setBackground(COLOR_CARD);
		card.setBorder(
				BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(12, 16, 12, 16)));
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

		JPanel fTop = new JPanel(new BorderLayout());
		fTop.setOpaque(false);

		String shortId = p.getId().toString().substring(0, 4).toUpperCase();
		JLabel lblId = new JLabel("Pedido # '" + shortId);
		lblId.setFont(new Font("SansSerif", Font.BOLD, 13));

		String fecha = p.getFechaPedido().toLocalDate().toString();
		JLabel lblFecha = new JLabel("Fecha: " + fecha);
		lblFecha.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblFecha.setForeground(COLOR_GRIS);

		fTop.add(lblId, BorderLayout.WEST);
		fTop.add(lblFecha, BorderLayout.EAST);

		JPanel fArts = new JPanel();
		fArts.setLayout(new BoxLayout(fArts, BoxLayout.Y_AXIS));
		fArts.setOpaque(false);

		JLabel lblArtTit = new JLabel("Artículo");
		lblArtTit.setFont(new Font("SansSerif", Font.PLAIN, 12));
		fArts.add(lblArtTit);

		for (ProductoCarrito pc : p.getProductosComprados()) {
			JLabel lpc = new JLabel(pc.getCantidad() + "x " + pc.getProducto().getNombre());
			lpc.setFont(new Font("SansSerif", Font.PLAIN, 12));
			lpc.setForeground(new Color(0x444444));
			fArts.add(lpc);
		}

		JPanel fBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
		fBottom.setOpaque(false);

		JLabel lblEstadoTxt = new JLabel("Estado:");
		lblEstadoTxt.setFont(new Font("SansSerif", Font.PLAIN, 12));

		JLabel badge = crearBadge(p.getEstado());

		fBottom.add(lblEstadoTxt);
		fBottom.add(badge);

		if (p.getEstado() == EstadoPedido.listo) {
			JLabel lblCod = new JLabel("Código recogida: " + p.getCodigoRecogida());
			lblCod.setFont(new Font("SansSerif", Font.ITALIC, 11));
			lblCod.setForeground(new Color(0x2980B9));
			fArts.add(lblCod);
		}

		card.add(fTop, BorderLayout.NORTH);
		card.add(fArts, BorderLayout.CENTER);
		card.add(fBottom, BorderLayout.SOUTH);
		return card;
	}

	private JLabel crearBadge(EstadoPedido estado) {
		JLabel badge = new JLabel(estadoTexto(estado), SwingConstants.CENTER);
		badge.setFont(new Font("SansSerif", Font.BOLD, 11));
		badge.setForeground(Color.WHITE);
		badge.setOpaque(true);
		badge.setBackground(estadoColor(estado));
		badge.setBorder(new EmptyBorder(3, 12, 3, 12));
		badge.setPreferredSize(new Dimension(120, 24));
		return badge;
	}

	private Color estadoColor(EstadoPedido e) {
		switch (e) {
		case pagado:
			return COLOR_ROJO;
		case enPreparacion:
			return COLOR_NARANJA;
		case listo:
			return COLOR_VERDE;
		default:
			return COLOR_GRIS;
		}
	}

	private String estadoTexto(EstadoPedido e) {
		switch (e) {
		case pagado:
			return "Pagado";
		case enPreparacion:
			return "En preparación";
		case listo:
			return "Listo";
		case recogido:
			return "Recogido";
		default:
			return e.name();
		}
	}

	private void refrescarPaginacion() {
		panelPaginacion.removeAll();

		int totalPags = totalPaginas();
		if (totalPags <= 1) {
			panelPaginacion.revalidate();
			panelPaginacion.repaint();
			return;
		}

		panelPaginacion.add(btnPag("<<", 0, paginaActual > 0));
		panelPaginacion.add(btnPag("<", paginaActual - 1, paginaActual > 0));

		for (int i = 0; i < totalPags; i++) {
			int idx = i;
			JButton b = new JButton(String.valueOf(i + 1));
			b.setFont(new Font("SansSerif", i == paginaActual ? Font.BOLD : Font.PLAIN, 12));
			b.setForeground(i == paginaActual ? new Color(0x2980B9) : COLOR_GRIS);
			b.setContentAreaFilled(false);
			b.setBorderPainted(false);
			b.setFocusPainted(false);
			b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			b.addActionListener(e -> {
				paginaActual = idx;
				refrescar();
			});
			panelPaginacion.add(b);
		}

		panelPaginacion.add(btnPag(">", paginaActual + 1, paginaActual < totalPags - 1));
		panelPaginacion.add(btnPag(">>", totalPags - 1, paginaActual < totalPags - 1));

		panelPaginacion.revalidate();
		panelPaginacion.repaint();
	}

	private JButton btnPag(String texto, int destino, boolean habilitado) {
		JButton b = new JButton(texto);
		b.setFont(new Font("SansSerif", Font.PLAIN, 12));
		b.setForeground(habilitado ? new Color(0x2980B9) : COLOR_GRIS);
		b.setContentAreaFilled(false);
		b.setBorderPainted(false);
		b.setFocusPainted(false);
		b.setEnabled(habilitado);
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		b.addActionListener(e -> {
			paginaActual = destino;
			refrescar();
		});
		return b;
	}

	private int totalPaginas() {
		return (int) Math.ceil((double) todosPedidos.size() / PEDIDOS_POR_PAG);
	}
}
