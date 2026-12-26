package notificaciones;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.List;
import usuarios.Usuario;

/**
 * Este panel enseña las notificaciones del usuario en tres columnas.
 * Desde aquí se pueden leer, marcar, borrar y abrir detalles.
 */
public class NotificacionesPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // ── Paleta ────────────────────────────────────────────────────────────────
    private static final Color BG = new Color(0xF5F5F5);
    private static final Color COL_BG = Color.WHITE;
    private static final Color BORDE = new Color(0xDDDDDD);
    private static final Color C_OFERTA = new Color(0xE65100); // naranja
    private static final Color C_INTERC = new Color(0x1565C0); // azul
    private static final Color C_PEDIDO = new Color(0x2E7D32); // verde
    private static final Color LEIDA_FG = new Color(0x999999);
    private static final Color ACTIVA_FG = new Color(0x1A1A1A);
    private static final Color LEIDA_BG = new Color(0xF8F8F8);
    private static final Color C_BORRAR = new Color(0xC62828);

    private static final SimpleDateFormat FMT = new SimpleDateFormat("dd/MM/yyyy");

    /**
     * Este callback se usa para saltar a otras pantallas desde una notificación.
     */
    public interface NavCallback {
        /**
         * Abre la vista de intercambios cuando toca ir ahi.
         */
        void irAIntercambios();

        /**
         * Abre la vista de pedidos cuando toca ir ahi.
         */
        void irAPedidos();
    }

    //Estado
    private final Usuario usuario;
    private final NavCallback nav;

    private JPanel cuerpoOfertas;
    private JPanel cuerpoInterc;
    private JPanel cuerpoPedidos;

    //Constructor
    /**
     * Monta el panel completo y carga las notificaciones del usuario.
     */
    public NotificacionesPanel(Usuario usuario, NavCallback nav) {
        this.usuario = usuario;
        this.nav = nav;
        setLayout(new BorderLayout());
        setBackground(BG);
        add(crearCabecera(), BorderLayout.NORTH);
        add(crearColumnas(), BorderLayout.CENTER);
        poblar();
    }

    /**
     * Crea la cabecera con el título y el contador de no leídas.
     */
    private JPanel crearCabecera() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        p.setBackground(Color.WHITE);
        p.setBorder(new MatteBorder(0, 0, 1, 0, BORDE));

        JLabel titulo = new JLabel("Notificaciones");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setForeground(new Color(0x2B2B2B));
        p.add(titulo);

        long sinLeer = usuario.getNotificaciones().stream().filter(n -> !n.getLectura()).count();
        if (sinLeer > 0) {
            JLabel badge = new JLabel("  " + sinLeer + " sin leer  ");
            badge.setFont(new Font("SansSerif", Font.BOLD, 11));
            badge.setForeground(Color.WHITE);
            badge.setBackground(C_BORRAR);
            badge.setOpaque(true);
            badge.setBorder(new EmptyBorder(2, 4, 2, 4));
            p.add(badge);
        }
        return p;
    }

    /**
     * Construye las tres columnas principales del panel.
     */
    private JPanel crearColumnas() {
        JPanel grid = new JPanel(new GridLayout(1, 3, 12, 0));
        grid.setBackground(BG);
        grid.setBorder(new EmptyBorder(16, 16, 16, 16));

        cuerpoOfertas = nuevoCuerpo();
        cuerpoInterc = nuevoCuerpo();
        cuerpoPedidos = nuevoCuerpo();

        grid.add(envolverColumna(cuerpoOfertas, "Ofertas", C_OFERTA));
        grid.add(envolverColumna(cuerpoInterc, "Intercambios", C_INTERC));
        grid.add(envolverColumna(cuerpoPedidos, "Pedidos y Avisos", C_PEDIDO));
        return grid;
    }

    /**
     * Crea el panel base donde luego se van metiendo las tarjetas.
     */
    private JPanel nuevoCuerpo() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(COL_BG);
        return p;
    }

    /**
     * Envuelve una columna en scroll y le añade su cabecera visual.
     */
    private JScrollPane envolverColumna(JPanel cuerpo, String titulo, Color color) {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        header.setBackground(COL_BG);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lbl.setForeground(new Color(0x333333));
        lbl.setBorder(new CompoundBorder(new LineBorder(color, 1), new EmptyBorder(5, 20, 5, 20)));
        header.add(lbl);
        cuerpo.add(header);
        cuerpo.add(Box.createVerticalStrut(8));

        JScrollPane scroll = new JScrollPane(cuerpo, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(new LineBorder(BORDE, 1));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    //Relleno de columnas con las notificaciones del usuario
    /**
     * Recorre las notificaciones y las reparte en su columna.
     */
    private void poblar() {
        List<Notificacion> todas = usuario.getNotificaciones();
        int[] cntO = { 0 }, cntI = { 0 }, cntP = { 0 };

        // Orden inverso: la más reciente arriba
        for (int i = todas.size() - 1; i >= 0; i--) {
            Notificacion n = todas.get(i);
            if (n instanceof NotificacionDescuento) {
                agregarTarjeta(cuerpoOfertas, n, null, cntO);
            } else if (n instanceof NotificacionIntercambio || n instanceof NotificacionNuevoIntercambio
                    || n instanceof NotificacionAvisoFinIntercambio) {
                agregarTarjeta(cuerpoInterc, n, nav != null ? nav::irAIntercambios : null, cntI);
            } else {
                // NotificacionPedido, NotificacionCancelacionCarrito
                agregarTarjeta(cuerpoPedidos, n, nav != null ? nav::irAPedidos : null, cntP);
            }
        }

        if (cntO[0] == 0)
            mostrarVacio(cuerpoOfertas);
        if (cntI[0] == 0)
            mostrarVacio(cuerpoInterc);
        if (cntP[0] == 0)
            mostrarVacio(cuerpoPedidos);
    }

    /**
     * Muestra el texto de columna vacía cuando no hay nada.
     */
    private void mostrarVacio(JPanel columna) {
        JLabel lbl = new JLabel("<html><center>Estás al día,<br>no hay avisos nuevos.</center></html>");
        lbl.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lbl.setForeground(new Color(0xBBBBBB));
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        lbl.setBorder(new EmptyBorder(32, 8, 8, 8));
        columna.add(lbl);
    }

    /**
     * Crea una tarjeta de notificación con acciones y la mete en su columna.
     */
    private void agregarTarjeta(JPanel columna, Notificacion notif, Runnable onDetalle, int[] cnt) {
        cnt[0]++;

        // Componentes cuya apariencia varía con el estado de la lectura
        JLabel lblTitulo = new JLabel(notif.getTitulo());
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 12));

        String desc = notif.getMensaje() != null ? notif.getMensaje() : "";
        JLabel lblDesc = new JLabel("<html><body style='width:150px'>" + esc(desc) + "</body></html>");
        lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblDesc.setForeground(new Color(0x555555));

        JPanel card = new JPanel(new BorderLayout(0, 5));

        Runnable aplicarEstilo = () -> {
            boolean leida = notif.getLectura();
            card.setBackground(leida ? LEIDA_BG : COL_BG);
            lblTitulo.setForeground(leida ? LEIDA_FG : ACTIVA_FG);
            card.setBorder(new CompoundBorder(new MatteBorder(0, leida ? 0 : 3, 0, 0, colorTipo(notif)),
                    new EmptyBorder(8, 10, 8, 8)));
            card.revalidate();
            card.repaint();
        };
        aplicarEstilo.run();

        // Botón leída o no
        JButton btnToggle = iconBtn("✔", new Color(0x555555)); // ✔
        btnToggle.setToolTipText("Marcar como leída / no leída");
        btnToggle.addActionListener(e -> {
            if (notif.getLectura())
                notif.marcarComoNoLeida();
            else
                notif.marcarComoLeida();
            aplicarEstilo.run();
        });

        // Botón eliminar
        JButton btnBorrar = iconBtn("✕", C_BORRAR); // ✕
        btnBorrar.setToolTipText("Eliminar notificación");
        btnBorrar.addActionListener(e -> {
            usuario.borrarNotificacion(notif);
            Component wrapper = card.getParent();
            if (wrapper != null) {
                columna.remove(wrapper);
                cnt[0]--;
                if (cnt[0] == 0)
                    mostrarVacio(columna);
                columna.revalidate();
                columna.repaint();
            }
        });

        JPanel iconos = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        iconos.setOpaque(false);
        iconos.add(btnToggle);
        iconos.add(btnBorrar);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(lblTitulo, BorderLayout.CENTER);
        topRow.add(iconos, BorderLayout.EAST);
        card.add(topRow, BorderLayout.NORTH);

        card.add(lblDesc, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        if (notif.getFecha() != null) {
            JLabel fecha = new JLabel(FMT.format(notif.getFecha()));
            fecha.setFont(new Font("SansSerif", Font.PLAIN, 10));
            fecha.setForeground(new Color(0xBBBBBB));
            bottom.add(fecha, BorderLayout.WEST);
        }

        if (onDetalle != null) {
            JButton btnIr = new JButton("Ir al detalle ›"); // ›
            btnIr.setFont(new Font("SansSerif", Font.PLAIN, 10));
            btnIr.setForeground(C_INTERC);
            btnIr.setContentAreaFilled(false);
            btnIr.setBorderPainted(false);
            btnIr.setFocusPainted(false);
            btnIr.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btnIr.addActionListener(e -> onDetalle.run());
            bottom.add(btnIr, BorderLayout.EAST);
        }
        card.add(bottom, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(COL_BG);
        wrapper.setBorder(new EmptyBorder(0, 6, 6, 6));
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 999));
        wrapper.add(card);
        columna.add(wrapper);
    }

    //Utilidades
    /**
     * Crea un botón pequeño de icono para las acciones de la tarjeta.
     */
    private JButton iconBtn(String text, Color fg) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.PLAIN, 12));
        b.setForeground(fg);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setMargin(new Insets(0, 3, 0, 3));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /**
     * Devuelve el color según el tipo de notificación.
     */
    private Color colorTipo(Notificacion n) {
        if (n instanceof NotificacionDescuento)
            return C_OFERTA;
        if (n instanceof NotificacionIntercambio || n instanceof NotificacionNuevoIntercambio
                || n instanceof NotificacionAvisoFinIntercambio)
            return C_INTERC;
        return C_PEDIDO;
    }

    /**
     * saca el texto para que no rompa el HTML del JLabel, sino no va
     */
    private String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}