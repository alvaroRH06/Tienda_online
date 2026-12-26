package empleado;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

import enums.TipoEmpleado;
import usuarios.Empleado;

/**
 * Panel de perfil del empleado en modo solo lectura.
 * Muestra datos de cuenta y roles asignados.
 */
public class PanelPerfilEmpleado extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color C_FONDO = new Color(0xF4F4F4);
    private static final Color C_CARD = Color.WHITE;
    private static final Color C_BORDE = new Color(0xDDDDDD);
    private static final Color C_LABEL = new Color(0x6C757D);
    private static final Color C_VALOR = new Color(0x1A1A1A);
    private static final Color C_READONLY = new Color(0xF0F0F0);
    private static final Color C_HEADER = new Color(0x1A3A5C);

    /**
     * Construye el panel principal con banner y formulario.
     */
    public PanelPerfilEmpleado(Empleado empleado) {
        setLayout(new BorderLayout());
        setBackground(C_FONDO);

        add(crearBanner(empleado), BorderLayout.NORTH);
        add(crearFormulario(empleado), BorderLayout.CENTER);
    }

    /**
     * Crea el banner superior con usuario y resumen de roles.
     */
    private JPanel crearBanner(Empleado empleado) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 16));
        p.setBackground(C_HEADER);
        p.setBorder(new EmptyBorder(4, 0, 4, 0));

        JLabel avatar = new JLabel("👤");
        avatar.setFont(new Font("SansSerif", Font.PLAIN, 36));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel lblNombre = new JLabel(empleado.getUsuario());
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblNombre.setForeground(Color.WHITE);

        JLabel lblRol = new JLabel(rolesTexto(empleado));
        lblRol.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblRol.setForeground(new Color(0xAABBCC));

        info.add(lblNombre);
        info.add(Box.createVerticalStrut(3));
        info.add(lblRol);

        p.add(avatar);
        p.add(info);
        return p;
    }

    //Formulario de solo lectura

    /**
     * Crea la tarjeta central con todos los datos de la cuenta.
     */
    private JPanel crearFormulario(Empleado empleado) {
        // Wrapper que centra la tarjeta horizontalmente
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(C_FONDO);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(C_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(C_BORDE, 1), new EmptyBorder(28, 32, 28, 32)));

        // Título de sección
        JLabel titulo = new JLabel("Información de la Cuenta");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        titulo.setForeground(C_HEADER);
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        card.add(titulo);
        card.add(Box.createVerticalStrut(4));

        JSeparator sep = new JSeparator();
        sep.setForeground(C_BORDE);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(LEFT_ALIGNMENT);
        card.add(sep);
        card.add(Box.createVerticalStrut(20));

        // Campos
        card.add(campoCuenta("Nombre de usuario", empleado.getUsuario()));
        card.add(Box.createVerticalStrut(14));
        card.add(campoCuenta("DNI", empleado.getDNI()));
        card.add(Box.createVerticalStrut(14));
        card.add(campoCuenta("ID de empleado", String.valueOf(empleado.getID())));
        card.add(Box.createVerticalStrut(14));
        card.add(campoCuenta("Fecha de alta", empleado.getFechaCreacion().toString()));
        card.add(Box.createVerticalStrut(14));
        card.add(campoCuenta("Roles asignados", rolesTexto(empleado)));
        card.add(Box.createVerticalStrut(24));

        // Aviso informativo
        JPanel avisoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        avisoPanel.setBackground(new Color(0xFFF8E1));
        avisoPanel.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(0xFFD54F), 1),
                new EmptyBorder(8, 12, 8, 12)));
        avisoPanel.setAlignmentX(LEFT_ALIGNMENT);
        avisoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel ico = new JLabel("ℹ");
        ico.setFont(new Font("SansSerif", Font.BOLD, 13));
        ico.setForeground(new Color(0xE65100));

        JLabel aviso = new JLabel("Solo el Gestor puede modificar los datos del empleado.");
        aviso.setFont(new Font("SansSerif", Font.PLAIN, 11));
        aviso.setForeground(new Color(0x5D4037));

        avisoPanel.add(ico);
        avisoPanel.add(aviso);
        card.add(avisoPanel);

        // Anchura fija de la tarjeta central
        card.setPreferredSize(new Dimension(480, card.getPreferredSize().height));

        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.NORTH;
        gc.insets = new Insets(32, 0, 0, 0);
        wrapper.add(card, gc);
        return wrapper;
    }

    /**
     * Crea una fila de etiqueta y valor no editable.
     */
    private JPanel campoCuenta(String etiqueta, String valor) {
        JPanel fila = new JPanel(new BorderLayout(0, 4));
        fila.setOpaque(false);
        fila.setAlignmentX(LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JLabel lbl = new JLabel(etiqueta.toUpperCase());
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(C_LABEL);

        JTextField tf = new JTextField(valor);
        tf.setEditable(false);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setForeground(C_VALOR);
        tf.setBackground(C_READONLY);
        tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(C_BORDE, 1), new EmptyBorder(7, 12, 7, 12)));
        tf.setCaretColor(C_READONLY); // oculta el cursor para reforzar "solo lectura"

        fila.add(lbl, BorderLayout.NORTH);
        fila.add(tf, BorderLayout.CENTER);
        return fila;
    }

    /**
     * Convierte la lista de roles a un texto legible para mostrar.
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