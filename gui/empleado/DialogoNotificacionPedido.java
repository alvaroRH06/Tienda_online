package empleado;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

import pedidos.Pedido;
import pedidos.ProductoCarrito;

/**
 * Diálogo de notificación para mostrar un pedido nuevo pagado.
 * Presenta los datos del pedido en formato visual de ticket.
 */
public class DialogoNotificacionPedido extends JDialog {

    private static final long serialVersionUID = 1L;

    private static final Color C_HEADER = new Color(0x1A3A5C);
    private static final Color C_ACCENT = new Color(0x27AE60);
    private static final Color C_BG = new Color(0xF8F9FA);
    private static final Color C_CARD = Color.WHITE;
    private static final Color C_BORDE = new Color(0xDEE2E6);
    private static final Color C_MUTED = new Color(0x6C757D);

    /**
     * Construye el diálogo y monta cabecera, cuerpo y pie.
     */
    public DialogoNotificacionPedido(Window owner, Pedido pedido) {
        super(owner, "Nuevo pedido recibido", ModalityType.APPLICATION_MODAL);
        setLayout(new BorderLayout());
        setBackground(C_BG);

        add(crearCabecera(), BorderLayout.NORTH);
        add(crearCuerpo(pedido), BorderLayout.CENTER);
        add(crearPie(), BorderLayout.SOUTH);

        pack();
        setMinimumSize(new Dimension(540, 520));
        setLocationRelativeTo(owner);
        setResizable(true);
    }

    //Cabecera

    /**
     * Crea la cabecera visual del diálogo de notificación.
     */
    private JPanel crearCabecera() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(C_HEADER);
        p.setBorder(new EmptyBorder(22, 28, 22, 28));

        JLabel ico = new JLabel("🛎");
        ico.setFont(new Font("SansSerif", Font.PLAIN, 28));

        JLabel titulo = new JLabel("¡NUEVO PEDIDO RECIBIDO!");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Hay un cliente esperando su pedido");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(0xAABBCC));

        JPanel texto = new JPanel();
        texto.setOpaque(false);
        texto.setLayout(new BoxLayout(texto, BoxLayout.Y_AXIS));
        texto.setBorder(new EmptyBorder(0, 12, 0, 0));
        texto.add(titulo);
        texto.add(Box.createVerticalStrut(3));
        texto.add(sub);

        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.WEST;
        p.add(ico, gc);
        gc.gridx = 1;
        p.add(texto, gc);
        return p;
    }


    /**
     * Crea el contenido central con datos y artículos del pedido.
     */
    private JPanel crearCuerpo(Pedido pedido) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(18, 24, 14, 24));

        //Fila: DNI + código de recogid 
        JPanel filaDatos = new JPanel(new GridLayout(1, 2, 14, 0));
        filaDatos.setOpaque(false);
        filaDatos.setAlignmentX(LEFT_ALIGNMENT);
        filaDatos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        filaDatos.add(tarjetaDato("CLIENTE (DNI)", pedido.getComprador().getDNI(), C_HEADER));
        filaDatos.add(tarjetaDato("CÓDIGO DE RECOGIDA", pedido.getCodigoRecogida(), C_ACCENT));

        p.add(filaDatos);
        p.add(Box.createVerticalStrut(6));

        //Nombre de usuario
        JLabel lblUsuario = new JLabel("Usuario: " + pedido.getComprador().getUsuario());
        lblUsuario.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblUsuario.setForeground(C_MUTED);
        lblUsuario.setAlignmentX(LEFT_ALIGNMENT);
        p.add(lblUsuario);
        p.add(Box.createVerticalStrut(16));

        //Tabla de artículos
        JLabel lblTabTitulo = new JLabel("ARTÍCULOS DEL PEDIDO");
        lblTabTitulo.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblTabTitulo.setForeground(C_MUTED);
        lblTabTitulo.setAlignmentX(LEFT_ALIGNMENT);
        p.add(lblTabTitulo);
        p.add(Box.createVerticalStrut(6));

        String[] cols = { "Artículo", "Cant.", "Precio unit." };
        DefaultTableModel modelo = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (ProductoCarrito pc : pedido.getProductosComprados()) {
            modelo.addRow(new Object[] { pc.getProducto().getNombre(), pc.getCantidad(),
                    String.format("%.2f €", pc.getProducto().getPrecio()) });
        }

        JTable tabla = new JTable(modelo);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabla.setRowHeight(26);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(C_BORDE);
        tabla.setBackground(C_CARD);
        tabla.setSelectionBackground(new Color(0xDEEAF7));
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        tabla.getTableHeader().setBackground(new Color(0xECF0F1));
        tabla.getTableHeader().setReorderingAllowed(false);

        // Columna de cantidad 
        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        tabla.getColumnModel().getColumn(1).setCellRenderer(centrado);
        tabla.getColumnModel().getColumn(1).setMaxWidth(55);
        tabla.getColumnModel().getColumn(2).setMaxWidth(100);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(new LineBorder(C_BORDE, 1));
        scroll.setAlignmentX(LEFT_ALIGNMENT);
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        scroll.setPreferredSize(new Dimension(460, 130));
        p.add(scroll);
        p.add(Box.createVerticalStrut(14));

        //Totales
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(LEFT_ALIGNMENT);
        p.add(sep);
        p.add(Box.createVerticalStrut(8));

        JPanel filaTotales = new JPanel(new BorderLayout());
        filaTotales.setOpaque(false);
        filaTotales.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblFecha = new JLabel("Fecha: " + pedido.getFechaPedido().toLocalDate());
        lblFecha.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblFecha.setForeground(C_MUTED);
        JLabel lblTotal = new JLabel(String.format("Total:  %.2f €", pedido.getPrecioPagado()));
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTotal.setForeground(C_HEADER);
        filaTotales.add(lblFecha, BorderLayout.WEST);
        filaTotales.add(lblTotal, BorderLayout.EAST);
        p.add(filaTotales);

        return p;
    }

    /**
     * Crea el pie con el botón para cerrar la notificación.
     */
    private JPanel crearPie() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(1, 0, 0, 0, C_BORDE),
                new EmptyBorder(12, 24, 12, 24)));

        JButton btn = new JButton("Aceptar / Entendido");
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBackground(C_ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(ev -> dispose());
        p.add(btn, BorderLayout.CENTER);
        return p;
    }

    /**
     * Crea una tarjeta visual para mostrar un dato destacado del pedido.
     */
    private JPanel tarjetaDato(String etiqueta, String valor, Color colorValor) {
        JPanel t = new JPanel();
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.setBackground(C_CARD);
        t.setBorder(BorderFactory.createCompoundBorder(new LineBorder(C_BORDE, 1), new EmptyBorder(10, 14, 10, 14)));

        JLabel lEt = new JLabel(etiqueta);
        lEt.setFont(new Font("SansSerif", Font.BOLD, 10));
        lEt.setForeground(C_MUTED);
        lEt.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lVal = new JLabel(valor);
        lVal.setFont(new Font("Monospaced", Font.BOLD, 16));
        lVal.setForeground(colorValor);
        lVal.setAlignmentX(LEFT_ALIGNMENT);

        t.add(lEt);
        t.add(Box.createVerticalStrut(4));
        t.add(lVal);
        return t;
    }
}