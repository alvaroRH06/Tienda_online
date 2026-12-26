package empleado;

import util.FotoUtil;
import catalogos.CatalogoTienda;
import productos.ProductoTienda;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Panel de catálogo para empleados de ventas.
 * Permite buscar, filtrar y actuar sobre productos.
 */
public class PanelCatalogoVentas extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final String CMD_BUSCAR = "CV_BUSCAR";
    public static final String CMD_FILTRAR = "CV_FILTRAR";
    public static final String CMD_VER_DETALLES = "CV_VER_DETALLES_";
    public static final String CMD_ACTUALIZAR = "CV_ACTUALIZAR_";
    public static final String CMD_RETIRAR = "CV_RETIRAR_";

    private static final Color COLOR_FONDO = new Color(0xF4F4F4);
    private static final Color COLOR_CARD = Color.WHITE;
    private static final Color COLOR_BORDE = new Color(0xDDDDDD);
    private static final Color COLOR_OSCURO = new Color(0x2B2B2B);
    private static final Color COLOR_BADGE = new Color(0xEEEEEE);
    private static final Color COLOR_STARS = new Color(0xFFAA00);
    private static final Color COLOR_IMG_BG = new Color(0xDDDDDD);
    private static final Color COLOR_LIGHT = new Color(0xF0F0F0);

    private JTextField txtBusqueda;
    private JButton btnBuscar;
    private JButton btnCategoria;
    private JPanel panelGrid;

    private JPopupMenu popupCategorias;
    private final List<JCheckBoxMenuItem> checksCategorias = new ArrayList<>();
    private ActionListener controlador;

    /**
     * Construye el panel y monta barra de filtros y área de productos.
     */
    public PanelCatalogoVentas() {
        setLayout(new BorderLayout());
        setBackground(COLOR_FONDO);
        add(crearBarraFiltros(), BorderLayout.NORTH);
        add(crearAreaProductos(), BorderLayout.CENTER);
    }

    /**
     * Crea la barra superior con buscador y filtro de categorías.
     */
    private JPanel crearBarraFiltros() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        barra.setBackground(Color.WHITE);
        barra.setBorder(new MatteBorder(0, 0, 1, 0, COLOR_BORDE));

        txtBusqueda = new JTextField(28);
        txtBusqueda.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtBusqueda.setBorder(
                BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(5, 8, 5, 8)));
        txtBusqueda.setActionCommand(CMD_BUSCAR);

        btnBuscar = new JButton("🔍");
        btnBuscar.setActionCommand(CMD_BUSCAR);
        btnBuscar.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btnBuscar.setFocusPainted(false);
        btnBuscar.setContentAreaFilled(false);
        btnBuscar.setBorderPainted(false);
        btnBuscar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btnCategoria = botonFiltro("Categoría ▾");
        popupCategorias = crearPopupCategorias();
        btnCategoria.addActionListener(e -> popupCategorias.show(btnCategoria, 0, btnCategoria.getHeight()));

        barra.add(txtBusqueda);
        barra.add(btnBuscar);
        barra.add(Box.createHorizontalStrut(6));
        barra.add(btnCategoria);
        return barra;
    }

    /**
     * Crea el menú emergente de categorías inicialmente vacío.
     */
    private JPopupMenu crearPopupCategorias() {
        // Se crea vacío; el controlador lo popula llamando a recargarCategorias()
        return new JPopupMenu();
    }

    /**
     * Recarga las categorías disponibles en el filtro del panel.
     */
    public void recargarCategorias(List<productos.Categoria> categorias) {
        checksCategorias.clear();
        popupCategorias.removeAll();
        for (productos.Categoria cat : categorias) {
            JCheckBoxMenuItem item = new JCheckBoxMenuItem(cat.getNombre());
            item.addActionListener(e -> disparar(CMD_FILTRAR));
            checksCategorias.add(item);
            popupCategorias.add(item);
        }
    }

    /**
     * Crea el área con scroll donde se pintan las tarjetas de producto.
     */
    private JScrollPane crearAreaProductos() {
        panelGrid = new JPanel(new GridLayout(0, 5, 12, 12));
        panelGrid.setBackground(COLOR_FONDO);
        panelGrid.setBorder(new EmptyBorder(14, 16, 14, 16));
        JScrollPane scroll = new JScrollPane(panelGrid);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    /**
     * Sustituye la cuadrícula por las tarjetas de la lista recibida.
     */
    public void actualizarProductos(List<ProductoTienda> productos) {
        panelGrid.removeAll();
        for (ProductoTienda p : productos)
            panelGrid.add(crearTarjeta(p));
        panelGrid.revalidate();
        panelGrid.repaint();
    }

    /**
     * Crea la tarjeta visual de un producto con sus acciones.
     */
    private JPanel crearTarjeta(ProductoTienda p) {
        JPanel card = new JPanel(new BorderLayout(0, 0));
        card.setBackground(COLOR_CARD);
        card.setBorder(new LineBorder(COLOR_BORDE, 1));

        JPanel img = new JPanel(new BorderLayout());
        img.setBackground(COLOR_IMG_BG);
        img.setPreferredSize(new Dimension(0, 95));
        ImageIcon iconProd = FotoUtil.cargar(p.getFoto(), 200, 95);
        JLabel cross = iconProd != null ? new JLabel(iconProd, SwingConstants.CENTER)
                : new JLabel("x", SwingConstants.CENTER);
        if (iconProd == null) {
            cross.setFont(new Font("SansSerif", Font.BOLD, 24));
            cross.setForeground(new Color(0xAAAAAA));
        }
        img.add(cross, BorderLayout.CENTER);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(COLOR_CARD);
        info.setBorder(new EmptyBorder(8, 8, 4, 8));

        JLabel nombre = new JLabel("<html><b>" + trunc(p.getNombre(), 22) + "</b></html>");
        nombre.setFont(new Font("SansSerif", Font.BOLD, 12));
        nombre.setAlignmentX(LEFT_ALIGNMENT);

        JLabel desc = new JLabel(
                "<html><span style='color:#6C6C6C'>" + trunc(p.getDescripcion(), 55) + "</span></html>");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 11));
        desc.setAlignmentX(LEFT_ALIGNMENT);

        JLabel badge = new JLabel(primeraCat(p));
        badge.setFont(new Font("SansSerif", Font.PLAIN, 10));
        badge.setBackground(COLOR_BADGE);
        badge.setOpaque(true);
        badge.setBorder(new EmptyBorder(2, 6, 2, 6));
        badge.setAlignmentX(LEFT_ALIGNMENT);

        JLabel precio = new JLabel(String.format("$%.2f", p.getPrecio()));
        precio.setFont(new Font("SansSerif", Font.BOLD, 14));
        precio.setForeground(COLOR_OSCURO);
        precio.setAlignmentX(LEFT_ALIGNMENT);

        JLabel stars = new JLabel(estrellas(p.getValoracionMedia()));
        stars.setFont(new Font("SansSerif", Font.PLAIN, 13));
        stars.setForeground(COLOR_STARS);
        stars.setAlignmentX(LEFT_ALIGNMENT);

        JLabel stock = new JLabel("Stock: " + p.getStock());
        stock.setFont(new Font("SansSerif", Font.PLAIN, 10));
        stock.setForeground(new Color(0x888888));
        stock.setAlignmentX(LEFT_ALIGNMENT);

        info.add(nombre);
        info.add(Box.createVerticalStrut(3));
        info.add(desc);
        info.add(Box.createVerticalStrut(5));
        info.add(badge);
        info.add(Box.createVerticalStrut(5));
        info.add(precio);
        info.add(Box.createVerticalStrut(3));
        info.add(stars);
        info.add(Box.createVerticalStrut(2));
        info.add(stock);

        String uid = p.getID().toString();

        JButton btnVer = new JButton("Ver Detalles");
        btnVer.setActionCommand(CMD_VER_DETALLES + uid);
        estilBtnLight(btnVer);
        if (controlador != null)
            btnVer.addActionListener(controlador);

        JButton btnAct = new JButton("Actualizar");
        btnAct.setActionCommand(CMD_ACTUALIZAR + uid);
        estilBtnDark(btnAct);
        if (controlador != null)
            btnAct.addActionListener(controlador);

        JButton btnRet = new JButton("Retirar de la Tienda");
        btnRet.setActionCommand(CMD_RETIRAR + uid);
        btnRet.setFont(new Font("SansSerif", Font.BOLD, 10));
        btnRet.setBackground(new Color(0xC0392B));
        btnRet.setForeground(Color.WHITE);
        btnRet.setOpaque(true);
        btnRet.setBorderPainted(false);
        btnRet.setFocusPainted(false);
        btnRet.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (controlador != null)
            btnRet.addActionListener(controlador);

        JPanel filaAriba = new JPanel(new GridLayout(1, 2, 4, 0));
        filaAriba.setOpaque(false);
        filaAriba.add(btnVer);
        filaAriba.add(btnAct);

        JPanel bots = new JPanel();
        bots.setLayout(new BoxLayout(bots, BoxLayout.Y_AXIS));
        bots.setBackground(COLOR_CARD);
        bots.setBorder(new EmptyBorder(4, 8, 8, 8));
        bots.add(filaAriba);
        bots.add(Box.createVerticalStrut(3));
        bots.add(btnRet);

        card.add(img, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        card.add(bots, BorderLayout.SOUTH);
        return card;
    }

    /**
     * Crea un botón de filtro con el estilo del panel.
     */
    private JButton botonFiltro(String t) {
        JButton b = new JButton(t);
        b.setFont(new Font("SansSerif", Font.PLAIN, 12));
        b.setFocusPainted(false);
        b.setBackground(Color.WHITE);
        b.setForeground(COLOR_OSCURO);
        b.setBorder(new LineBorder(COLOR_BORDE, 1));
        b.setOpaque(true);
        b.setPreferredSize(new Dimension(120, 30));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /**
     * Aplica estilo claro a botones secundarios.
     */
    private void estilBtnLight(JButton b) {
        b.setFont(new Font("SansSerif", Font.PLAIN, 10));
        b.setFocusPainted(false);
        b.setBackground(COLOR_LIGHT);
        b.setForeground(COLOR_OSCURO);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(5, 4, 5, 4));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * Aplica estilo oscuro a botones de acción principal.
     */
    private void estilBtnDark(JButton b) {
        b.setFont(new Font("SansSerif", Font.BOLD, 10));
        b.setFocusPainted(false);
        b.setBackground(COLOR_OSCURO);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(5, 4, 5, 4));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * Recorta texto a una longitud máxima añadiendo puntos suspensivos.
     */
    private String trunc(String s, int max) {
        return s != null && s.length() > max ? s.substring(0, max) + "…" : s;
    }

    /**
     * Devuelve la primera categoría del producto o un texto por defecto.
     */
    private String primeraCat(ProductoTienda p) {
        return p.getCategorias().isEmpty() ? "Categoría" : p.getCategorias().get(0).getNombre();
    }

    /**
     * Genera una cadena de estrellas según la valoración.
     */
    private String estrellas(float v) {
        int n = Math.round(v);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++)
            sb.append(i < n ? "★" : "☆");
        return sb.toString();
    }

    /**
     * Lanza un evento de acción al controlador.
     */
    private void disparar(String cmd) {
        if (controlador != null)
            controlador.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, cmd));
    }

    /**
     * Devuelve el texto actual del campo de búsqueda.
     */
    public String getTextoBusqueda() {
        return txtBusqueda.getText().trim();
    }

    /**
     * Devuelve los nombres de categorías marcadas en el filtro.
     */
    public List<String> getCategoriasSeleccionadas() {
        List<String> s = new ArrayList<>();
        for (JCheckBoxMenuItem c : checksCategorias)
            if (c.isSelected())
                s.add(c.getText());
        return s;
    }

    /**
     * Registra el controlador de eventos del panel.
     */
    public void setControlador(ActionListener c) {
        this.controlador = c;
        txtBusqueda.addActionListener(c);
        btnBuscar.addActionListener(c);
    }
}