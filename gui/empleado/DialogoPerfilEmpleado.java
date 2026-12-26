package empleado;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

import enums.TipoEmpleado;
import usuarios.Empleado;

/**
 * Diálogo de solo lectura para ver el perfil del empleado.
 * Muestra datos básicos y roles asignados.
 */
public class DialogoPerfilEmpleado extends JDialog {

    private static final long serialVersionUID = 1L;

    private static final Color COLOR_HEADER = new Color(0x1E3A5F);
    private static final Color COLOR_BG = Color.WHITE;
    private static final Color COLOR_BORDE = new Color(0xDDDDDD);
    private static final Color COLOR_LABEL = new Color(0x555555);
    private static final Color COLOR_VALOR = new Color(0x1A1A1A);

    /**
     * Construye el diálogo y monta encabezado, cuerpo y pie.
     */
    public DialogoPerfilEmpleado(Window owner, Empleado empleado) {
        super(owner, "Perfil de empleado", ModalityType.APPLICATION_MODAL);
        setLayout(new BorderLayout());
        setBackground(COLOR_BG);

        add(crearEncabezado(empleado), BorderLayout.NORTH);
        add(crearCuerpo(empleado), BorderLayout.CENTER);
        add(crearPie(), BorderLayout.SOUTH);

        pack();
        setMinimumSize(new Dimension(420, 380));
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    //Encabezado

    /**
     * Crea el encabezado con avatar, usuario y rol.
     */
    private JPanel crearEncabezado(Empleado empleado) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(COLOR_HEADER);
        p.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel avatar = new JLabel("👤", SwingConstants.CENTER);
        avatar.setFont(new Font("SansSerif", Font.PLAIN, 32));
        avatar.setPreferredSize(new Dimension(52, 52));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(new EmptyBorder(0, 12, 0, 0));

        JLabel lblNombre = new JLabel(empleado.getUsuario());
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblNombre.setForeground(Color.WHITE);

        JLabel lblRol = new JLabel(rolesTexto(empleado));
        lblRol.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblRol.setForeground(new Color(0xAACCFF));

        info.add(lblNombre);
        info.add(Box.createVerticalStrut(4));
        info.add(lblRol);

        p.add(avatar, BorderLayout.WEST);
        p.add(info, BorderLayout.CENTER);
        return p;
    }

    /**
     * Crea el cuerpo del diálogo con los datos del empleado.
     */
    private JPanel crearCuerpo(Empleado empleado) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(COLOR_BG);
        p.setBorder(new EmptyBorder(20, 24, 16, 24));

        p.add(campo("ID de empleado", String.valueOf(empleado.getID())));
        p.add(Box.createVerticalStrut(10));
        p.add(campo("Nombre de usuario", empleado.getUsuario()));
        p.add(Box.createVerticalStrut(10));
        p.add(campo("DNI", empleado.getDNI()));
        p.add(Box.createVerticalStrut(10));
        p.add(campo("Fecha de alta", empleado.getFechaCreacion().toString()));
        p.add(Box.createVerticalStrut(10));
        p.add(campoRoles(empleado));
        p.add(Box.createVerticalStrut(14));

        JLabel aviso = new JLabel(
                "<html><i>Los datos del empleado solo pueden ser modificados por el Gestor.</i></html>");
        aviso.setFont(new Font("SansSerif", Font.PLAIN, 11));
        aviso.setForeground(new Color(0x888888));
        aviso.setAlignmentX(LEFT_ALIGNMENT);
        p.add(aviso);

        return p;
    }

    /**
     * Crea el pie con el botón para cerrar el diálogo.
     */
    private JPanel crearPie() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
        p.setBackground(COLOR_BG);
        p.setBorder(new MatteBorder(1, 0, 0, 0, COLOR_BORDE));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCerrar.setBackground(COLOR_HEADER);
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setOpaque(true);
        btnCerrar.setBorderPainted(false);
        btnCerrar.setFocusPainted(false);
        btnCerrar.setPreferredSize(new Dimension(120, 36));
        btnCerrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCerrar.addActionListener(ev -> dispose());

        p.add(btnCerrar);
        return p;
    }

    /**
     * Crea una fila de campo de solo lectura con etiqueta y valor.
     */
    private JPanel campo(String etiqueta, String valor) {
        JPanel fila = new JPanel(new BorderLayout(0, 2));
        fila.setOpaque(false);
        fila.setAlignmentX(LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        JLabel lbl = new JLabel(etiqueta.toUpperCase());
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(COLOR_LABEL);

        JTextField tf = new JTextField(valor);
        tf.setEditable(false);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setForeground(COLOR_VALOR);
        tf.setBackground(new Color(0xF5F5F5));
        tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(5, 10, 5, 10)));

        fila.add(lbl, BorderLayout.NORTH);
        fila.add(tf, BorderLayout.CENTER);
        return fila;
    }

    /**
     * Crea la fila de solo lectura para mostrar los roles del empleado.
     */
    private JPanel campoRoles(Empleado empleado) {
        JPanel fila = new JPanel(new BorderLayout(0, 2));
        fila.setOpaque(false);
        fila.setAlignmentX(LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        JLabel lbl = new JLabel("ROLES ASIGNADOS");
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(COLOR_LABEL);

        JTextField tf = new JTextField(rolesTexto(empleado));
        tf.setEditable(false);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setForeground(COLOR_VALOR);
        tf.setBackground(new Color(0xF5F5F5));
        tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(5, 10, 5, 10)));

        fila.add(lbl, BorderLayout.NORTH);
        fila.add(tf, BorderLayout.CENTER);
        return fila;
    }

    /**
     * Convierte la lista de roles del empleado a texto legible.
     */
    private String rolesTexto(Empleado empleado) {
        java.util.List<TipoEmpleado> roles = empleado.getRoles();
        if (roles == null || roles.isEmpty())
            return "Sin rol asignado";
        StringBuilder sb = new StringBuilder();
        for (TipoEmpleado r : roles) {
            if (sb.length() > 0)
                sb.append(", ");
            switch (r) {
            case Ventas:
                sb.append("Ventas / Stock");
                break;
            case Pedidos:
                sb.append("Pedidos");
                break;
            case Valoracion:
                sb.append("Valoración");
                break;
            default:
                sb.append(r.name());
                break;
            }
        }
        return sb.toString();
    }
}