package empleado;

import util.FotoUtil;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentListener;

import productos.Categoria;
import productos.ProductoTienda;

/**
 * Panel para crear productos nuevos desde la vista de empleado.
 * Gestiona formulario, foto, categorías y constructor de packs.
 */
public class PanelNuevoProducto extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final String CMD_SUBIR = "NP_SUBIR";
    public static final String CMD_TIPO_CAMBIO = "NP_TIPO_CAMBIO";
    public static final String CMD_BUSCAR_PACK = "PACK_BUSCAR";
    public static final String CMD_AÑADIR_PACK = "PACK_AÑADIR";
    public static final String CMD_QUITAR_PACK = "PACK_QUITAR";

    private static final String TIPO_COMIC = "Comic";
    private static final String TIPO_FIGURA = "Figura";
    private static final String TIPO_JUEGO = "Juego de Mesa";

    private static final Color COLOR_FONDO = new Color(0xF4F4F4);
    private static final Color COLOR_CARD = Color.WHITE;
    private static final Color COLOR_BORDE = new Color(0xDDDDDD);
    private static final Color COLOR_VERDE = new Color(0x27AE60);
    private static final Color COLOR_ROJO = new Color(0xC0392B);
    private static final Color COLOR_AZUL = new Color(0x2980B9);
    private static final Color COLOR_IMG_BG = new Color(0xDDDDDD);
    private static final Color COLOR_LABEL = new Color(0x555555);

    private JTextField txtNombre;
    private JTextArea txtDescripcion;
    private JTextField txtUnidades;
    private JTextField txtPrecio;
    private JComboBox<String> cbTipo;
    private CardLayout cardDinamico;
    private JPanel panelDinamico;
    private JTextField txtPaginas;
    private JTextField txtAutor;
    private JTextField txtEditorial;
    private JTextField txtAño;
    private JTextField txtMarca;
    private JTextField txtMaterial;
    private JTextField txtDimensiones;
    private JTextField txtJugadores;
    private JTextField txtRangoEdad;
    private JComboBox<String> cbTipoJuego;
    private JList<String> listaCategorias;
    private JCheckBox chkPack;

    //Foto igual que en gestor.PanelNuevoProducto
    private String rutaFotoSeleccionada = null;
    private JLabel lblImagenPlaceholder;

    //Constructor de Packsd
    private JPanel panelConstructorPacks;
    private JTextField txtBuscadorPack;
    private JButton btnBuscarPack;
    private JComboBox<String> cbResultados;
    private JButton btnAñadirPack;
    private JList<String> listaPack;
    private DefaultListModel<String> modeloPack;
    private JButton btnQuitarPack;

    private List<ProductoTienda> productosResultado = new ArrayList<>();
    private List<ProductoTienda> productosEnPack = new ArrayList<>();

    private JButton btnSubir;

    /**
     * Construye el panel y monta todas las secciones de la interfaz.
     */
    public PanelNuevoProducto() {
        setLayout(new BorderLayout());
        setBackground(COLOR_FONDO);
        add(crearTitulo(), BorderLayout.NORTH);
        add(crearFormulario(), BorderLayout.CENTER);
        add(crearBotonSubir(), BorderLayout.SOUTH);
    }

    //Título

    /**
     * Crea la cabecera con el título del formulario.
     */
    private JPanel crearTitulo() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        p.setBackground(COLOR_CARD);
        p.setBorder(new MatteBorder(0, 0, 1, 0, COLOR_BORDE));
        JLabel lbl = new JLabel("Subir Nuevo Producto");
        lbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        p.add(lbl);
        return p;
    }

    //Formulario principal

    /**
     * Crea el formulario principal con scroll.
     */
    private JScrollPane crearFormulario() {
        JPanel contenedor = new JPanel(new BorderLayout(20, 0));
        contenedor.setBackground(COLOR_CARD);
        contenedor.setBorder(new EmptyBorder(20, 24, 20, 24));
        contenedor.add(crearAreaImagen(), BorderLayout.WEST);
        contenedor.add(crearCampos(), BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(contenedor);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        return scroll;
    }

    //Panel de imagen igual al de gestor.PanelNuevoProducto.construirPanelImagen)

    /**
     * Crea el área de imagen con botones de seleccionar y quitar foto.
     */
    private JPanel crearAreaImagen() {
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

    /**
     * Refresca la miniatura de foto mostrada en el formulario.
     */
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

    //Campos del formulario

    /**
     * Crea la columna de campos comunes y específicos del producto.
     */
    private JPanel crearCampos() {
        JPanel campos = new JPanel();
        campos.setLayout(new BoxLayout(campos, BoxLayout.Y_AXIS));
        campos.setBackground(COLOR_CARD);

        txtNombre = campo("Nombre del producto");
        txtUnidades = campo("Unidades disponibles");
        txtPrecio = campo("Precio");

        txtDescripcion = new JTextArea(3, 20);
        txtDescripcion.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        txtDescripcion.setBorder(
                BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(5, 8, 5, 8)));
        JScrollPane sdesc = envolver(txtDescripcion, 72);

        cbTipo = new JComboBox<>(new String[] { TIPO_COMIC, TIPO_FIGURA, TIPO_JUEGO });
        cbTipo.setActionCommand(CMD_TIPO_CAMBIO);
        estilCombo(cbTipo);

        cardDinamico = new CardLayout();
        panelDinamico = new JPanel(cardDinamico);
        panelDinamico.setBackground(COLOR_CARD);
        panelDinamico.setAlignmentX(LEFT_ALIGNMENT);
        panelDinamico.add(crearPanelComic(), TIPO_COMIC);
        panelDinamico.add(crearPanelFigura(), TIPO_FIGURA);
        panelDinamico.add(crearPanelJuego(), TIPO_JUEGO);
        cardDinamico.show(panelDinamico, TIPO_COMIC);

        listaCategorias = new JList<>();
        listaCategorias.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        listaCategorias.setVisibleRowCount(4);
        listaCategorias.setFont(new Font("SansSerif", Font.PLAIN, 12));
        listaCategorias.setBorder(new EmptyBorder(4, 6, 4, 6));
        JScrollPane scrollCat = new JScrollPane(listaCategorias);
        scrollCat.setBorder(new LineBorder(COLOR_BORDE, 1));
        scrollCat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        scrollCat.setAlignmentX(LEFT_ALIGNMENT);

        chkPack = new JCheckBox("¿Es un pack?");
        chkPack.setFont(new Font("SansSerif", Font.PLAIN, 12));
        chkPack.setBackground(COLOR_CARD);
        chkPack.setAlignmentX(LEFT_ALIGNMENT);
        chkPack.addItemListener(e -> alternarConstructorPacks());

        panelConstructorPacks = crearConstructorPacks();
        panelConstructorPacks.setVisible(false);

        campos.add(txtNombre);
        campos.add(v(8));
        campos.add(sdesc);
        campos.add(v(8));
        campos.add(txtUnidades);
        campos.add(v(8));
        campos.add(txtPrecio);
        campos.add(v(12));
        campos.add(etiqueta("Tipo de Producto *"));
        campos.add(v(4));
        campos.add(cbTipo);
        campos.add(v(8));
        campos.add(panelDinamico);
        campos.add(v(14));
        campos.add(separador());
        campos.add(v(10));
        campos.add(etiqueta("Categoría en el Catálogo"));
        campos.add(v(4));
        campos.add(scrollCat);
        campos.add(v(14));
        campos.add(chkPack);
        campos.add(v(8));
        campos.add(panelConstructorPacks);
        return campos;
    }

    //Constructor de Packs

    /**
     * Crea la sección para construir packs con búsqueda y lista.
     */
    private JPanel crearConstructorPacks() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_CARD);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setBorder(new LineBorder(new Color(0xCCCCCC), 1));

        JLabel lblTitle = etiqueta("Constructor de Packs");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        panel.add(lblTitle);
        panel.add(v(8));

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelBusqueda.setBackground(COLOR_CARD);
        panelBusqueda.setAlignmentX(LEFT_ALIGNMENT);
        panelBusqueda.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        txtBuscadorPack = new JTextField(20);
        txtBuscadorPack.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txtBuscadorPack.setPreferredSize(new Dimension(200, 28));
        txtBuscadorPack.setBorder(
                BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(3, 6, 3, 6)));

        btnBuscarPack = new JButton("🔍 Buscar");
        btnBuscarPack.setActionCommand(CMD_BUSCAR_PACK);
        btnBuscarPack.setFont(new Font("SansSerif", Font.PLAIN, 11));
        btnBuscarPack.setFocusPainted(false);
        btnBuscarPack.setBackground(new Color(0x3498DB));
        btnBuscarPack.setForeground(Color.WHITE);
        btnBuscarPack.setOpaque(true);
        btnBuscarPack.setBorderPainted(false);
        btnBuscarPack.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        panelBusqueda.add(txtBuscadorPack);
        panelBusqueda.add(btnBuscarPack);
        panel.add(panelBusqueda);
        panel.add(v(6));

        panel.add(etiqueta("Resultados de búsqueda:"));
        panel.add(v(4));

        cbResultados = new JComboBox<>();
        cbResultados.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cbResultados.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cbResultados.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(cbResultados);
        panel.add(v(6));

        btnAñadirPack = new JButton("➕ Añadir al Pack");
        btnAñadirPack.setActionCommand(CMD_AÑADIR_PACK);
        btnAñadirPack.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnAñadirPack.setBackground(COLOR_VERDE);
        btnAñadirPack.setForeground(Color.WHITE);
        btnAñadirPack.setOpaque(true);
        btnAñadirPack.setBorderPainted(false);
        btnAñadirPack.setFocusPainted(false);
        btnAñadirPack.setMaximumSize(new Dimension(200, 30));
        btnAñadirPack.setAlignmentX(LEFT_ALIGNMENT);
        btnAñadirPack.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        panel.add(btnAñadirPack);
        panel.add(v(10));

        panel.add(etiqueta("Productos en el Pack:"));
        panel.add(v(4));

        modeloPack = new DefaultListModel<>();
        listaPack = new JList<>(modeloPack);
        listaPack.setFont(new Font("SansSerif", Font.PLAIN, 12));
        listaPack.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaPack.setBorder(new EmptyBorder(4, 6, 4, 6));

        JScrollPane scrollPack = new JScrollPane(listaPack);
        scrollPack.setBorder(new LineBorder(COLOR_BORDE, 1));
        scrollPack.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        scrollPack.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(scrollPack);
        panel.add(v(6));

        btnQuitarPack = new JButton("➖ Quitar del Pack");
        btnQuitarPack.setActionCommand(CMD_QUITAR_PACK);
        btnQuitarPack.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnQuitarPack.setBackground(COLOR_ROJO);
        btnQuitarPack.setForeground(Color.WHITE);
        btnQuitarPack.setOpaque(true);
        btnQuitarPack.setBorderPainted(false);
        btnQuitarPack.setFocusPainted(false);
        btnQuitarPack.setMaximumSize(new Dimension(200, 30));
        btnQuitarPack.setAlignmentX(LEFT_ALIGNMENT);
        btnQuitarPack.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        panel.add(btnQuitarPack);

        return panel;
    }

    /**
     * Muestra u oculta el constructor de packs según el checkbox.
     */
    private void alternarConstructorPacks() {
        boolean esPack = chkPack.isSelected();
        panelDinamico.setVisible(!esPack);
        panelConstructorPacks.setVisible(esPack);
        if (!esPack)
            limpiarConstructorPacks();
    }

    /**
     * Crea el subformulario específico para cómics.
     */
    private JPanel crearPanelComic() {
        txtPaginas = campo("Numero de paginas");
        txtAutor = campo("Autor");
        txtEditorial = campo("Editorial");
        txtAño = campo("Año de publicacion");
        JPanel p = panelVertical();
        p.add(txtPaginas);
        p.add(v(8));
        p.add(txtAutor);
        p.add(v(8));
        p.add(txtEditorial);
        p.add(v(8));
        p.add(txtAño);
        p.add(v(8));
        return p;
    }

    /**
     * Crea el subformulario específico para figuras.
     */
    private JPanel crearPanelFigura() {
        txtMarca = campo("Marca");
        txtMaterial = campo("Material");
        txtDimensiones = campo("Dimensiones (ej: 10x5x5 cm)");
        JPanel p = panelVertical();
        p.add(txtMarca);
        p.add(v(8));
        p.add(txtMaterial);
        p.add(v(8));
        p.add(txtDimensiones);
        p.add(v(8));
        return p;
    }

    /**
     * Crea el subformulario específico para juegos de mesa.
     */
    private JPanel crearPanelJuego() {
        txtJugadores = campo("Numero de jugadores");
        txtRangoEdad = campo("Rango de edad (ej: +10)");
        cbTipoJuego = new JComboBox<>(new String[] { "tablero", "cartas", "dados", "miniaturas" });
        estilCombo(cbTipoJuego);
        JPanel p = panelVertical();
        p.add(txtJugadores);
        p.add(v(8));
        p.add(txtRangoEdad);
        p.add(v(8));
        p.add(cbTipoJuego);
        p.add(v(8));
        return p;
    }

    //Botón subir

    /**
     * Crea la barra inferior con el botón de subida.
     */
    private JPanel crearBotonSubir() {
        JPanel p = new JPanel(new BorderLayout());
        btnSubir = new JButton("Subir Producto");
        btnSubir.setActionCommand(CMD_SUBIR);
        btnSubir.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnSubir.setBackground(COLOR_VERDE);
        btnSubir.setForeground(Color.WHITE);
        btnSubir.setFocusPainted(false);
        btnSubir.setBorderPainted(false);
        btnSubir.setOpaque(true);
        btnSubir.setPreferredSize(new Dimension(0, 46));
        btnSubir.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.add(btnSubir, BorderLayout.CENTER);
        return p;
    }


    /**
     * Crea un campo de texto con el placeholder
     */
    private JTextField campo(String placeholder) {
        JTextField f = new JTextField();
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setText(placeholder);
        f.setForeground(Color.GRAY);
        f.setBorder(BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(6, 8, 6, 8)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setAlignmentX(LEFT_ALIGNMENT);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(placeholder)) {
                    f.setText("");
                    f.setForeground(Color.BLACK);
                }
            }

            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) {
                    f.setText(placeholder);
                    f.setForeground(Color.GRAY);
                }
            }
        });
        return f;
    }

    /**
     * Envuelve un componente en scroll con altura máxima.
     */
    private JScrollPane envolver(JComponent c, int maxH) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(null);
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, maxH));
        sp.setAlignmentX(LEFT_ALIGNMENT);
        return sp;
    }

    /**
     * Crea una etiqueta de sección con estilo consistente.
     */
    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(COLOR_LABEL);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    /**
     * Crea un separador horizontal para el formulario.
     */
    private JSeparator separador() {
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(LEFT_ALIGNMENT);
        return sep;
    }

    /**
     * Aplica estilo visual estándar a un combo.
     */
    private void estilCombo(JComboBox<?> cb) {
        cb.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cb.setAlignmentX(LEFT_ALIGNMENT);
        cb.setBackground(Color.WHITE);
    }

    /**
     * Crea un panel vertical base para agrupar campos.
     */
    private JPanel panelVertical() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(COLOR_CARD);
        p.setAlignmentX(LEFT_ALIGNMENT);
        return p;
    }

    /**
     * Devuelve un espaciador vertical de la altura indicada.
     */
    private Component v(int px) {
        return Box.createVerticalStrut(px);
    }

    /**
     * Devuelve el texto real del campo ignorando el placeholder.
     */
    private String fieldText(JTextField f, String ph) {
        String t = f.getText().trim();
        return t.equals(ph) ? "" : t;
    }

    /**
     * Restaura un campo a su placeholder inicial.
     */
    private void resetField(JTextField f, String ph) {
        f.setText(ph);
        f.setForeground(Color.GRAY);
    }

    /**
     * Registra el controlador de acciones de los componentes principales.
     */
    public void setControlador(ActionListener c) {
        btnSubir.addActionListener(c);
        cbTipo.addActionListener(c);
        // btnSeleccionarFoto/Quitar tienen listener inline (igual que en
        // gestor.PanelNuevoProducto)
        btnBuscarPack.addActionListener(c);
        btnAñadirPack.addActionListener(c);
        btnQuitarPack.addActionListener(c);
    }

    /**
     * Registra un listener para filtrar resultados al escribir en búsqueda pack.
     */
    public void setDocumentListenerBuscador(DocumentListener listener) {
        txtBuscadorPack.getDocument().addDocumentListener(listener);
    }

    /**
     * Muestra el subformulario del tipo de producto indicado.
     */
    public void mostrarCamposTipo(String tipo) {
        cardDinamico.show(panelDinamico, tipo);
    }

    /**
     * Carga categorías en la lista manteniendo selección previa.
     */
    public void cargarCategorias(List<Categoria> categorias) {
        List<String> seleccionadas = listaCategorias.getSelectedValuesList();
        DefaultListModel<String> model = new DefaultListModel<>();
        for (Categoria c : categorias)
            model.addElement(c.getNombre());
        listaCategorias.setModel(model);
        for (int i = 0; i < model.getSize(); i++) {
            if (seleccionadas.contains(model.getElementAt(i)))
                listaCategorias.addSelectionInterval(i, i);
        }
    }

    /**
     * Limpia todo el formulario y restaura valores por defecto.
     */
    public void limpiarFormulario() {
        resetField(txtNombre, "Nombre del producto");
        txtDescripcion.setText("");
        resetField(txtUnidades, "Unidades disponibles");
        resetField(txtPrecio, "Precio");
        resetField(txtPaginas, "Numero de paginas");
        resetField(txtAutor, "Autor");
        resetField(txtEditorial, "Editorial");
        resetField(txtAño, "Año de publicacion");
        resetField(txtMarca, "Marca");
        resetField(txtMaterial, "Material");
        resetField(txtDimensiones, "Dimensiones (ej: 10x5x5 cm)");
        resetField(txtJugadores, "Numero de jugadores");
        resetField(txtRangoEdad, "Rango de edad (ej: +10)");
        rutaFotoSeleccionada = null;
        actualizarVistaFoto();
        listaCategorias.clearSelection();
        cbTipo.setSelectedIndex(0);
        mostrarCamposTipo("Comic");
        chkPack.setSelected(false);
        limpiarConstructorPacks();
    }

    /**
     * Devuelve el texto actual del buscador de packs.
     */
    public String getTextoBuscadorPack() {
        return txtBuscadorPack.getText().trim();
    }

    /**
     * Actualiza el combo de resultados con productos encontrados.
     */
    public void actualizarResultadosBusqueda(List<ProductoTienda> resultados) {
        this.productosResultado = new ArrayList<>(resultados);
        cbResultados.removeAllItems();
        for (ProductoTienda p : resultados)
            cbResultados.addItem(p.getNombre() + " (€" + String.format("%.2f", p.getPrecio()) + ")");
        if (!resultados.isEmpty())
            cbResultados.setSelectedIndex(0);
    }

    /**
     * Carga en resultados la lista inicial de productos.
     */
    public void cargarProductosIniciales(List<ProductoTienda> todos) {
        actualizarResultadosBusqueda(todos);
    }

    /**
     * Devuelve el producto actualmente seleccionado en resultados.
     */
    public ProductoTienda getProductoSeleccionadoResultado() {
        int idx = cbResultados.getSelectedIndex();
        if (idx < 0 || idx >= productosResultado.size())
            return null;
        return productosResultado.get(idx);
    }

    /**
     * Añade un producto a la lista interna del pack y a su vista.
     */
    public void añadirProductoAlPack(ProductoTienda producto) {
        if (producto != null) {
            productosEnPack.add(producto);
            modeloPack.addElement(producto.getNombre() + " (€" + String.format("%.2f", producto.getPrecio()) + ")");
        }
    }

    /**
     * Devuelve el índice seleccionado en la lista de productos del pack.
     */
    public int getSelectedIndexPack() {
        return listaPack.getSelectedIndex();
    }

    /**
     * Elimina del pack el producto ubicado en el índice indicado.
     */
    public void quitarProductoDelPackPorIndice(int idx) {
        if (idx >= 0 && idx < modeloPack.getSize()) {
            productosEnPack.remove(idx);
            modeloPack.remove(idx);
        }
    }

    /**
     * Devuelve una copia de los productos añadidos al pack.
     */
    public List<ProductoTienda> getProductosEnPack() {
        return new ArrayList<>(productosEnPack);
    }

    /**
     * Limpia búsqueda, resultados y selección del constructor de packs.
     */
    public void limpiarConstructorPacks() {
        txtBuscadorPack.setText("");
        cbResultados.removeAllItems();
        modeloPack.clear();
        productosResultado.clear();
        productosEnPack.clear();
        listaPack.clearSelection();
    }

    /**
     * Devuelve el tipo de producto seleccionado en el combo.
     */
    public String getTipoSeleccionado() {
        return (String) cbTipo.getSelectedItem();
    }

    /**
     * Indica si el formulario está en modo pack.
     */
    public boolean esPack() {
        return chkPack.isSelected();
    }

    /**
     * Devuelve las categorías seleccionadas en la lista.
     */
    public List<String> getCategoriasSeleccionadas() {
        return listaCategorias.getSelectedValuesList();
    }

    /**
     * Devuelve la ruta de foto seleccionada o cadena vacía.
     */
    public String getRutaFoto() {
        return rutaFotoSeleccionada != null ? rutaFotoSeleccionada : "";
    }

    /**
     * Devuelve el nombre del producto desde el campo principal.
     */
    public String getNombre() {
        return fieldText(txtNombre, "Nombre del producto");
    }

    /**
     * Devuelve la descripción escrita en el formulario.
     */
    public String getDescripcion() {
        return txtDescripcion.getText().trim();
    }

    /**
     * Devuelve las unidades introducidas por el usuario.
     */
    public String getUnidades() {
        return fieldText(txtUnidades, "Unidades disponibles");
    }

    /**
     * Devuelve el precio introducido por el usuario.
     */
    public String getPrecio() {
        return fieldText(txtPrecio, "Precio");
    }

    /**
     * Devuelve el número de páginas para cómic.
     */
    public String getPaginas() {
        return fieldText(txtPaginas, "Numero de paginas");
    }

    /**
     * Devuelve el autor para cómic.
     */
    public String getAutor() {
        return fieldText(txtAutor, "Autor");
    }

    /**
     * Devuelve la editorial para cómic.
     */
    public String getEditorial() {
        return fieldText(txtEditorial, "Editorial");
    }

    /**
     * Devuelve el año de publicación para cómic.
     */
    public String getAño() {
        return fieldText(txtAño, "Año de publicacion");
    }

    /**
     * Devuelve la marca para figura.
     */
    public String getMarca() {
        return fieldText(txtMarca, "Marca");
    }

    /**
     * Devuelve el material para figura.
     */
    public String getMaterial() {
        return fieldText(txtMaterial, "Material");
    }

    /**
     * Devuelve las dimensiones para figura.
     */
    public String getDimensiones() {
        return fieldText(txtDimensiones, "Dimensiones (ej: 10x5x5 cm)");
    }

    /**
     * Devuelve el número de jugadores para juego de mesa.
     */
    public String getJugadores() {
        return fieldText(txtJugadores, "Numero de jugadores");
    }

    /**
     * Devuelve el rango de edad para juego de mesa.
     */
    public String getRangoEdad() {
        return fieldText(txtRangoEdad, "Rango de edad (ej: +10)");
    }

    /**
     * Devuelve el subtipo de juego seleccionado.
     */
    public String getTipoJuego() {
        return (String) cbTipoJuego.getSelectedItem();
    }
}