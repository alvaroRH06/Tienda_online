package cliente;

import catalogos.CatalogoTienda;
import pedidos.Carrito;
import pedidos.ProductoCarrito;
import productos.Comic;
import productos.Figura;
import productos.JuegoDeMesa;
import productos.Pack;
import productos.ProductoTienda;
import sistema.Sistema;
import usuarios.Cliente;

import java.awt.*;

/**
 * Controlador MVC del panel de catálogo del cliente.
 * Gestiona búsqueda, filtrado y la interacción con los botones de cada producto.
 */
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.stream.*;
import javax.swing.*;
import javax.swing.border.*;

public class ControladorCatalogo implements ActionListener {

	private final PanelCatalogo vista;
	@SuppressWarnings("unused")
	private final Sistema sistema;
	private final Cliente clienteActivo;
	private Runnable irALogin;

	public ControladorCatalogo(PanelCatalogo vista, Sistema sistema, Cliente clienteActivo) {
		this.vista = vista;
		this.sistema = sistema;
		this.clienteActivo = clienteActivo;
		vista.setControlador(this);
		cargarCatalogo();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String cmd = e.getActionCommand();

		if (PanelCatalogo.CMD_BUSCAR.equals(cmd) || PanelCatalogo.CMD_FILTRAR.equals(cmd)) {
			aplicarFiltros();
		} else if (cmd.startsWith(PanelCatalogo.CMD_VER_DETALLES)) {
			onVerDetalles(cmd.substring(PanelCatalogo.CMD_VER_DETALLES.length()));
		} else if (cmd.startsWith(PanelCatalogo.CMD_AÑADIR_CARRITO)) {
			onAñadirCarrito(cmd.substring(PanelCatalogo.CMD_AÑADIR_CARRITO.length()));
		}
	}

	public void recargar() {
		cargarCatalogo();
	}

	/**
	 * Permite al ControladorClienteFrame inyectar el callback de vuelta al login
	 * (modo invitado).
	 */
	public void setIrALogin(Runnable r) {
		this.irALogin = r;
	}

	private void cargarCatalogo() {
		vista.actualizarProductos(CatalogoTienda.getInstancia().getProductos());
	}

	private boolean clienteHaCompradoProducto(ProductoTienda producto) {
		if (clienteActivo == null)
			return false;
		for (pedidos.Pedido pedido : clienteActivo.getPedidosCliente()) {
			for (ProductoCarrito item : pedido.getProductosComprados()) {
				if (item.getProducto().getID().equals(producto.getID())) {
					return true;
				}
			}
		}
		return false;
	}

	private void aplicarFiltros() {
		Stream<ProductoTienda> stream = CatalogoTienda.getInstancia().getProductos().stream();

		String q = vista.getTextoBusqueda();
		if (!q.isEmpty()) {
			String ql = q.toLowerCase();
			stream = stream.filter(
					p -> p.getNombre().toLowerCase().contains(ql) || p.getDescripcion().toLowerCase().contains(ql));
		}

		List<String> cats = vista.getCategoriasSeleccionadas();
		if (!cats.isEmpty()) {
			stream = stream.filter(p -> p.getCategorias().stream().anyMatch(c -> cats.contains(c.getNombre())));
		}

		double min = vista.getPrecioMin();
		double max = vista.getPrecioMax();
		stream = stream.filter(p -> p.getPrecio() >= min && p.getPrecio() <= max);

		int valMin = vista.getValoracionMinima();
		if (valMin > 0)
			stream = stream.filter(p -> p.getValoracionMedia() >= valMin);

		switch (vista.getOrdenSeleccionado()) {
		case PanelCatalogo.ORD_PUNTUACION:
			stream = stream.sorted((a, b) -> Float.compare(b.getValoracionMedia(), a.getValoracionMedia()));
			break;
		case PanelCatalogo.ORD_COMENTARIOS:
			stream = stream.sorted((a, b) -> b.getReseñas().size() - a.getReseñas().size());
			break;
		case PanelCatalogo.ORD_VENTAS:
			stream = stream.sorted((a, b) -> b.getVentas() - a.getVentas());
			break;
		case PanelCatalogo.ORD_AZ:
			stream = stream.sorted(Comparator.comparing(ProductoTienda::getNombre));
			break;
		case PanelCatalogo.ORD_ZA:
			stream = stream.sorted((a, b) -> b.getNombre().compareTo(a.getNombre()));
			break;
		default:
			break;
		}

		vista.actualizarProductos(stream.collect(Collectors.toList()));
	}

	private void onVerDetalles(String uuidStr) {
		ProductoTienda p = buscarProducto(uuidStr);
		if (p == null)
			return;

		Window owner = SwingUtilities.getWindowAncestor(vista);
		Frame frame = (owner instanceof Frame) ? (Frame) owner : null;
		JDialog dlg = new JDialog(frame, p.getNombre(), true);
		dlg.setSize(620, 500);
		dlg.setLocationRelativeTo(vista);
		dlg.setResizable(false);

		JPanel root = new JPanel(new BorderLayout(0, 0));
		root.setBackground(Color.WHITE);

		JPanel panelImg = new JPanel(new BorderLayout());
		panelImg.setBackground(new Color(0xEEEEEE));
		panelImg.setPreferredSize(new Dimension(210, 0));
		panelImg.setBorder(new MatteBorder(0, 0, 0, 1, new Color(0xDDDDDD)));

		JLabel lblImg = new JLabel("✕", SwingConstants.CENTER);
		lblImg.setFont(new Font("SansSerif", Font.PLAIN, 40));
		lblImg.setForeground(new Color(0xAAAAAA));
		panelImg.add(lblImg, BorderLayout.CENTER);

		JLabel lblTipo = new JLabel(tipoBadge(p), SwingConstants.CENTER);
		lblTipo.setFont(new Font("SansSerif", Font.BOLD, 11));
		lblTipo.setForeground(Color.WHITE);
		lblTipo.setBackground(tipoColor(p));
		lblTipo.setOpaque(true);
		lblTipo.setBorder(new EmptyBorder(6, 0, 6, 0));
		panelImg.add(lblTipo, BorderLayout.SOUTH);

		JPanel panelInfo = new JPanel();
		panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
		panelInfo.setBackground(Color.WHITE);
		panelInfo.setBorder(new EmptyBorder(20, 20, 20, 20));

		JLabel lblNombre = new JLabel("<html><b>" + p.getNombre() + "</b></html>");
		lblNombre.setFont(new Font("SansSerif", Font.BOLD, 18));
		lblNombre.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel panelCats = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
		panelCats.setOpaque(false);
		panelCats.setAlignmentX(Component.LEFT_ALIGNMENT);
		for (productos.Categoria cat : p.getCategorias()) {
			JLabel badge = new JLabel(cat.getNombre());
			badge.setFont(new Font("SansSerif", Font.PLAIN, 10));
			badge.setBackground(new Color(0xEEEEEE));
			badge.setForeground(new Color(0x555555));
			badge.setOpaque(true);
			badge.setBorder(new EmptyBorder(2, 6, 2, 6));
			panelCats.add(badge);
		}

		JLabel lblPrecio = new JLabel(String.format("$%.2f", p.getPrecio()));
		lblPrecio.setFont(new Font("SansSerif", Font.BOLD, 22));
		lblPrecio.setForeground(new Color(0x2B2B2B));
		lblPrecio.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblStars = new JLabel(estrellas(p.getValoracionMedia()) + String.format("  (%.1f/5 — %d reseña%s)",
				p.getValoracionMedia(), p.getReseñas().size(), p.getReseñas().size() == 1 ? "" : "s"));
		lblStars.setFont(new Font("SansSerif", Font.PLAIN, 13));
		lblStars.setForeground(new Color(0xFFAA00));
		lblStars.setAlignmentX(Component.LEFT_ALIGNMENT);

		JTextArea txtDesc = new JTextArea(p.getDescripcion());
		txtDesc.setFont(new Font("SansSerif", Font.PLAIN, 12));
		txtDesc.setForeground(new Color(0x555555));
		txtDesc.setEditable(false);
		txtDesc.setLineWrap(true);
		txtDesc.setWrapStyleWord(true);
		txtDesc.setOpaque(false);
		txtDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
		txtDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

		JSeparator sep = new JSeparator();
		sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
		sep.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel panelEspecifico = crearPanelEspecifico(p);
		panelEspecifico.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblStock = new JLabel("Stock disponible: " + p.getStock() + " unidades");
		lblStock.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblStock.setForeground(p.getStock() > 0 ? new Color(0x27AE60) : new Color(0xE74C3C));
		lblStock.setAlignmentX(Component.LEFT_ALIGNMENT);

		panelInfo.add(lblNombre);
		panelInfo.add(Box.createVerticalStrut(6));
		panelInfo.add(panelCats);
		panelInfo.add(Box.createVerticalStrut(10));
		panelInfo.add(lblPrecio);
		panelInfo.add(Box.createVerticalStrut(4));
		panelInfo.add(lblStars);
		panelInfo.add(Box.createVerticalStrut(8));
		panelInfo.add(txtDesc);
		panelInfo.add(Box.createVerticalStrut(10));
		panelInfo.add(sep);
		panelInfo.add(Box.createVerticalStrut(10));
		panelInfo.add(panelEspecifico);
		panelInfo.add(Box.createVerticalStrut(10));
		panelInfo.add(lblStock);
		panelInfo.add(Box.createVerticalGlue());

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		panelBotones.setBackground(new Color(0xF5F5F5));
		panelBotones.setBorder(new MatteBorder(1, 0, 0, 0, new Color(0xDDDDDD)));

		JButton btnCerrar = new JButton("Cerrar");
		btnCerrar.setFocusPainted(false);
		btnCerrar.addActionListener(ev -> dlg.dispose());

		JButton btnCarrito = new JButton("Añadir al Carrito");
		btnCarrito.setBackground(new Color(0x2B2B2B));
		btnCarrito.setForeground(Color.WHITE);
		btnCarrito.setFocusPainted(false);
		btnCarrito.setOpaque(true);
		btnCarrito.setBorderPainted(false);
		btnCarrito.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnCarrito.addActionListener(ev -> {
			dlg.dispose();
			onAñadirCarrito(p.getID().toString());
		});

		panelBotones.add(btnCerrar);

		JButton btnVerResenas = new JButton("Ver reseñas");
		btnVerResenas.setFont(new Font("SansSerif", Font.PLAIN, 10));
		btnVerResenas.setFocusPainted(false);
		btnVerResenas.setBackground(new Color(0xF0F0F0));
		btnVerResenas.setForeground(new Color(0x2B2B2B));
		btnVerResenas.setOpaque(true);
		btnVerResenas.setBorderPainted(false);
		btnVerResenas.setBorder(new EmptyBorder(5, 6, 5, 6));
		btnVerResenas.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnVerResenas.addActionListener(ev -> mostrarDialogoResenas(dlg, p));
		panelBotones.add(btnVerResenas);

		if (clienteActivo != null) {
			if (clienteHaCompradoProducto(p)) {
				JButton btnResena = new JButton("Añadir reseña");
				btnResena.setBackground(new Color(0x2B2B2B));
				btnResena.setForeground(Color.WHITE);
				btnResena.setFocusPainted(false);
				btnResena.setOpaque(true);
				btnResena.setBorderPainted(false);
				btnResena.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
				btnResena.addActionListener(ev -> {
					mostrarDialogoResena(dlg, p, lblStars);
				});
				panelBotones.add(btnResena);
			}
			panelBotones.add(btnCarrito);
		}

		JScrollPane scrollInfo = new JScrollPane(panelInfo);
		scrollInfo.setBorder(null);
		scrollInfo.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

		root.add(panelImg, BorderLayout.WEST);
		root.add(scrollInfo, BorderLayout.CENTER);
		root.add(panelBotones, BorderLayout.SOUTH);

		dlg.setContentPane(root);
		dlg.setVisible(true);
	}

	private void mostrarDialogoResena(Component owner, ProductoTienda producto, JLabel lblStars) {
		Window ventana = SwingUtilities.getWindowAncestor(owner);
		JDialog dlg = new JDialog(ventana instanceof Frame ? (Frame) ventana : null, "Añadir reseña", true);
		dlg.setSize(420, 320);
		dlg.setLocationRelativeTo(owner);
		dlg.setResizable(false);

		JPanel contenido = new JPanel();
		contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
		contenido.setBorder(new EmptyBorder(16, 16, 16, 16));
		contenido.setBackground(Color.WHITE);

		JLabel lblTitulo = new JLabel("Escribe tu reseña");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
		lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel panelPuntuacion = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
		panelPuntuacion.setOpaque(false);
		panelPuntuacion.setAlignmentX(Component.LEFT_ALIGNMENT);
		panelPuntuacion.add(new JLabel("Puntuación:"));

		JComboBox<String> comboPuntuacion = new JComboBox<>(
				new String[] { "1 - ★☆☆☆☆", "2 - ★★☆☆☆", "3 - ★★★☆☆", "4 - ★★★★☆", "5 - ★★★★★" });
		comboPuntuacion.setSelectedIndex(4);
		panelPuntuacion.add(comboPuntuacion);

		JLabel lblComentario = new JLabel("Comentario:");
		lblComentario.setAlignmentX(Component.LEFT_ALIGNMENT);

		JTextArea txtComentario = new JTextArea(6, 32);
		txtComentario.setLineWrap(true);
		txtComentario.setWrapStyleWord(true);
		txtComentario.setBorder(new LineBorder(new Color(0xDDDDDD), 1));

		JScrollPane scrollComentario = new JScrollPane(txtComentario);
		scrollComentario.setAlignmentX(Component.LEFT_ALIGNMENT);
		scrollComentario.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		scrollComentario.setPreferredSize(new Dimension(360, 140));

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		panelBotones.setOpaque(false);
		panelBotones.setAlignmentX(Component.LEFT_ALIGNMENT);

		JButton btnCancelar = new JButton("Cancelar");
		btnCancelar.addActionListener(e -> dlg.dispose());

		JButton btnEnviar = new JButton("Enviar reseña");
		btnEnviar.setBackground(new Color(0x2B2B2B));
		btnEnviar.setForeground(Color.WHITE);
		btnEnviar.setFocusPainted(false);
		btnEnviar.setOpaque(true);
		btnEnviar.setBorderPainted(false);
		btnEnviar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnEnviar.addActionListener(e -> {
			String comentario = txtComentario.getText().trim();
			if (comentario.isEmpty()) {
				JOptionPane.showMessageDialog(dlg, "Escribe un comentario para tu reseña.", "Comentario requerido",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			int puntuacion = comboPuntuacion.getSelectedIndex() + 1;
			producto.añadirReseña(new productos.Reseña(puntuacion, comentario));
			lblStars.setText(estrellas(producto.getValoracionMedia())
					+ String.format("  (%.1f/5 — %d reseña%s)", producto.getValoracionMedia(),
							producto.getReseñas().size(), producto.getReseñas().size() == 1 ? "" : "s"));
			cargarCatalogo();
			JOptionPane.showMessageDialog(dlg, "Tu reseña ha sido añadida.", "Reseña enviada",
					JOptionPane.INFORMATION_MESSAGE);
			dlg.dispose();
		});

		panelBotones.add(btnCancelar);
		panelBotones.add(btnEnviar);

		contenido.add(lblTitulo);
		contenido.add(Box.createVerticalStrut(12));
		contenido.add(panelPuntuacion);
		contenido.add(Box.createVerticalStrut(10));
		contenido.add(lblComentario);
		contenido.add(scrollComentario);
		contenido.add(Box.createVerticalStrut(14));
		contenido.add(panelBotones);

		dlg.setContentPane(contenido);
		dlg.setVisible(true);
	}

	private void mostrarDialogoResenas(Component owner, ProductoTienda producto) {
		if (producto.getReseñas().isEmpty()) {
			JOptionPane.showMessageDialog(owner, "Este producto aún no tiene reseñas.", "Sin reseñas",
					JOptionPane.INFORMATION_MESSAGE);
			return;
		}

		Window ventana = SwingUtilities.getWindowAncestor(owner);
		JDialog dlg = new JDialog(ventana instanceof Frame ? (Frame) ventana : null,
				"Reseñas de " + producto.getNombre(), true);
		dlg.setSize(620, 460);
		dlg.setLocationRelativeTo(owner);
		dlg.setResizable(false);

		JPanel contenido = new JPanel();
		contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
		contenido.setBorder(new EmptyBorder(16, 16, 16, 16));
		contenido.setBackground(Color.WHITE);

		JLabel lblTitulo = new JLabel("Reseñas de " + producto.getNombre());
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
		lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

		contenido.add(lblTitulo);
		contenido.add(Box.createVerticalStrut(12));

		javax.swing.border.Border cardBorder = new CompoundBorder(new LineBorder(new Color(0xDDDDDD), 1),
				new EmptyBorder(10, 10, 10, 10));

		java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

		JPanel listaResenas = new JPanel();
		listaResenas.setLayout(new BoxLayout(listaResenas, BoxLayout.Y_AXIS));
		listaResenas.setOpaque(false);
		listaResenas.setAlignmentX(Component.LEFT_ALIGNMENT);

		for (productos.Reseña res : producto.getReseñas()) {
			JPanel tarjeta = new JPanel();
			tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
			tarjeta.setBackground(new Color(0xFAFAFA));
			tarjeta.setBorder(new CompoundBorder(cardBorder, new EmptyBorder(8, 8, 8, 8)));
			tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT);
			tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

			JLabel lblPuntos = new JLabel(
					estrellas(res.getPuntuacion()) + String.format("  %d/5", res.getPuntuacion()));
			lblPuntos.setFont(new Font("SansSerif", Font.BOLD, 12));
			lblPuntos.setForeground(new Color(0xFFAA00));
			lblPuntos.setAlignmentX(Component.LEFT_ALIGNMENT);

			JTextArea txtComentario = new JTextArea(res.getComentario());
			txtComentario.setFont(new Font("SansSerif", Font.PLAIN, 12));
			txtComentario.setForeground(new Color(0x333333));
			txtComentario.setLineWrap(true);
			txtComentario.setWrapStyleWord(true);
			txtComentario.setEditable(false);
			txtComentario.setOpaque(false);
			txtComentario.setFocusable(false);
			txtComentario.setBorder(null);
			txtComentario.setAlignmentX(Component.LEFT_ALIGNMENT);
			txtComentario.setMaximumSize(new Dimension(560, Integer.MAX_VALUE));
			txtComentario.setPreferredSize(new Dimension(560, txtComentario.getPreferredSize().height));

			JLabel lblFecha = new JLabel(fmt.format(res.getFechaComentario()));
			lblFecha.setFont(new Font("SansSerif", Font.PLAIN, 10));
			lblFecha.setForeground(new Color(0x777777));
			lblFecha.setAlignmentX(Component.LEFT_ALIGNMENT);

			tarjeta.add(lblPuntos);
			tarjeta.add(Box.createVerticalStrut(4));
			tarjeta.add(txtComentario);
			tarjeta.add(Box.createVerticalStrut(8));
			tarjeta.add(lblFecha);
			tarjeta.add(Box.createVerticalStrut(10));
			listaResenas.add(tarjeta);
			listaResenas.add(Box.createVerticalStrut(10));
		}

		JButton btnCerrar = new JButton("Cerrar");
		btnCerrar.setAlignmentX(Component.RIGHT_ALIGNMENT);
		btnCerrar.addActionListener(e -> dlg.dispose());

		contenido.add(listaResenas);
		contenido.add(Box.createVerticalStrut(12));
		contenido.add(btnCerrar);

		JPanel wrapper = new JPanel(new BorderLayout());
		wrapper.setBackground(Color.WHITE);
		wrapper.add(contenido, BorderLayout.NORTH);

		JScrollPane scroll = new JScrollPane(wrapper, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
				JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setBorder(null);
		scroll.getViewport().setBackground(Color.WHITE);

		dlg.setContentPane(scroll);
		dlg.setVisible(true);
	}

	private JPanel crearPanelEspecifico(ProductoTienda p) {
		JPanel panel = new JPanel(new GridLayout(0, 2, 8, 4));
		panel.setOpaque(false);

		if (p instanceof Comic) {
			Comic c = (Comic) p;
			panel.add(fila("Autor:", c.getAutor()));
			panel.add(fila("Editorial:", c.getEditorial()));
			panel.add(fila("Año:", String.valueOf(c.getAño())));
			panel.add(fila("Páginas:", String.valueOf(c.getNumeroPaginas())));
		} else if (p instanceof Figura) {
			Figura f = (Figura) p;
			panel.add(fila("Marca:", f.getMarca()));
			panel.add(fila("Material:", f.getMaterial()));
			panel.add(fila("Dimensiones:", f.getDimensiones()));
		} else if (p instanceof JuegoDeMesa) {
			JuegoDeMesa j = (JuegoDeMesa) p;
			panel.add(fila("Jugadores:", String.valueOf(j.getNumeroJugadores())));
			panel.add(fila("Edad:", j.getRangoEdad()));
			panel.add(fila("Tipo:", j.getTipo().name()));
		} else if (p instanceof Pack) {
			Pack pack = (Pack) p;
			panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
			JLabel lbl = new JLabel("Contenido del pack (" + pack.getProductos().size() + " artículos):");
			lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
			panel.add(lbl);
			for (ProductoTienda item : pack.getProductos()) {
				JLabel li = new JLabel("  • " + item.getNombre() + String.format(" ($%.2f)", item.getPrecio()));
				li.setFont(new Font("SansSerif", Font.PLAIN, 11));
				li.setForeground(new Color(0x555555));
				panel.add(li);
			}
		}
		return panel;
	}

	private JPanel fila(String etiqueta, String valor) {
		JPanel p = new JPanel(new BorderLayout(4, 0));
		p.setOpaque(false);
		JLabel lbl = new JLabel(etiqueta);
		lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
		lbl.setForeground(new Color(0x888888));
		JLabel val = new JLabel(valor);
		val.setFont(new Font("SansSerif", Font.PLAIN, 11));
		p.add(lbl, BorderLayout.WEST);
		p.add(val, BorderLayout.CENTER);
		return p;
	}

	private String tipoBadge(ProductoTienda p) {
		if (p instanceof Comic)
			return "Cómic";
		if (p instanceof Figura)
			return "Figura";
		if (p instanceof JuegoDeMesa)
			return "Juego de Mesa";
		if (p instanceof Pack)
			return "Pack";
		return "Producto";
	}

	private Color tipoColor(ProductoTienda p) {
		if (p instanceof Comic)
			return new Color(0x2980B9);
		if (p instanceof Figura)
			return new Color(0x8E44AD);
		if (p instanceof JuegoDeMesa)
			return new Color(0x27AE60);
		if (p instanceof Pack)
			return new Color(0xD35400);
		return new Color(0x555555);
	}

	private String estrellas(float v) {
		int n = Math.round(v);
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < 5; i++)
			sb.append(i < n ? "★" : "☆");
		return sb.toString();
	}

	private String esc(String s) {
		if (s == null)
			return "";
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'",
				"&#39;");
	}

	private void mostrarDialogoLoginRequerido() {
		java.awt.Window owner = javax.swing.SwingUtilities.getWindowAncestor(vista);
		new DialogoRegistroRequerido(owner, irALogin).setVisible(true);
	}

	private void onAñadirCarrito(String uuidStr) {
		if (clienteActivo == null) {
			mostrarDialogoLoginRequerido();
			return;
		}

		ProductoTienda producto = buscarProducto(uuidStr);
		if (producto == null)
			return;

		Carrito carrito = clienteActivo.getCarritoCliente();

		for (ProductoCarrito pc : carrito.getProductos()) {
			if (pc.getProducto().getID().toString().equals(uuidStr)) {
				JOptionPane.showMessageDialog(vista,
						"\"" + producto.getNombre() + "\" ya esta en el carrito.\n"
								+ "Puedes cambiar la cantidad desde el carrito.",
						"Ya en el carrito", JOptionPane.INFORMATION_MESSAGE);
				return;
			}
		}

		if (producto.getStock() <= 0) {
			JOptionPane.showMessageDialog(vista, "No hay stock disponible de \"" + producto.getNombre() + "\".",
					"Sin stock", JOptionPane.WARNING_MESSAGE);
			return;
		}

		carrito.añadirProducto(new ProductoCarrito(producto, 1));
		JOptionPane.showMessageDialog(vista, "\"" + producto.getNombre() + "\" añadido al carrito.", "Añadido",
				JOptionPane.INFORMATION_MESSAGE);
	}

	private ProductoTienda buscarProducto(String uuidStr) {
		try {
			return CatalogoTienda.getInstancia().buscarPorID(UUID.fromString(uuidStr));
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
}
