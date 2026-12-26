package empleado;

import util.FotoUtil;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

import enums.TipoEmpleado;
import sistema.Sistema;
import usuarios.Empleado;

/**
 * Panel principal de la zona de empleado.
 * Construye navegación y contenido según los roles asignados.
 */
public class EmpleadoFrame extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final String CARD_CATALOGO_VENTAS = "cat_ventas";
    public static final String CARD_NUEVO_PRODUCTO = "nuevo_prod";
    public static final String CARD_PEDIDOS = "pedidos";
    public static final String CARD_VALORACIONES = "valoraciones";
    public static final String CARD_INTERCAMBIOS_EMP = "intercambios_emp";
    public static final String CARD_PERFIL = "perfil_emp";

    public static final String CMD_CATALOGO = "EMP_CAT";
    public static final String CMD_NUEVA_CATEGORIA = "EMP_NUEVA_CAT";
    public static final String CMD_NUEVO_PRODUCTO_FORM = "EMP_NUEVO_PROD";
    public static final String CMD_PEDIDOS = "EMP_PEDIDOS";
    public static final String CMD_VALORACIONES = "EMP_VALORACIONES";
    public static final String CMD_INTERCAMBIOS_EMP = "EMP_INTERCAMBIOS";
    public static final String CMD_NOTIFICACIONES = "EMP_NOTI";
    public static final String CMD_PERFIL = "EMP_PERFIL";
    public static final String CMD_LOGOUT = "EMP_LOGOUT";

    private static final Color COLOR_HEADER = Color.WHITE;
    private static final Color COLOR_BORDE = new Color(0xDDDDDD);
    private static final Color COLOR_OSCURO = new Color(0x2B2B2B);
    private static final Color COLOR_NORMAL = new Color(0x333333);

    private PanelCatalogoVentas panelCatalogoVentas;
    private PanelNuevoProducto panelNuevoProducto;
    private PanelGestionPedidos panelGestionPedidos;
    private PanelValoraciones panelValoraciones;
    private PanelIntercambiosEmpleado panelIntercambiosEmpleado;
    private PanelPerfilEmpleado panelPerfilEmpleado;

    private CardLayout cardLayout;
    private JPanel panelContenido;

    private final Empleado empleado;
    private Runnable logoutCallback;
    private final Sistema sistema;
    private JPanel cabecera;

    /**
     * Inicializa el frame del empleado y crea su controlador principal.
     */
    public EmpleadoFrame(Empleado empleado, Sistema sistema) {
        this.empleado = empleado;
        this.sistema = sistema;

        setLayout(new BorderLayout());

        cabecera = crearCabecera();
        add(cabecera, BorderLayout.NORTH);
        add(crearAreaContenido(), BorderLayout.CENTER);

        new ControladorEmpleadoFrame(this, empleado, sistema);
    }

    /**
     * Crea la cabecera con logo, navegación y acciones rápidas.
     */
    private JPanel crearCabecera() {
        JPanel cab = new JPanel(new BorderLayout());
        cab.setBackground(COLOR_HEADER);
        cab.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDE));
        cab.setPreferredSize(new Dimension(0, 72));

        cab.add(crearLogo(), BorderLayout.WEST);
        cab.add(crearNavCentral(), BorderLayout.CENTER);
        cab.add(crearIconosDerecha(), BorderLayout.EAST);
        return cab;
    }

    /**
     * Crea el bloque izquierdo con logo y resumen de perfil.
     */
    private JPanel crearLogo() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        p.setOpaque(false);

        ImageIcon logoIcon = FotoUtil.getLogoAplicacion(90, 60);
        JLabel logo = logoIcon != null ? new JLabel(logoIcon, SwingConstants.CENTER)
                : new JLabel("<html><center><b>EL<br>SANTUARIO</b></center></html>", SwingConstants.CENTER);
        if (logoIcon == null) {
            logo.setFont(new Font("Serif", Font.BOLD, 11));
            logo.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Color.DARK_GRAY, 2),
                    new EmptyBorder(2, 4, 2, 4)));
        }
        logo.setPreferredSize(new Dimension(90, 60));
        p.add(logo);

        // Etiqueta de perfil
        String perfil = "Perfil: " + rolesTexto();
        JLabel lblPerfil = new JLabel(perfil);
        lblPerfil.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblPerfil.setForeground(new Color(0x666666));
        p.add(lblPerfil);
        return p;
    }

    /**
     * Devuelve un texto legible con los roles del empleado.
     */
    private String rolesTexto() {
        java.util.List<TipoEmpleado> roles = empleado.getRoles();
        if (roles == null || roles.isEmpty())
            return "Sin rol asignado";
        StringBuilder sb = new StringBuilder();
        for (TipoEmpleado r : roles) {
            if (sb.length() > 0)
                sb.append("/");
            switch (r) {
            case Ventas:
                sb.append("Ventas/Stock");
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
        return sb.toString() + ".";
    }

    /**
     * Crea la navegación central según los roles del empleado.
     */
    private JPanel crearNavCentral() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 20));
        p.setOpaque(false);

        java.util.List<TipoEmpleado> roles = empleado.getRoles();

        // Catálogo (siempre visible — todos los empleados ven el catálogo)
        p.add(crearBotonNav("▪ Catálogo", CMD_CATALOGO));

        if (roles != null && roles.contains(TipoEmpleado.Ventas)) {
            p.add(crearBotonNav("+ Nueva Categoría", CMD_NUEVA_CATEGORIA));
            p.add(crearBotonNav("+ Nuevo producto", CMD_NUEVO_PRODUCTO_FORM));
        }
        if (roles != null && roles.contains(TipoEmpleado.Pedidos)) {
            p.add(crearBotonNav("Pedidos", CMD_PEDIDOS));
        }
        if (roles != null && roles.contains(TipoEmpleado.Valoracion)) {
            p.add(crearBotonNav("Valoraciones", CMD_VALORACIONES));
            p.add(crearBotonNav("Intercambios", CMD_INTERCAMBIOS_EMP));
        }
        return p;
    }

    /**
     * Crea el bloque derecho con perfil, notificaciones y cierre de sesión.
     */
    private JPanel crearIconosDerecha() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 22));
        p.setOpaque(false);
        p.add(crearBotonIcono("👤 " + empleado.getUsuario() + " ▾", CMD_PERFIL));
        p.add(crearBotonIcono("🔔", CMD_NOTIFICACIONES));

        JButton btnLogout = new JButton("Cerrar sesión");
        btnLogout.setActionCommand(CMD_LOGOUT);
        btnLogout.setFont(new Font("SansSerif", Font.PLAIN, 11));
        btnLogout.setForeground(new Color(0xC0392B));
        btnLogout.setContentAreaFilled(false);
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.add(btnLogout);

        return p;
    }

    /**
     * Configura la acción a ejecutar al pulsar cerrar sesión.
     */
    public void setLogoutCallback(Runnable cb) {
        this.logoutCallback = cb;
    }

    /**
     * Devuelve la acción configurada para cerrar sesión.
     */
    public Runnable getLogoutCallback() {
        return logoutCallback;
    }

    /**
     * Crea un botón de navegación de la cabecera.
     */
    private JButton crearBotonNav(String texto, String cmd) {
        JButton b = new JButton(texto);
        b.setActionCommand(cmd);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBackground(null);
        b.setForeground(COLOR_NORMAL);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(6, 12, 6, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /**
     * Crea un botón de icono para acciones rápidas.
     */
    private JButton crearBotonIcono(String texto, String cmd) {
        JButton b = new JButton(texto);
        b.setActionCommand(cmd);
        b.setFont(new Font("SansSerif", Font.PLAIN, 14));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /**
     * Crea el área central con cards en función de los roles.
     */
    private JPanel crearAreaContenido() {
        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);

        java.util.List<TipoEmpleado> roles = empleado.getRoles();

        // Catálogo de ventas
        panelCatalogoVentas = new PanelCatalogoVentas();
        panelContenido.add(panelCatalogoVentas, CARD_CATALOGO_VENTAS);

        // Perfil
        panelPerfilEmpleado = new PanelPerfilEmpleado(empleado);
        panelContenido.add(panelPerfilEmpleado, CARD_PERFIL);

        if (roles != null && roles.contains(TipoEmpleado.Ventas)) {
            panelNuevoProducto = new PanelNuevoProducto();
            panelContenido.add(panelNuevoProducto, CARD_NUEVO_PRODUCTO);
        }
        if (roles != null && roles.contains(TipoEmpleado.Pedidos)) {
            panelGestionPedidos = new PanelGestionPedidos();
            panelContenido.add(panelGestionPedidos, CARD_PEDIDOS);
        }
        if (roles != null && roles.contains(TipoEmpleado.Valoracion)) {
            panelValoraciones = new PanelValoraciones();
            panelIntercambiosEmpleado = new PanelIntercambiosEmpleado();
            panelContenido.add(panelValoraciones, CARD_VALORACIONES);
            panelContenido.add(panelIntercambiosEmpleado, CARD_INTERCAMBIOS_EMP);
        }
        return panelContenido;
    }

    /**
     * Muestra una vista concreta del área de contenido.
     */
    public void mostrarPanel(String card) {
        cardLayout.show(panelContenido, card);
    }

    /**
     * Registra el controlador en todos los botones de la cabecera.
     */
    public void setControlador(ActionListener c) {
        for (Component comp : cabecera.getComponents()) {
            propagarControlador(comp, c);
        }
    }

    /**
     * Propaga recursivamente el controlador a los componentes hijos.
     */
    private void propagarControlador(Component comp, ActionListener c) {
        if (comp instanceof JButton) {
            ((JButton) comp).addActionListener(c);
        } else if (comp instanceof JPanel) {
            for (Component child : ((JPanel) comp).getComponents()) {
                propagarControlador(child, c);
            }
        }
    }

    /**
     * Devuelve el panel de catálogo de ventas.
     */
    public PanelCatalogoVentas getPanelCatalogoVentas() {
        return panelCatalogoVentas;
    }

    /**
     * Devuelve el panel de creación de producto.
     */
    public PanelNuevoProducto getPanelNuevoProducto() {
        return panelNuevoProducto;
    }

    /**
     * Devuelve el panel de gestión de pedidos.
     */
    public PanelGestionPedidos getPanelGestionPedidos() {
        return panelGestionPedidos;
    }

    /**
     * Devuelve el panel de valoraciones.
     */
    public PanelValoraciones getPanelValoraciones() {
        return panelValoraciones;
    }

    /**
     * Devuelve el panel de intercambios del empleado.
     */
    public PanelIntercambiosEmpleado getPanelIntercambiosEmpleado() {
        return panelIntercambiosEmpleado;
    }

    /**
     * Devuelve el panel de perfil del empleado.
     */
    public PanelPerfilEmpleado getPanelPerfilEmpleado() {
        return panelPerfilEmpleado;
    }
}