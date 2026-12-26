package gestor;

import util.FotoUtil;
import catalogos.CatalogoTienda;
import enums.TipoJuego;
import productos.*;
import sistema.Sistema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.util.UUID;

/**
 * Panel del panel de control que permite al gestor subir un nuevo producto al
 * catalogo. Contiene campos comunes a todos los productos (nombre, descripcion,
 * stock, precio, categoria, imagen) y una zona de campos especificos que cambia
 * segun el tipo de producto seleccionado (Comic, Figura, Juego de mesa, Pack).
 *
 * El cambio de campos especificos se gestiona con un CardLayout interno.
 */
public class PanelNuevoProducto extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final String TIPO_COMIC = "Comic";
	private static final String TIPO_FIGURA = "Figura";
	private static final String TIPO_JUEGO = "Juego de mesa";
	private static final String TIPO_PACK = "Pack";
	private JTextField campoNombre;
	private JTextArea campoDescripcion;
	private JTextField campoStock;
	private JTextField campoPrecio;
	private JComboBox<String> comboCategoria;
	private JComboBox<String> comboTipo;
	private JLabel lblImagenPlaceholder;
	private JTextField campoPaginas;
	private JTextField campoAutor;
	private JTextField campoEditorial;
	private JTextField campoAño;
	private JTextField campoMarca;
	private JTextField campoMaterial;
	private JTextField campoDimensiones;
	private JTextField campoJugadores;
	private JTextField campoRangoEdad;
	private JComboBox<TipoJuego> comboTipoJuego;
	private JList<ProductoTienda> listaCatalogo;
	private DefaultListModel<ProductoTienda> modeloCatalogo;
	private JList<ProductoTienda> listaProductosPack;
	private DefaultListModel<ProductoTienda> modeloProductosPack;
	private String rutaFotoSeleccionada = null;
	private JButton btnSubir;
	private JPanel panelEspecifico;
	private CardLayout cardEspecifico;

	/**
	 * Construye el panel de subida de nuevo producto.
	 */
	public PanelNuevoProducto() {
		this.setLayout(new BorderLayout(10, 10));
		this.setBackground(Color.WHITE);
		this.setBorder(new EmptyBorder(15, 15, 15, 15));

		JLabel titulo = new JLabel("Subir Nuevo Producto");
		titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
		titulo.setBorder(new EmptyBorder(0, 0, 10, 0));
		this.add(titulo, BorderLayout.NORTH);

		JPanel cuerpo = new JPanel(new BorderLayout(15, 0));
		cuerpo.setOpaque(false);
		cuerpo.add(construirPanelImagen(), BorderLayout.WEST);
		cuerpo.add(construirFormulario(), BorderLayout.CENTER);
		this.add(cuerpo, BorderLayout.CENTER);

		btnSubir = new JButton("Subir Producto");
		btnSubir.setFont(new Font("SansSerif", Font.BOLD, 13));
		btnSubir.setBackground(new Color(34, 160, 70));
		btnSubir.setForeground(Color.WHITE);
		btnSubir.setOpaque(true);
		btnSubir.setBorderPainted(false);
		btnSubir.setFocusPainted(false);
		btnSubir.setPreferredSize(new Dimension(0, 38));
		btnSubir.setActionCommand("SUBIR_PRODUCTO");
		this.add(btnSubir, BorderLayout.SOUTH);
	}

	/**
	 * Construye el panel izquierdo con la zona de imagen y los botones de
	 * seleccion.
	 */
	private JPanel construirPanelImagen() {
		JPanel panel = new JPanel(new BorderLayout(0, 0));
		panel.setPreferredSize(new Dimension(240, 0));
		panel.setBackground(new Color(235, 235, 235));
		panel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

		lblImagenPlaceholder = new JLabel("🖼", SwingConstants.CENTER);
		lblImagenPlaceholder.setFont(new Font("SansSerif", Font.PLAIN, 48));
		lblImagenPlaceholder.setForeground(new Color(160, 160, 160));
		lblImagenPlaceholder.setOpaque(true);
		lblImagenPlaceholder.setBackground(new Color(235, 235, 235));

		JPanel panelBotonesFoto = new JPanel(new GridLayout(2, 1, 0, 3));
		panelBotonesFoto.setOpaque(false);
		panelBotonesFoto.setBorder(new EmptyBorder(5, 6, 6, 6));

		JButton btnSeleccionar = new JButton("📁  Seleccionar foto");
		btnSeleccionar.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnSeleccionar.setFocusPainted(false);
		btnSeleccionar.addActionListener(e -> {
			String ruta = FotoUtil.seleccionar(this);
			if (ruta != null) {
				rutaFotoSeleccionada = ruta;
				actualizarVistaFoto();
			}
		});

		JButton btnQuitar = new JButton("Quitar foto");
		btnQuitar.setFont(new Font("SansSerif", Font.PLAIN, 11));
		btnQuitar.setFocusPainted(false);
		btnQuitar.addActionListener(e -> {
			rutaFotoSeleccionada = null;
			actualizarVistaFoto();
		});

		panelBotonesFoto.add(btnSeleccionar);
		panelBotonesFoto.add(btnQuitar);

		panel.add(lblImagenPlaceholder, BorderLayout.CENTER);
		panel.add(panelBotonesFoto, BorderLayout.SOUTH);
		return panel;
	}

	private void actualizarVistaFoto() {
		ImageIcon icon = FotoUtil.cargar(rutaFotoSeleccionada, 220, 150);
		if (icon != null) {
			lblImagenPlaceholder.setIcon(icon);
			lblImagenPlaceholder.setText(null);
		} else {
			lblImagenPlaceholder.setIcon(null);
			lblImagenPlaceholder.setText("🖼");
			lblImagenPlaceholder.setFont(new Font("SansSerif", Font.PLAIN, 48));
		}
	}

	/**
	 * Construye el formulario derecho con los campos comunes y la zona de campos
	 * especificos.
	 */
	private JPanel construirFormulario() {
		JPanel formulario = new JPanel();
		formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
		formulario.setOpaque(false);

		campoNombre = crearCampoTexto("Nombre del producto");
		campoDescripcion = new JTextArea(3, 20);
		campoDescripcion.setLineWrap(true);
		campoDescripcion.setWrapStyleWord(true);
		JScrollPane scrollDesc = new JScrollPane(campoDescripcion);
		scrollDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
		scrollDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
		campoDescripcion.setText("Descripción");
		campoDescripcion.setForeground(Color.GRAY);
		campoDescripcion.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				if (campoDescripcion.getForeground().equals(Color.GRAY)) {
					campoDescripcion.setText("");
					campoDescripcion.setForeground(Color.BLACK);
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				if (campoDescripcion.getText().isEmpty()) {
					campoDescripcion.setText("Descripción");
					campoDescripcion.setForeground(Color.GRAY);
				}
			}
		});

		campoStock = crearCampoTexto("Unidades disponibles");
		campoPrecio = crearCampoTexto("Precio");

		comboCategoria = new JComboBox<>();
		comboCategoria.addItem("Categoría");
		Sistema.getInstancia().getCategorias().forEach(c -> comboCategoria.addItem(c.getNombre()));
		comboCategoria.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		comboCategoria.setAlignmentX(Component.LEFT_ALIGNMENT);

		comboTipo = new JComboBox<>(new String[] { TIPO_COMIC, TIPO_FIGURA, TIPO_JUEGO, TIPO_PACK });
		comboTipo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		comboTipo.setAlignmentX(Component.LEFT_ALIGNMENT);
		comboTipo.addItemListener(e -> {
			if (e.getStateChange() == ItemEvent.SELECTED) {
				cardEspecifico.show(panelEspecifico, (String) comboTipo.getSelectedItem());
				if (TIPO_PACK.equals(comboTipo.getSelectedItem())) {
					refrescarCatalogoPack();
				}
			}
		});

		cardEspecifico = new CardLayout();
		panelEspecifico = new JPanel(cardEspecifico);
		panelEspecifico.setOpaque(false);
		panelEspecifico.setAlignmentX(Component.LEFT_ALIGNMENT);
		panelEspecifico.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
		panelEspecifico.add(construirCamposComic(), TIPO_COMIC);
		panelEspecifico.add(construirCamposFigura(), TIPO_FIGURA);
		panelEspecifico.add(construirCamposJuego(), TIPO_JUEGO);
		panelEspecifico.add(construirCamposPack(), TIPO_PACK);

		formulario.add(campoNombre);
		formulario.add(Box.createVerticalStrut(6));
		formulario.add(scrollDesc);
		formulario.add(Box.createVerticalStrut(6));
		formulario.add(campoStock);
		formulario.add(Box.createVerticalStrut(6));
		formulario.add(campoPrecio);
		formulario.add(Box.createVerticalStrut(6));
		formulario.add(comboCategoria);
		formulario.add(Box.createVerticalStrut(6));
		formulario.add(new JSeparator());
		formulario.add(Box.createVerticalStrut(4));

		JLabel lblTipo = new JLabel("Tipo de producto");
		lblTipo.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblTipo.setAlignmentX(Component.LEFT_ALIGNMENT);
		formulario.add(lblTipo);
		formulario.add(Box.createVerticalStrut(3));
		formulario.add(comboTipo);
		formulario.add(Box.createVerticalStrut(8));
		formulario.add(panelEspecifico);

		return formulario;
	}

	/**
	 * Crea un JTextField con texto placeholder en gris.
	 */
	private JTextField crearCampoTexto(String placeholder) {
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

	/**
	 * Construye el subpanel de campos especificos para Comic.
	 */
	private JPanel construirCamposComic() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);
		panel.setBorder(new TitledBorder("Datos del cómic"));

		campoPaginas = crearCampoTexto("Número de páginas");
		campoAutor = crearCampoTexto("Autor");
		campoEditorial = crearCampoTexto("Editorial");
		campoAño = crearCampoTexto("Año de publicación");

		panel.add(campoPaginas);
		panel.add(Box.createVerticalStrut(5));
		panel.add(campoAutor);
		panel.add(Box.createVerticalStrut(5));
		panel.add(campoEditorial);
		panel.add(Box.createVerticalStrut(5));
		panel.add(campoAño);
		return panel;
	}

	/**
	 * Construye el subpanel de campos especificos para Figura.
	 */
	private JPanel construirCamposFigura() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);
		panel.setBorder(new TitledBorder("Datos de la figura"));

		campoMarca = crearCampoTexto("Marca");
		campoMaterial = crearCampoTexto("Material");
		campoDimensiones = crearCampoTexto("Dimensiones (ej: 30x15x10 cm)");

		panel.add(campoMarca);
		panel.add(Box.createVerticalStrut(5));
		panel.add(campoMaterial);
		panel.add(Box.createVerticalStrut(5));
		panel.add(campoDimensiones);
		return panel;
	}

	/**
	 * Construye el subpanel de campos especificos para Juego de mesa.
	 */
	private JPanel construirCamposJuego() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setOpaque(false);
		panel.setBorder(new TitledBorder("Datos del juego de mesa"));

		campoJugadores = crearCampoTexto("Número de jugadores");
		campoRangoEdad = crearCampoTexto("Rango de edad (ej: 8+)");
		comboTipoJuego = new JComboBox<>(TipoJuego.values());
		comboTipoJuego.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		comboTipoJuego.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblTipoJuego = new JLabel("Tipo de juego");
		lblTipoJuego.setFont(new Font("SansSerif", Font.PLAIN, 11));
		lblTipoJuego.setAlignmentX(Component.LEFT_ALIGNMENT);

		panel.add(campoJugadores);
		panel.add(Box.createVerticalStrut(5));
		panel.add(campoRangoEdad);
		panel.add(Box.createVerticalStrut(5));
		panel.add(lblTipoJuego);
		panel.add(Box.createVerticalStrut(3));
		panel.add(comboTipoJuego);
		return panel;
	}

	/**
	 * Construye el subpanel de campos especificos para Pack. Muestra dos listas:
	 * productos del catalogo y productos ya añadidos al pack.
	 */
	private JPanel construirCamposPack() {
		JPanel panel = new JPanel(new GridLayout(1, 2, 8, 0));
		panel.setOpaque(false);
		panel.setBorder(new TitledBorder("Productos del pack"));

		modeloCatalogo = new DefaultListModel<>();
		listaCatalogo = new JList<>(modeloCatalogo);
		listaCatalogo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		JScrollPane scrollCatalogo = new JScrollPane(listaCatalogo);
		scrollCatalogo.setBorder(BorderFactory.createTitledBorder("Catalogo"));

		modeloProductosPack = new DefaultListModel<>();
		listaProductosPack = new JList<>(modeloProductosPack);
		listaProductosPack.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		JScrollPane scrollPack = new JScrollPane(listaProductosPack);
		scrollPack.setBorder(BorderFactory.createTitledBorder("En el pack"));

		listaCatalogo.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				if (e.getClickCount() == 2) {
					ProductoTienda seleccionado = listaCatalogo.getSelectedValue();
					if (seleccionado != null && !modeloProductosPack.contains(seleccionado)) {
						modeloProductosPack.addElement(seleccionado);
					}
				}
			}
		});

		listaProductosPack.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				if (e.getClickCount() == 2) {
					ProductoTienda seleccionado = listaProductosPack.getSelectedValue();
					if (seleccionado != null) {
						modeloProductosPack.removeElement(seleccionado);
					}
				}
			}
		});

		panel.add(scrollCatalogo);
		panel.add(scrollPack);
		return panel;
	}

	/**
	 * Rellena la lista del catalogo disponible para el pack con los productos
	 * actuales. Se llama cada vez que el usuario selecciona el tipo Pack.
	 */
	private void refrescarCatalogoPack() {
		modeloCatalogo.clear();
		for (ProductoTienda p : CatalogoTienda.getInstancia().getProductos()) {
			modeloCatalogo.addElement(p);
		}
	}

	/**
	 * Registra el controlador en el boton "Subir Producto". La accion enviada es
	 * "SUBIR_PRODUCTO".
	 *
	 * @param controlador el ActionListener que gestionara la subida
	 */
	public void setControlador(ActionListener controlador) {
		btnSubir.addActionListener(controlador);
	}

	/** @return el tipo de producto seleccionado en el combo */
	public String getTipoSeleccionado() {
		return (String) comboTipo.getSelectedItem();
	}

	/** @return el nombre introducido, o cadena vacia si es el placeholder */
	public String getNombre() {
		return campoNombre.getForeground().equals(Color.GRAY) ? "" : campoNombre.getText().trim();
	}

	/** @return la descripcion introducida */
	public String getDescripcion() {
		return campoDescripcion.getForeground().equals(Color.GRAY) ? "" : campoDescripcion.getText().trim();
	}

	/** @return el stock como entero, o -1 si el campo no es un numero valido */
	public int getStock() {
		try {
			return Integer.parseInt(campoStock.getText().trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	/** @return el precio como float, o -1 si el campo no es un numero valido */
	public float getPrecio() {
		try {
			return Float.parseFloat(campoPrecio.getText().trim().replace(",", "."));
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	/**
	 * @return el nombre de la categoria seleccionada, o null si es la opcion por
	 *         defecto
	 */
	public String getCategoriaSeleccionada() {
		String sel = (String) comboCategoria.getSelectedItem();
		return "Categoría".equals(sel) ? null : sel;
	}

	/** @return paginas del comic como entero, o -1 si no es valido */
	public int getPaginas() {
		try {
			return Integer.parseInt(campoPaginas.getText().trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	/** @return autor del comic */
	public String getAutor() {
		return campoAutor.getForeground().equals(Color.GRAY) ? "" : campoAutor.getText().trim();
	}

	/** @return editorial del comic */
	public String getEditorial() {
		return campoEditorial.getForeground().equals(Color.GRAY) ? "" : campoEditorial.getText().trim();
	}

	/** @return año del comic como entero, o -1 si no es valido */
	public int getAño() {
		try {
			return Integer.parseInt(campoAño.getText().trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	/** @return marca de la figura */
	public String getMarca() {
		return campoMarca.getForeground().equals(Color.GRAY) ? "" : campoMarca.getText().trim();
	}

	/** @return material de la figura */
	public String getMaterial() {
		return campoMaterial.getForeground().equals(Color.GRAY) ? "" : campoMaterial.getText().trim();
	}

	/** @return dimensiones de la figura */
	public String getDimensiones() {
		return campoDimensiones.getForeground().equals(Color.GRAY) ? "" : campoDimensiones.getText().trim();
	}

	/** @return numero de jugadores como entero, o -1 si no es valido */
	public int getNumeroJugadores() {
		try {
			return Integer.parseInt(campoJugadores.getText().trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	/** @return rango de edad del juego */
	public String getRangoEdad() {
		return campoRangoEdad.getForeground().equals(Color.GRAY) ? "" : campoRangoEdad.getText().trim();
	}

	/** @return tipo de juego seleccionado */
	public TipoJuego getTipoJuego() {
		return (TipoJuego) comboTipoJuego.getSelectedItem();
	}

	/** @return lista de productos seleccionados para el pack */
	public DefaultListModel<ProductoTienda> getProductosPack() {
		return modeloProductosPack;
	}

	/**
	 * Valida el formulario, crea el producto del tipo seleccionado y lo añade al
	 * catalogo. Muestra un JOptionPane informando del resultado y limpia el
	 * formulario si tiene exito.
	 */
	public void ejecutarSubida() {
		String nombre = getNombre();
		String desc = getDescripcion();
		int stock = getStock();
		float precio = getPrecio();
		String catNombre = getCategoriaSeleccionada();
		String tipo = getTipoSeleccionado();

		if (nombre.isEmpty()) {
			JOptionPane.showMessageDialog(this, "El nombre del producto es obligatorio.", "Campo vacío",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (stock < 0) {
			JOptionPane.showMessageDialog(this, "Las unidades deben ser un número entero válido (mínimo 0).",
					"Valor inválido", JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (precio < 0) {
			JOptionPane.showMessageDialog(this, "El precio debe ser un número válido (mínimo 0).", "Valor inválido",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		productos.Categoria cat = null;
		if (catNombre != null) {
			for (productos.Categoria c : Sistema.getInstancia().getCategorias()) {
				if (c.getNombre().equals(catNombre)) {
					cat = c;
					break;
				}
			}
		}

		productos.ProductoTienda producto = null;

		switch (tipo) {
		case TIPO_COMIC: {
			int paginas = getPaginas();
			String autor = getAutor();
			String editorial = getEditorial();
			int año = getAño();
			if (paginas <= 0 || autor.isEmpty() || editorial.isEmpty() || año <= 0) {
				JOptionPane.showMessageDialog(this, "Completa todos los campos del cómic.", "Datos incompletos",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			producto = new productos.Comic(java.util.UUID.randomUUID(), nombre, desc,
					rutaFotoSeleccionada != null ? rutaFotoSeleccionada : "", precio, stock, paginas, autor, editorial,
					año);
			break;
		}
		case TIPO_FIGURA: {
			String marca = getMarca();
			String mat = getMaterial();
			String dims = getDimensiones();
			if (marca.isEmpty() || mat.isEmpty() || dims.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Completa todos los campos de la figura.", "Datos incompletos",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			producto = new productos.Figura(java.util.UUID.randomUUID(), nombre, desc,
					rutaFotoSeleccionada != null ? rutaFotoSeleccionada : "", precio, stock, marca, mat, dims);
			break;
		}
		case TIPO_JUEGO: {
			int jugadores = getNumeroJugadores();
			String rangoEdad = getRangoEdad();
			TipoJuego tjuego = getTipoJuego();
			if (jugadores <= 0 || rangoEdad.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Completa todos los campos del juego de mesa.", "Datos incompletos",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			producto = new productos.JuegoDeMesa(java.util.UUID.randomUUID(), nombre, desc,
					rutaFotoSeleccionada != null ? rutaFotoSeleccionada : "", precio, stock, jugadores, rangoEdad,
					tjuego);
			break;
		}
		case TIPO_PACK: {
			DefaultListModel<ProductoTienda> modeloPack = getProductosPack();
			if (modeloPack.getSize() == 0) {
				JOptionPane.showMessageDialog(this, "Añade al menos un producto al pack.", "Pack vacío",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			productos.Pack pack = new productos.Pack(java.util.UUID.randomUUID(), nombre, desc,
					rutaFotoSeleccionada != null ? rutaFotoSeleccionada : "", 0.0f, stock);
			for (int i = 0; i < modeloPack.getSize(); i++) {
				pack.añadeProducto(modeloPack.getElementAt(i));
			}
			float suma = pack.calcularSumaPreciosComponentes();
			if (suma > 0 && precio >= suma) {
				JOptionPane.showMessageDialog(this,
						String.format(
								"El precio del pack (%.2f€) debe ser menor " + "que la suma de sus productos (%.2f€).",
								precio, suma),
						"Precio inválido", JOptionPane.WARNING_MESSAGE);
				return;
			}
			pack.setPrecio(precio);
			producto = pack;
			break;
		}
		default:
			return;
		}

		if (cat != null)
			producto.añadeCategoria(cat);
		CatalogoTienda.getInstancia().altaProducto(producto);

		JOptionPane.showMessageDialog(this, "Producto \"" + nombre + "\" añadido al catálogo correctamente.",
				"Producto añadido", JOptionPane.INFORMATION_MESSAGE);
		limpiarFormulario();
	}

	/**
	 * Limpia todos los campos del formulario, volviendo al estado inicial. Util
	 * para llamar desde el controlador tras una subida exitosa.
	 */
	public void limpiarFormulario() {
		limpiarCampo(campoNombre, "Nombre del producto");
		campoDescripcion.setText("Descripción");
		campoDescripcion.setForeground(Color.GRAY);
		limpiarCampo(campoStock, "Unidades disponibles");
		limpiarCampo(campoPrecio, "Precio");
		comboCategoria.setSelectedIndex(0);
		comboTipo.setSelectedIndex(0);

		limpiarCampo(campoPaginas, "Número de páginas");
		limpiarCampo(campoAutor, "Autor");
		limpiarCampo(campoEditorial, "Editorial");
		limpiarCampo(campoAño, "Año de publicación");

		limpiarCampo(campoMarca, "Marca");
		limpiarCampo(campoMaterial, "Material");
		limpiarCampo(campoDimensiones, "Dimensiones (ej: 30x15x10 cm)");

		limpiarCampo(campoJugadores, "Número de jugadores");
		limpiarCampo(campoRangoEdad, "Rango de edad (ej: 8+)");
		comboTipoJuego.setSelectedIndex(0);

		modeloProductosPack.clear();
		rutaFotoSeleccionada = null;
		actualizarVistaFoto();
	}

	/** Restaura un campo de texto a su estado de placeholder. */
	private void limpiarCampo(JTextField campo, String placeholder) {
		campo.setText(placeholder);
		campo.setForeground(Color.GRAY);
	}
}
