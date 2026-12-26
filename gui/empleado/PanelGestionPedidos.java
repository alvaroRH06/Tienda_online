package empleado;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

import enums.EstadoPedido;
import pedidos.Pedido;
import pedidos.ProductoCarrito;

/**
 * Panel para listar y gestionar pedidos activos del empleado.
 */
public class PanelGestionPedidos extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final String CMD_EN_PREPARACION = "GP_PREP_";
    public static final String CMD_LISTO = "GP_LISTO_";
    public static final String CMD_RECOGIDO = "GP_RECOG_";

    private static final Color COLOR_FONDO = new Color(0xF4F4F4);
    private static final Color COLOR_CARD = Color.WHITE;
    private static final Color COLOR_BORDE = new Color(0xDDDDDD);
    private static final Color COLOR_NARANJA = new Color(0xFF9500);
    private static final Color COLOR_VERDE = new Color(0x27AE60);
    private static final Color COLOR_ROJO = new Color(0xE74C3C);
    private static final Color COLOR_AZUL = new Color(0x2980B9);

    private JPanel panelLista;
    private ActionListener controlador;
    private List<Pedido> pedidos = new ArrayList<>();
    private Runnable onRecargar;

    /**
     * Construye el panel y crea cabecera y lista con scroll.
     */
    public PanelGestionPedidos() {
        setLayout(new BorderLayout());
        setBackground(COLOR_FONDO);

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        header.setBackground(COLOR_CARD);
        header.setBorder(new MatteBorder(0, 0, 1, 0, COLOR_BORDE));
        JLabel lbl = new JLabel("Gestión de Pedidos");
        lbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.add(lbl);

        panelLista = new JPanel();
        panelLista.setLayout(new BoxLayout(panelLista, BoxLayout.Y_AXIS));
        panelLista.setBackground(COLOR_FONDO);
        panelLista.setBorder(new EmptyBorder(12, 16, 12, 16));

        JScrollPane scroll = new JScrollPane(panelLista);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    /**
     * Asigna el controlador de eventos del panel.
     */
    public void setControlador(ActionListener c) {
        this.controlador = c;
    }

    /**
     * Define la acción personalizada de recarga.
     */
    public void setOnRecargar(Runnable r) {
        this.onRecargar = r;
    }

    /**
     * Hace la recarga.
     */
    public void recargar() {
        if (onRecargar != null)
            onRecargar.run();
        else
            refrescar();
    }

    /**
     * Actualiza la lista de pedidos y recolorea el contenido.
     */
    public void setPedidos(List<Pedido> lista) {
        this.pedidos = new ArrayList<>(lista);
        refrescar();
    }

    /**
     * Devuelve la lista actual de pedidos mostrados.
     */
    public List<Pedido> getPedidos() {
        return pedidos;
    }

    /**
     * Redibuja la lista de tarjetas o el mensaje de vacío.
     */
    private void refrescar() {
        panelLista.removeAll();
        if (pedidos.isEmpty()) {
            JLabel vacio = new JLabel("No hay pedidos activos.", SwingConstants.CENTER);
            vacio.setFont(new Font("SansSerif", Font.ITALIC, 14));
            vacio.setForeground(new Color(0x888888));
            vacio.setAlignmentX(CENTER_ALIGNMENT);
            panelLista.add(Box.createVerticalStrut(50));
            panelLista.add(vacio);
        } else {
            for (Pedido p : pedidos) {
                panelLista.add(crearTarjeta(p));
                panelLista.add(Box.createVerticalStrut(12));
            }
        }
        panelLista.revalidate();
        panelLista.repaint();
    }

    /**
     * Crea la tarjeta visual de un pedido con su estado y botones.
     */
    private JPanel crearTarjeta(Pedido p) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(COLOR_CARD);
        card.setBorder(
                BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(14, 16, 14, 16)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));

        //Fila superior: ID y fecha
        JPanel fTop = new JPanel(new BorderLayout());
        fTop.setOpaque(false);
        String shortId = p.getId().toString().substring(0, 8).toUpperCase();
        JLabel lblId = new JLabel("Pedido #" + shortId);
        lblId.setFont(new Font("SansSerif", Font.BOLD, 14));
        JLabel lblFecha = new JLabel("Fecha: " + p.getFechaPedido().toLocalDate());
        lblFecha.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblFecha.setForeground(new Color(0x666666));
        fTop.add(lblId, BorderLayout.WEST);
        fTop.add(lblFecha, BorderLayout.EAST);

        //Información central 
        JPanel fInfo = new JPanel();
        fInfo.setLayout(new BoxLayout(fInfo, BoxLayout.Y_AXIS));
        fInfo.setOpaque(false);

        JLabel lblCliente = new JLabel(
                "Cliente: " + p.getComprador().getUsuario() + "   DNI: " + p.getComprador().getDNI());
        lblCliente.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JLabel lblEstado = new JLabel("Estado: " + estadoTexto(p.getEstado()));
        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblEstado.setForeground(estadoColor(p.getEstado()));

        StringBuilder sbArt = new StringBuilder("<html><b>Artículos:</b><br>");
        for (ProductoCarrito pc : p.getProductosComprados()) {
            sbArt.append("&nbsp;&nbsp;• ").append(pc.getCantidad()).append("x ").append(pc.getProducto().getNombre())
                    .append("<br>");
        }
        sbArt.append("</html>");
        JLabel lblArts = new JLabel(sbArt.toString());
        lblArts.setFont(new Font("SansSerif", Font.PLAIN, 11));

        fInfo.add(lblCliente);
        fInfo.add(Box.createVerticalStrut(4));
        fInfo.add(lblEstado);
        fInfo.add(Box.createVerticalStrut(6));
        fInfo.add(lblArts);

        if (p.getEstado() == EstadoPedido.listo) {
            JLabel lblCod = new JLabel("Código de recogida: " + p.getCodigoRecogida());
            lblCod.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblCod.setForeground(COLOR_VERDE);
            fInfo.add(Box.createVerticalStrut(4));
            fInfo.add(lblCod);
        }

        //Botones
        JPanel fBots = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        fBots.setOpaque(false);
        String uid = p.getId().toString();

        JButton btnPrep = boton("En preparación", CMD_EN_PREPARACION + uid, COLOR_NARANJA);
        JButton btnListo = boton("Listo", CMD_LISTO + uid, COLOR_VERDE);
        JButton btnRecogido = boton("Entregar al cliente", CMD_RECOGIDO + uid, COLOR_AZUL);

        btnPrep.setEnabled(p.getEstado() == EstadoPedido.pagado);
        btnListo.setEnabled(p.getEstado() == EstadoPedido.enPreparacion);
        btnRecogido.setEnabled(p.getEstado() == EstadoPedido.listo);

        // El controlador se asigna ANTES de llamar a setPedidos(), así que
        // aquí supongo yo que nunca es null cuando se crean tarjetas desde cargarPedidos().
        btnPrep.addActionListener(controlador);
        btnListo.addActionListener(controlador);
        btnRecogido.addActionListener(controlador);

        fBots.add(btnPrep);
        fBots.add(btnListo);
        fBots.add(btnRecogido);

        card.add(fTop, BorderLayout.NORTH);
        card.add(fInfo, BorderLayout.CENTER);
        card.add(fBots, BorderLayout.SOUTH);
        return card;
    }

    /**
     * Crea un botón de acción con estilo y comando.
     */
    private JButton boton(String texto, String cmd, Color bg) {
        JButton b = new JButton(texto);
        b.setActionCommand(cmd);
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setBackground(bg);
        b.setForeground(Color.BLACK);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setPreferredSize(new Dimension(145, 32));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /**
     * Devuelve el color asociado al estado del pedido.
     */
    private Color estadoColor(EstadoPedido e) {
        switch (e) {
        case pagado:
            return COLOR_ROJO;
        case enPreparacion:
            return COLOR_NARANJA;
        case listo:
            return COLOR_VERDE;
        default:
            return new Color(0x888888);
        }
    }

    /**
     * Convierte el estado del pedido a texto mostrado en la vista.
     */
    private String estadoTexto(EstadoPedido e) {
        switch (e) {
        case pagado:
            return "Pendiente";
        case enPreparacion:
            return "En preparación";
        case listo:
            return "Listo para recoger";
        case recogido:
            return "Recogido";
        default:
            return e.name();
        }
    }
}