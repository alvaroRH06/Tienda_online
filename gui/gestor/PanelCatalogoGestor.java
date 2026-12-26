package gestor;

import util.FotoUtil;
import catalogos.CatalogoTienda;
import productos.Categoria;
import productos.Comic;
import productos.Figura;
import productos.JuegoDeMesa;
import productos.Pack;
import productos.ProductoTienda;
import productos.Reseña;
import sistema.Sistema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Catálogo de productos para el gestor. añade los botones 
 * "Borrar producto" y "Actualizar" en lugar de "Añadir
 * al Carrito", y gestiona los listeners correspondientes.
 */
public class PanelCatalogoGestor extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final Color COLOR_FONDO = new Color(0xF4F4F4);
	private static final Color COLOR_BORDE = new Color(0xDDDDDD);
	private static final Color COLOR_OSCURO = new Color(0x2B2B2B);
	private JTextField txtBusqueda;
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
	private List<TarjetaProducto> tarjetas = new ArrayList<>();
	private ActionListener controladorTarjetas;

	public PanelCatalogoGestor() {
		setLayout(new BorderLayout());
		setBackground(COLOR_FONDO);
		add(crearBarraFiltros(), BorderLayout.NORTH);
		add(crearAreaProductos(), BorderLayout.CENTER);
		addComponentListener(new java.awt.event.ComponentAdapter() {
			@Override
			public void componentShown(java.awt.event.ComponentEvent e) {
				filtrarYMostrar();
			}
		});
		filtrarYMostrar();
	}

	private JPanel crearBarraFiltros() {
		JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
		barra.setBackground(Color.WHITE);
		barra.setBorder(new MatteBorder(0, 0, 1, 0, COLOR_BORDE));

		txtBusqueda = new JTextField(28);
		txtBusqueda.setFont(new Font("SansSerif", Font.PLAIN, 13));
		txtBusqueda.setBorder(
				BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(5, 8, 5, 8)));
		txtBusqueda.addActionListener(e -> filtrarYMostrar());

		JButton btnBuscar = new JButton("🔍");
		btnBuscar.setFont(new Font("SansSerif", Font.PLAIN, 14));
		btnBuscar.setFocusPainted(false);
		btnBuscar.setContentAreaFilled(false);
		btnBuscar.setBorderPainted(false);
		btnBuscar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnBuscar.addActionListener(e -> filtrarYMostrar());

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
		for (Categoria cat : Sistema.getInstancia().getCategorias()) {
			JCheckBoxMenuItem item = new JCheckBoxMenuItem(cat.getNombre());
			item.addActionListener(e -> filtrarYMostrar());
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

		spinPrecioMin.addChangeListener(e -> filtrarYMostrar());
		spinPrecioMax.addChangeListener(e -> filtrarYMostrar());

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
			r.addActionListener(e -> filtrarYMostrar());
			popup.add(r);
		}
		return popup;
	}

	private JPopupMenu crearPopupOrden() {
		JPopupMenu popup = new JPopupMenu();
		ButtonGroup grupo = new ButtonGroup();
		String[] opciones = { "Puntuación", "Número de comentarios", "Número de ventas", "Alfabético (A-Z)",
				"Alfabético (Z-A)" };
		radiosOrden = new JRadioButtonMenuItem[opciones.length];
		for (int i = 0; i < opciones.length; i++) {
			JRadioButtonMenuItem r = new JRadioButtonMenuItem(opciones[i]);
			if (i == 0)
				r.setSelected(true);
			grupo.add(r);
			radiosOrden[i] = r;
			r.addActionListener(e -> filtrarYMostrar());
			popup.add(r);
		}
		return popup;
	}

	// Área de productos

	private JScrollPane crearAreaProductos() {
		panelGrid = new JPanel(new cliente.WrapLayout(cliente.WrapLayout.LEFT, 12, 12));
		panelGrid.setBackground(COLOR_FONDO);
		panelGrid.setBorder(new EmptyBorder(14, 16, 14, 16));

		JScrollPane scroll = new JScrollPane(panelGrid);
		scroll.setBorder(null);
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		scroll.setBackground(COLOR_FONDO);
		return scroll;
	}

	// filtrado y ordenación

	private void filtrarYMostrar() {
		List<ProductoTienda> resultado = new ArrayList<>(CatalogoTienda.getInstancia().getProductos());

		// Filtro por texto (nombre o descripción)
		String texto = txtBusqueda.getText().trim().toLowerCase();
		if (!texto.isEmpty()) {
			List<ProductoTienda> filtrados = new ArrayList<>();
			for (ProductoTienda p : resultado) {
				String desc = p.getDescripcion() != null ? p.getDescripcion().toLowerCase() : "";
				if (p.getNombre().toLowerCase().contains(texto) || desc.contains(texto)) {
					filtrados.add(p);
				}
			}
			resultado = filtrados;
		}

		// Filtro por categorías (OR: coincide con cualquiera de las seleccionadas)
		List<String> catsSeleccionadas = getCategoriasSeleccionadas();
		if (!catsSeleccionadas.isEmpty()) {
			List<ProductoTienda> filtrados = new ArrayList<>();
			for (ProductoTienda p : resultado) {
				for (Categoria c : p.getCategorias()) {
					if (catsSeleccionadas.contains(c.getNombre())) {
						filtrados.add(p);
						break;
					}
				}
			}
			resultado = filtrados;
		}

		// Filtro por rango de precio
		double min = ((Number) spinPrecioMin.getValue()).doubleValue();
		double max = ((Number) spinPrecioMax.getValue()).doubleValue();
		List<ProductoTienda> filtradosPrecio = new ArrayList<>();
		for (ProductoTienda p : resultado) {
			if (p.getPrecio() >= min && p.getPrecio() <= max)
				filtradosPrecio.add(p);
		}
		resultado = filtradosPrecio;

		// Filtro por valoración mínima
		int estrellas = getValoracionMinima();
		if (estrellas > 0) {
			float minVal = estrellas - 0.5f;
			List<ProductoTienda> filtrados = new ArrayList<>();
			for (ProductoTienda p : resultado) {
				if (p.getValoracionMedia() >= minVal)
					filtrados.add(p);
			}
			resultado = filtrados;
		}

		// Ordenación
		String orden = getOrdenSeleccionado();
		switch (orden) {
		case "Alfabético (A-Z)":
			Collections.sort(resultado, new Comparator<ProductoTienda>() {
				@Override
				public int compare(ProductoTienda a, ProductoTienda b) {
					return a.getNombre().compareToIgnoreCase(b.getNombre());
				}
			});
			break;
		case "Alfabético (Z-A)":
			Collections.sort(resultado, new Comparator<ProductoTienda>() {
				@Override
				public int compare(ProductoTienda a, ProductoTienda b) {
					return b.getNombre().compareToIgnoreCase(a.getNombre());
				}
			});
			break;
		case "Puntuación":
			Collections.sort(resultado, new Comparator<ProductoTienda>() {
				@Override
				public int compare(ProductoTienda a, ProductoTienda b) {
					return Float.compare(b.getValoracionMedia(), a.getValoracionMedia());
				}
			});
			break;
		case "Número de ventas":
			Collections.sort(resultado, new Comparator<ProductoTienda>() {
				@Override
				public int compare(ProductoTienda a, ProductoTienda b) {
					return Integer.compare(b.getVentas(), a.getVentas());
				}
			});
			break;
		case "Número de comentarios":
			Collections.sort(resultado, new Comparator<ProductoTienda>() {
				@Override
				public int compare(ProductoTienda a, ProductoTienda b) {
					return Integer.compare(b.getReseñas().size(), a.getReseñas().size());
				}
			});
			break;
		}

		actualizarProductos(resultado);
	}

	// Repintado del grid

	public void actualizarProductos(List<ProductoTienda> productos) {
		panelGrid.removeAll();
		tarjetas.clear();

		if (productos.isEmpty()) {
			panelGrid.setLayout(new BorderLayout());
			JLabel lblVacio = new JLabel("No se encontraron productos con los filtros seleccionados.",
					SwingConstants.CENTER);
			lblVacio.setForeground(Color.GRAY);
			lblVacio.setFont(new Font("SansSerif", Font.ITALIC, 12));
			panelGrid.add(lblVacio, BorderLayout.CENTER);
		} else {
			panelGrid.setLayout(new cliente.WrapLayout(cliente.WrapLayout.LEFT, 12, 12));

			ActionListener listenerTarjeta = new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					String cmd = e.getActionCommand();
					if (cmd.startsWith("VER_DETALLES_")) {
						ProductoTienda p = buscarProductoPorId(cmd.substring("VER_DETALLES_".length()));
						if (p != null)
							mostrarDetalles(p);
					} else if (cmd.startsWith("ACTUALIZAR_")) {
						ProductoTienda p = buscarProductoPorId(cmd.substring("ACTUALIZAR_".length()));
						if (p != null)
							mostrarActualizar(p);
					} else if (cmd.startsWith("RETIRAR_")) {
						ProductoTienda p = buscarProductoPorId(cmd.substring("RETIRAR_".length()));
						if (p != null)
							confirmarRetirada(p);
					} else if (controladorTarjetas != null) {
						controladorTarjetas.actionPerformed(e);
					}
				}
			};

			for (ProductoTienda p : productos) {
				TarjetaProducto tarjeta = new TarjetaProducto(p);
				tarjeta.setControlador(listenerTarjeta);
				tarjetas.add(tarjeta);
				panelGrid.add(tarjeta);
			}
		}

		panelGrid.revalidate();
		panelGrid.repaint();
	}

	// Ver Detalles

	private void mostrarDetalles(ProductoTienda p) {
		JDialog dialogo = new JDialog(SwingUtilities.getWindowAncestor(this), "Detalles: " + p.getNombre(),
				java.awt.Dialog.ModalityType.APPLICATION_MODAL);
		dialogo.setSize(640, 580);
		dialogo.setMinimumSize(new Dimension(500, 400));
		dialogo.setLocationRelativeTo(this);
		dialogo.setLayout(new BorderLayout());

		JPanel contenido = new JPanel();
		contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
		contenido.setBackground(Color.WHITE);
		contenido.setBorder(new EmptyBorder(18, 22, 18, 22));

		// Foto del producto (si existe)
		ImageIcon iconDetalle = FotoUtil.cargar(p.getFoto(), 200, 130);
		if (iconDetalle != null) {
			JLabel lblFoto = new JLabel(iconDetalle, SwingConstants.LEFT);
			lblFoto.setAlignmentX(Component.LEFT_ALIGNMENT);
			lblFoto.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)));
			contenido.add(lblFoto);
			contenido.add(Box.createVerticalStrut(10));
		}

		JLabel lblNombre = new JLabel(p.getNombre());
		lblNombre.setFont(new Font("SansSerif", Font.BOLD, 18));
		lblNombre.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblTipo = new JLabel(tipoProducto(p));
		lblTipo.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblTipo.setForeground(Color.GRAY);
		lblTipo.setAlignmentX(Component.LEFT_ALIGNMENT);

		contenido.add(lblNombre);
		contenido.add(Box.createVerticalStrut(3));
		contenido.add(lblTipo);
		contenido.add(Box.createVerticalStrut(10));

		JTextArea txtDesc = new JTextArea(p.getDescripcion() != null ? p.getDescripcion() : "Sin descripción.");
		txtDesc.setFont(new Font("SansSerif", Font.PLAIN, 12));
		txtDesc.setForeground(new Color(60, 60, 60));
		txtDesc.setEditable(false);
		txtDesc.setOpaque(false);
		txtDesc.setLineWrap(true);
		txtDesc.setWrapStyleWord(true);
		txtDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
		contenido.add(txtDesc);
		contenido.add(Box.createVerticalStrut(12));

		contenido.add(lineaInfo("Precio:", String.format("%.2f €", p.getPrecio())));
		contenido.add(Box.createVerticalStrut(4));
		contenido.add(lineaInfo("Stock:", p.getStock() + " uds."));
		contenido.add(Box.createVerticalStrut(4));
		contenido.add(lineaInfo("Stock reservado:", p.getStockReservado() + " uds."));
		contenido.add(Box.createVerticalStrut(4));
		contenido.add(lineaInfo("Ventas:", String.valueOf(p.getVentas())));
		contenido.add(Box.createVerticalStrut(4));

		JPanel filaVal = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		filaVal.setOpaque(false);
		filaVal.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel lblValEtq = new JLabel("Valoración:  ");
		lblValEtq.setFont(new Font("SansSerif", Font.BOLD, 12));
		JLabel lblEstrellas = new JLabel(construirEstrellas(p.getValoracionMedia()));
		lblEstrellas.setFont(new Font("SansSerif", Font.PLAIN, 14));
		lblEstrellas.setForeground(new Color(255, 180, 0));
		JLabel lblValNum = new JLabel(
				String.format("  %.1f / 5  (%d valoraciones)", p.getValoracionMedia(), p.getReseñas().size()));
		lblValNum.setFont(new Font("SansSerif", Font.PLAIN, 12));
		filaVal.add(lblValEtq);
		filaVal.add(lblEstrellas);
		filaVal.add(lblValNum);
		contenido.add(filaVal);
		contenido.add(Box.createVerticalStrut(4));

		StringBuilder sbCats = new StringBuilder();
		for (Categoria c : p.getCategorias()) {
			if (sbCats.length() > 0)
				sbCats.append(", ");
			sbCats.append(c.getNombre());
		}
		contenido.add(lineaInfo("Categorías:", sbCats.length() > 0 ? sbCats.toString() : "Sin categorías"));
		contenido.add(Box.createVerticalStrut(12));

		contenido.add(separador());
		contenido.add(Box.createVerticalStrut(8));
		JLabel lblTituloEsp = new JLabel("Información específica");
		lblTituloEsp.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblTituloEsp.setAlignmentX(Component.LEFT_ALIGNMENT);
		contenido.add(lblTituloEsp);
		contenido.add(Box.createVerticalStrut(6));
		añadirInfoEspecifica(contenido, p);
		contenido.add(Box.createVerticalStrut(14));

		contenido.add(separador());
		contenido.add(Box.createVerticalStrut(8));
		JLabel lblTituloReseñas = new JLabel("Valoraciones y comentarios (" + p.getReseñas().size() + ")");
		lblTituloReseñas.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblTituloReseñas.setAlignmentX(Component.LEFT_ALIGNMENT);
		contenido.add(lblTituloReseñas);
		contenido.add(Box.createVerticalStrut(8));

		if (p.getReseñas().isEmpty()) {
			JLabel lblSin = new JLabel("Este producto aún no tiene valoraciones.");
			lblSin.setFont(new Font("SansSerif", Font.ITALIC, 11));
			lblSin.setForeground(Color.GRAY);
			lblSin.setAlignmentX(Component.LEFT_ALIGNMENT);
			contenido.add(lblSin);
		} else {
			DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
			for (Reseña r : p.getReseñas()) {
				contenido.add(construirTarjetaReseña(r, fmt));
				contenido.add(Box.createVerticalStrut(6));
			}
		}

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

	private JPanel lineaInfo(String etiqueta, String valor) {
		JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		fila.setOpaque(false);
		fila.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel lbl = new JLabel(etiqueta + "  ");
		lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
		JLabel val = new JLabel(valor);
		val.setFont(new Font("SansSerif", Font.PLAIN, 12));
		fila.add(lbl);
		fila.add(val);
		return fila;
	}

	private JSeparator separador() {
		JSeparator sep = new JSeparator();
		sep.setAlignmentX(Component.LEFT_ALIGNMENT);
		sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
		return sep;
	}

	private void añadirInfoEspecifica(JPanel contenido, ProductoTienda p) {
		if (p instanceof Comic) {
			Comic c = (Comic) p;
			contenido.add(lineaInfo("Autor:", c.getAutor()));
			contenido.add(Box.createVerticalStrut(4));
			contenido.add(lineaInfo("Editorial:", c.getEditorial()));
			contenido.add(Box.createVerticalStrut(4));
			contenido.add(lineaInfo("Páginas:", String.valueOf(c.getNumeroPaginas())));
			contenido.add(Box.createVerticalStrut(4));
			contenido.add(lineaInfo("Año:", String.valueOf(c.getAño())));
		} else if (p instanceof Figura) {
			Figura f = (Figura) p;
			contenido.add(lineaInfo("Marca:", f.getMarca()));
			contenido.add(Box.createVerticalStrut(4));
			contenido.add(lineaInfo("Material:", f.getMaterial()));
			contenido.add(Box.createVerticalStrut(4));
			contenido.add(lineaInfo("Dimensiones:", f.getDimensiones()));
		} else if (p instanceof JuegoDeMesa) {
			JuegoDeMesa j = (JuegoDeMesa) p;
			contenido.add(lineaInfo("Jugadores:", String.valueOf(j.getNumeroJugadores())));
			contenido.add(Box.createVerticalStrut(4));
			contenido.add(lineaInfo("Rango de edad:", j.getRangoEdad()));
			contenido.add(Box.createVerticalStrut(4));
			contenido.add(lineaInfo("Tipo:", j.getTipo() != null ? j.getTipo().name() : "—"));
		} else if (p instanceof Pack) {
			Pack pk = (Pack) p;
			JLabel lblComp = new JLabel("Componentes:");
			lblComp.setFont(new Font("SansSerif", Font.BOLD, 12));
			lblComp.setAlignmentX(Component.LEFT_ALIGNMENT);
			contenido.add(lblComp);
			for (ProductoTienda comp : pk.getProductos()) {
				JLabel item = new JLabel(
						"  • " + comp.getNombre() + "  (" + String.format("%.2f €", comp.getPrecio()) + ")");
				item.setFont(new Font("SansSerif", Font.PLAIN, 11));
				item.setAlignmentX(Component.LEFT_ALIGNMENT);
				contenido.add(item);
				contenido.add(Box.createVerticalStrut(2));
			}
			contenido.add(Box.createVerticalStrut(4));
			contenido.add(
					lineaInfo("Precio de componentes:", String.format("%.2f €", pk.calcularSumaPreciosComponentes())));
		} else {
			JLabel lblGenerico = new JLabel("No hay información adicional disponible.");
			lblGenerico.setFont(new Font("SansSerif", Font.ITALIC, 11));
			lblGenerico.setForeground(Color.GRAY);
			lblGenerico.setAlignmentX(Component.LEFT_ALIGNMENT);
			contenido.add(lblGenerico);
		}
	}

	private JPanel construirTarjetaReseña(Reseña r, DateTimeFormatter fmt) {
		JPanel tarjeta = new JPanel();
		tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
		tarjeta.setBackground(new Color(250, 250, 250));
		tarjeta.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)),
				new EmptyBorder(8, 10, 8, 10)));
		tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT);
		tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

		JPanel cabecera = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		cabecera.setOpaque(false);
		cabecera.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblEst = new JLabel(estrellasFijas(r.getPuntuacion()));
		lblEst.setFont(new Font("SansSerif", Font.PLAIN, 13));
		lblEst.setForeground(new Color(255, 180, 0));

		JLabel lblFecha = new JLabel("   " + fmt.format(r.getFechaComentario()));
		lblFecha.setFont(new Font("SansSerif", Font.PLAIN, 10));
		lblFecha.setForeground(Color.GRAY);

		cabecera.add(lblEst);
		cabecera.add(lblFecha);

		JLabel lblComentario = new JLabel("<html><p style='width:520px'>" + r.getComentario() + "</p></html>");
		lblComentario.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblComentario.setAlignmentX(Component.LEFT_ALIGNMENT);

		tarjeta.add(cabecera);
		tarjeta.add(Box.createVerticalStrut(4));
		tarjeta.add(lblComentario);
		return tarjeta;
	}

	// Actualizar 

	private void mostrarActualizar(ProductoTienda p) {
		JDialog dialogo = new JDialog(SwingUtilities.getWindowAncestor(this), "Actualizar: " + p.getNombre(),
				java.awt.Dialog.ModalityType.APPLICATION_MODAL);
		dialogo.setSize(470, 380);
		dialogo.setLocationRelativeTo(this);
		dialogo.setResizable(false);
		dialogo.setLayout(new BorderLayout());

		JPanel contenido = new JPanel(new GridBagLayout());
		contenido.setBackground(Color.WHITE);
		contenido.setBorder(new EmptyBorder(15, 20, 10, 20));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 5, 6, 5);
		gbc.anchor = GridBagConstraints.WEST;

		// Foto
		final String[] nuevaRutaFoto = { p.getFoto() };
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		contenido.add(new JLabel("Foto:"), gbc);

		JPanel panelFoto = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
		panelFoto.setOpaque(false);
		JLabel lblMiniatura = new JLabel();
		lblMiniatura.setPreferredSize(new Dimension(60, 60));
		lblMiniatura.setBackground(new Color(220, 220, 220));
		lblMiniatura.setOpaque(true);
		lblMiniatura.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
		lblMiniatura.setHorizontalAlignment(SwingConstants.CENTER);
		Runnable actualizarMiniatura = () -> {
			ImageIcon ic = FotoUtil.cargar(nuevaRutaFoto[0], 60, 60);
			if (ic != null) {
				lblMiniatura.setIcon(ic);
				lblMiniatura.setText(null);
			} else {
				lblMiniatura.setIcon(null);
				lblMiniatura.setText("🖼");
			}
		};
		actualizarMiniatura.run();

		JButton btnCambiarFoto = new JButton("Cambiar foto");
		btnCambiarFoto.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnCambiarFoto.setFocusPainted(false);
		btnCambiarFoto.addActionListener(e -> {
			String ruta = FotoUtil.seleccionar(dialogo);
			if (ruta != null) {
				nuevaRutaFoto[0] = ruta;
				actualizarMiniatura.run();
			}
		});
		JButton btnQuitarFoto = new JButton("Quitar");
		btnQuitarFoto.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnQuitarFoto.setFocusPainted(false);
		btnQuitarFoto.addActionListener(e -> {
			nuevaRutaFoto[0] = "";
			actualizarMiniatura.run();
		});

		panelFoto.add(lblMiniatura);
		panelFoto.add(btnCambiarFoto);
		panelFoto.add(btnQuitarFoto);
		gbc.gridx = 1;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		contenido.add(panelFoto, gbc);

		// Nombre
		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		contenido.add(new JLabel("Nombre:"), gbc);
		JTextField campoNombre = new JTextField(p.getNombre(), 26);
		gbc.gridx = 1;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		contenido.add(campoNombre, gbc);

		// Descripción
		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		contenido.add(new JLabel("Descripción:"), gbc);
		JTextArea areaDesc = new JTextArea(p.getDescripcion() != null ? p.getDescripcion() : "", 4, 26);
		areaDesc.setLineWrap(true);
		areaDesc.setWrapStyleWord(true);
		JScrollPane scrollDesc = new JScrollPane(areaDesc);
		scrollDesc.setPreferredSize(new Dimension(0, 80));
		gbc.gridx = 1;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		contenido.add(scrollDesc, gbc);

		// Precio
		gbc.gridx = 0;
		gbc.gridy = 3;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		contenido.add(new JLabel("Precio (€):"), gbc);
		JSpinner spinPrecio = new JSpinner(new SpinnerNumberModel((double) p.getPrecio(), 0.0, 999999.0, 0.5));
		JSpinner.NumberEditor edPrecio = new JSpinner.NumberEditor(spinPrecio, "#.##");
		spinPrecio.setEditor(edPrecio);
		edPrecio.getTextField().setColumns(10);
		gbc.gridx = 1;
		gbc.fill = GridBagConstraints.NONE;
		contenido.add(spinPrecio, gbc);

		// Stock — ajuste acumulado que solo se aplica al guardar
		final int[] ajuste = { 0 };

		gbc.gridx = 0;
		gbc.gridy = 4;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		JLabel lblStockActual = new JLabel("Stock actual: " + p.getStock());
		lblStockActual.setFont(new Font("SansSerif", Font.BOLD, 12));
		contenido.add(lblStockActual, gbc);

		JPanel panelStock = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
		panelStock.setOpaque(false);
		JSpinner spinCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 99999, 1));
		((JSpinner.DefaultEditor) spinCantidad.getEditor()).getTextField().setColumns(5);
		JButton btnAñadir = new JButton("Añadir");
		JButton btnRetirar = new JButton("Retirar");
		btnAñadir.setFocusPainted(false);
		btnRetirar.setFocusPainted(false);
		btnAñadir.addActionListener(e -> {
			int n = ((Number) spinCantidad.getValue()).intValue();
			ajuste[0] += n;
			lblStockActual.setText("Stock actual: " + (p.getStock() + ajuste[0])
					+ (ajuste[0] != 0 ? "  (pendiente: " + (ajuste[0] > 0 ? "+" : "") + ajuste[0] + ")" : ""));
		});
		btnRetirar.addActionListener(e -> {
			int n = ((Number) spinCantidad.getValue()).intValue();
			if (p.getStock() + ajuste[0] - n < 0) {
				JOptionPane.showMessageDialog(dialogo,
						"No puedes retirar más unidades de las disponibles (" + (p.getStock() + ajuste[0]) + ").",
						"Stock insuficiente", JOptionPane.WARNING_MESSAGE);
				return;
			}
			ajuste[0] -= n;
			lblStockActual.setText("Stock actual: " + (p.getStock() + ajuste[0])
					+ (ajuste[0] != 0 ? "  (pendiente: " + (ajuste[0] > 0 ? "+" : "") + ajuste[0] + ")" : ""));
		});
		panelStock.add(spinCantidad);
		panelStock.add(btnAñadir);
		panelStock.add(btnRetirar);
		gbc.gridx = 1;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		contenido.add(panelStock, gbc);

		if (p instanceof Pack) {
			Pack pk = (Pack) p;
			gbc.gridx = 0;
			gbc.gridy = 5;
			gbc.gridwidth = 2;
			gbc.fill = GridBagConstraints.HORIZONTAL;
			JLabel lblNota = new JLabel("<html><i>Pack: el precio debe ser menor que la suma de componentes ("
					+ String.format("%.2f €", pk.calcularSumaPreciosComponentes()) + ").</i></html>");
			lblNota.setFont(new Font("SansSerif", Font.PLAIN, 10));
			lblNota.setForeground(new Color(120, 80, 0));
			contenido.add(lblNota, gbc);
			gbc.gridwidth = 1;
		}

		// Panel inferior
		JPanel panelBotones = new JPanel(new BorderLayout());
		panelBotones.setBackground(new Color(245, 245, 245));
		panelBotones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));

		JLabel lblError = new JLabel(" ");
		lblError.setForeground(new Color(200, 40, 40));
		lblError.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblError.setBorder(new EmptyBorder(0, 10, 0, 0));

		JPanel botDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		botDerecha.setOpaque(false);

		JButton btnCancelar = new JButton("Cancelar");
		btnCancelar.setFocusPainted(false);
		btnCancelar.addActionListener(e -> dialogo.dispose());

		JButton btnGuardar = new JButton("Guardar cambios");
		btnGuardar.setBackground(COLOR_OSCURO);
		btnGuardar.setForeground(Color.WHITE);
		btnGuardar.setOpaque(true);
		btnGuardar.setBorderPainted(false);
		btnGuardar.setFocusPainted(false);
		btnGuardar.addActionListener(e -> {
			String nuevoNombre = campoNombre.getText().trim();
			if (nuevoNombre.isEmpty()) {
				lblError.setText("El nombre no puede estar vacío.");
				return;
			}
			float nuevoPrecio = ((Number) spinPrecio.getValue()).floatValue();
			if (nuevoPrecio < 0) {
				lblError.setText("El precio no puede ser negativo.");
				return;
			}
			if (p instanceof Pack) {
				Pack pk = (Pack) p;
				if (nuevoPrecio >= pk.calcularSumaPreciosComponentes() && pk.calcularSumaPreciosComponentes() > 0) {
					lblError.setText("El precio del pack debe ser menor que la suma de sus componentes.");
					return;
				}
			}

			p.setNombre(nuevoNombre);
			p.setDescription(areaDesc.getText().trim());
			p.setPrecio(nuevoPrecio);
			p.setFoto(nuevaRutaFoto[0]);

			if (ajuste[0] > 0) {
				p.añadirStock(ajuste[0]);
			} else if (ajuste[0] < 0) {
				p.retirarStock(-ajuste[0]);
			}

			dialogo.dispose();
			filtrarYMostrar();
			Sistema.getInstancia().guardarFichero("datos.dat");
			JOptionPane.showMessageDialog(PanelCatalogoGestor.this,
					"Producto \"" + nuevoNombre + "\" actualizado correctamente.", "Actualizado",
					JOptionPane.INFORMATION_MESSAGE);
		});

		botDerecha.add(btnCancelar);
		botDerecha.add(btnGuardar);
		panelBotones.add(lblError, BorderLayout.WEST);
		panelBotones.add(botDerecha, BorderLayout.EAST);

		dialogo.add(contenido, BorderLayout.CENTER);
		dialogo.add(panelBotones, BorderLayout.SOUTH);
		dialogo.setVisible(true);
	}

	// Helpers internos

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

	private JLabel etiqueta(String t) {
		JLabel l = new JLabel(t);
		l.setFont(new Font("SansSerif", Font.PLAIN, 12));
		return l;
	}

	private void formatSpinner(JSpinner s) {
		((JSpinner.DefaultEditor) s.getEditor()).getTextField().setColumns(6);
	}

	private ProductoTienda buscarProductoPorId(String uuidStr) {
		try {
			UUID id = UUID.fromString(uuidStr);
			return CatalogoTienda.getInstancia().buscarPorID(id);
		} catch (IllegalArgumentException ex) {
			return null;
		}
	}

	private String tipoProducto(ProductoTienda p) {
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

	private String construirEstrellas(float val) {
		int n = Math.round(val);
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < 5; i++)
			sb.append(i < n ? "★" : "☆");
		return sb.toString();
	}

	private String estrellasFijas(int n) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < 5; i++)
			sb.append(i < n ? "★" : "☆");
		return sb.toString();
	}

	// Getters de estado de filtros

	private List<String> getCategoriasSeleccionadas() {
		List<String> sel = new ArrayList<>();
		for (JCheckBoxMenuItem c : checksCategorias) {
			if (c.isSelected())
				sel.add(c.getText());
		}
		return sel;
	}

	private int getValoracionMinima() {
		if (radiosValoracion == null)
			return 0;
		for (int i = 1; i < radiosValoracion.length; i++) {
			if (radiosValoracion[i].isSelected())
				return 6 - i;
		}
		return 0;
	}

	private String getOrdenSeleccionado() {
		if (radiosOrden == null)
			return "Puntuación";
		for (JRadioButtonMenuItem r : radiosOrden) {
			if (r.isSelected())
				return r.getText();
		}
		return "Puntuación";
	}

	// API pública

	public List<TarjetaProducto> getTarjetas() {
		return tarjetas;
	}

	public void setControlador(ActionListener controlador) {
		this.controladorTarjetas = controlador;
	}

	// Retirar producto

	private void confirmarRetirada(ProductoTienda producto) {
		boolean enUso = productoEnCarritosOPedidos(producto);
		String mensaje = enUso
				? "<html>Este producto está en el carrito o pedido activo de algún cliente.<br>"
						+ "Si lo retiras, desaparecerá del catálogo público, pero se mantendrá<br>"
						+ "para esos clientes. ¿Deseas continuar?</html>"
				: "¿Retirar «" + producto.getNombre() + "» del catálogo? Esta acción no se puede deshacer.";
		int tipo = enUso ? JOptionPane.WARNING_MESSAGE : JOptionPane.QUESTION_MESSAGE;
		int resp = JOptionPane.showConfirmDialog(this, mensaje,
				enUso ? "Advertencia: producto en uso" : "Confirmar retirada", JOptionPane.YES_NO_OPTION, tipo);
		if (resp != JOptionPane.YES_OPTION)
			return;

		CatalogoTienda.getInstancia().bajaProducto(producto);
		Sistema.getInstancia().guardarFichero("datos.dat");
		filtrarYMostrar();
	}

	private boolean productoEnCarritosOPedidos(ProductoTienda producto) {
		for (usuarios.Usuario u : Sistema.getInstancia().getUsuarios()) {
			if (!(u instanceof usuarios.Cliente))
				continue;
			usuarios.Cliente c = (usuarios.Cliente) u;
			for (pedidos.ProductoCarrito pc : c.getCarritoCliente().getProductos()) {
				if (pc.getProducto().getID().equals(producto.getID()))
					return true;
			}
			for (pedidos.Pedido p : c.getPedidosCliente()) {
				if (p.getEstado() == enums.EstadoPedido.recogido)
					continue;
				for (pedidos.ProductoCarrito pc : p.getProductosComprados()) {
					if (pc.getProducto().getID().equals(producto.getID()))
						return true;
				}
			}
		}
		return false;
	}
}
