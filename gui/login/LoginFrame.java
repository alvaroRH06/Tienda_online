package login;

import util.FotoUtil;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

import navigation.LoginCallback;
import sistema.Sistema;

/**
 * Panel de entrada a la aplicación.
 * Gestiona tres tarjetas internas: bienvenida (con las tres opciones de acceso),
 * inicio de sesión y registro de nueva cuenta.
 */
public class LoginFrame extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final String CMD_LOGIN = "LOGIN";

    private static final Color COLOR_FONDO  = new Color(0xF4F4F4);
    private static final Color COLOR_VERDE  = new Color(0x2E7D32);
    private static final Color COLOR_OSCURO = new Color(0x2B2B2B);
    private static final Color COLOR_ERROR  = new Color(0xC62828);
    private static final Color COLOR_BORDE  = new Color(0xCCCCCC);

    // Campos del formulario de login
    private JTextField     txtUsuario;
    private JPasswordField txtContrasena;
    private JLabel         lblError;

    // Campos del formulario de registro
    private JTextField     txtRegUsuario;
    private JPasswordField txtRegContrasena;
    private JPasswordField txtRegConfirmar;
    private JTextField     txtRegDNI;
    private JLabel         lblRegError;

    // Navegación interna
    private CardLayout cardLayout;
    private JPanel     panelCards;

    private static final String CARD_BIENVENIDA = "BIENVENIDA";
    private static final String CARD_LOGIN_FORM = "LOGIN_FORM";
    private static final String CARD_REGISTRO   = "REGISTRO";

    private final Sistema       sistema;
    private final LoginCallback callback;

    /**
     * Construye el panel de entrada mostrando primero la tarjeta de bienvenida.
     */
    public LoginFrame(Sistema sistema, LoginCallback callback) {
        this.sistema  = sistema;
        this.callback = callback;

        setLayout(new BorderLayout());
        setBackground(COLOR_FONDO);
        add(crearCabecera(),   BorderLayout.NORTH);
        add(crearPanelCards(), BorderLayout.CENTER);

        ControladorLogin ctrl = new ControladorLogin(this, sistema);
        txtUsuario.addActionListener(ctrl);
        txtContrasena.addActionListener(ctrl);
    }

    // ── Cabecera ──────────────────────────────────────────────────────────────

    private JPanel crearCabecera() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        p.setBackground(COLOR_OSCURO);

        ImageIcon logoIcon = FotoUtil.getLogoAplicacion(90, 65);
        JLabel logo = logoIcon != null
                ? new JLabel(logoIcon, SwingConstants.CENTER)
                : new JLabel("<html><center><b>EL<br>SANTUARIO</b></center></html>", SwingConstants.CENTER);
        if (logoIcon == null) {
            logo.setFont(new Font("Serif", Font.BOLD, 14));
            logo.setForeground(Color.WHITE);
            logo.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(Color.WHITE, 2), new EmptyBorder(4, 8, 4, 8)));
        }
        logo.setPreferredSize(new Dimension(90, 65));

        JLabel titulo = new JLabel("El Santuario");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);

        p.add(logo);
        p.add(Box.createHorizontalStrut(14));
        p.add(titulo);
        return p;
    }

    // ── CardLayout central ────────────────────────────────────────────────────

    private JPanel crearPanelCards() {
        cardLayout = new CardLayout();
        panelCards = new JPanel(cardLayout);
        panelCards.setBackground(COLOR_FONDO);
        panelCards.add(crearTarjetaBienvenida(), CARD_BIENVENIDA);
        panelCards.add(crearTarjetaLogin(),      CARD_LOGIN_FORM);
        panelCards.add(crearTarjetaRegistro(),   CARD_REGISTRO);
        return panelCards;
    }

    // ── Tarjeta de bienvenida ─────────────────────────────────────────────────

    private JPanel crearTarjetaBienvenida() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(COLOR_FONDO);
        outer.setBorder(new EmptyBorder(30, 40, 10, 40));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDE, 1), new EmptyBorder(30, 36, 30, 36)));

        JLabel lblBienvenida = new JLabel("Bienvenido");
        lblBienvenida.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblBienvenida.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel("¿Cómo quieres acceder?");
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitulo.setForeground(new Color(0x666666));
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnLogin = crearBotonPrincipal("Iniciar sesión", COLOR_VERDE);
        btnLogin.addActionListener(e -> cardLayout.show(panelCards, CARD_LOGIN_FORM));

        JButton btnRegistro = crearBotonPrincipal("Registrarse", COLOR_OSCURO);
        btnRegistro.addActionListener(e -> cardLayout.show(panelCards, CARD_REGISTRO));

        JButton btnInvitado = new JButton("Entrar como invitado");
        btnInvitado.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnInvitado.setForeground(new Color(0x555555));
        btnInvitado.setContentAreaFilled(false);
        btnInvitado.setBorderPainted(false);
        btnInvitado.setFocusPainted(false);
        btnInvitado.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnInvitado.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnInvitado.addActionListener(e -> callback.onLoginSuccess(null, sistema));

        card.add(lblBienvenida);
        card.add(Box.createVerticalStrut(6));
        card.add(lblSubtitulo);
        card.add(Box.createVerticalStrut(24));
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(10));
        card.add(btnRegistro);
        card.add(Box.createVerticalStrut(16));
        card.add(new JSeparator());
        card.add(Box.createVerticalStrut(12));
        card.add(btnInvitado);

        outer.add(card, new GridBagConstraints());
        return outer;
    }

    // ── Tarjeta de inicio de sesión ───────────────────────────────────────────

    private JPanel crearTarjetaLogin() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(COLOR_FONDO);
        outer.setBorder(new EmptyBorder(20, 40, 10, 40));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDE, 1), new EmptyBorder(24, 28, 24, 28)));

        GridBagConstraints g = new GridBagConstraints();
        g.fill    = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.gridx   = 0;

        JButton btnVolver = crearBotonVolver();
        btnVolver.addActionListener(e -> {
            lblError.setText(" ");
            cardLayout.show(panelCards, CARD_BIENVENIDA);
        });

        JLabel lblTitulo = new JLabel("Iniciar sesión");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);

        lblError = new JLabel(" ");
        lblError.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblError.setForeground(COLOR_ERROR);
        lblError.setHorizontalAlignment(SwingConstants.CENTER);

        txtUsuario    = campoTexto("Usuario");
        txtContrasena = new JPasswordField();
        estilizarCampo(txtContrasena);

        JButton btnLogin = crearBotonPrincipal("Iniciar sesión", COLOR_VERDE);
        btnLogin.setActionCommand(CMD_LOGIN);
        btnLogin.addActionListener(e -> intentarLogin());

        g.gridy = 0; g.insets = new Insets(0, 0, 4, 0);
        card.add(btnVolver, g);
        g.gridy = 1; g.insets = new Insets(0, 0, 16, 0);
        card.add(lblTitulo, g);
        g.gridy = 2; g.insets = new Insets(0, 0, 4, 0);
        card.add(etiqueta("Usuario:"), g);
        g.gridy = 3; g.insets = new Insets(0, 0, 12, 0);
        card.add(txtUsuario, g);
        g.gridy = 4; g.insets = new Insets(0, 0, 4, 0);
        card.add(etiqueta("Contraseña:"), g);
        g.gridy = 5; g.insets = new Insets(0, 0, 6, 0);
        card.add(txtContrasena, g);
        g.gridy = 6; g.insets = new Insets(0, 0, 14, 0);
        card.add(lblError, g);
        g.gridy = 7; g.insets = new Insets(0, 0, 0, 0);
        card.add(btnLogin, g);

        outer.add(card, new GridBagConstraints());
        return outer;
    }

    // ── Tarjeta de registro ───────────────────────────────────────────────────

    private JPanel crearTarjetaRegistro() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(COLOR_FONDO);
        outer.setBorder(new EmptyBorder(20, 40, 10, 40));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDE, 1), new EmptyBorder(24, 28, 24, 28)));

        GridBagConstraints g = new GridBagConstraints();
        g.fill    = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.gridx   = 0;

        JButton btnVolver = crearBotonVolver();
        btnVolver.addActionListener(e -> {
            lblRegError.setText(" ");
            cardLayout.show(panelCards, CARD_BIENVENIDA);
        });

        JLabel lblTitulo = new JLabel("Crear cuenta");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);

        lblRegError = new JLabel(" ");
        lblRegError.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblRegError.setForeground(COLOR_ERROR);
        lblRegError.setHorizontalAlignment(SwingConstants.CENTER);

        txtRegUsuario    = campoTexto("Nombre de usuario");
        txtRegContrasena = new JPasswordField();
        estilizarCampo(txtRegContrasena);
        txtRegConfirmar  = new JPasswordField();
        estilizarCampo(txtRegConfirmar);
        txtRegDNI        = campoTexto("DNI (ej. 12345678A)");

        JButton btnCrear = crearBotonPrincipal("Crear cuenta", COLOR_VERDE);
        btnCrear.addActionListener(e -> intentarRegistro());

        g.gridy =  0; g.insets = new Insets(0, 0, 4, 0);
        card.add(btnVolver, g);
        g.gridy =  1; g.insets = new Insets(0, 0, 16, 0);
        card.add(lblTitulo, g);
        g.gridy =  2; g.insets = new Insets(0, 0, 4, 0);
        card.add(etiqueta("Usuario:"), g);
        g.gridy =  3; g.insets = new Insets(0, 0, 12, 0);
        card.add(txtRegUsuario, g);
        g.gridy =  4; g.insets = new Insets(0, 0, 4, 0);
        card.add(etiqueta("Contraseña:"), g);
        g.gridy =  5; g.insets = new Insets(0, 0, 12, 0);
        card.add(txtRegContrasena, g);
        g.gridy =  6; g.insets = new Insets(0, 0, 4, 0);
        card.add(etiqueta("Confirmar contraseña:"), g);
        g.gridy =  7; g.insets = new Insets(0, 0, 12, 0);
        card.add(txtRegConfirmar, g);
        g.gridy =  8; g.insets = new Insets(0, 0, 4, 0);
        card.add(etiqueta("DNI:"), g);
        g.gridy =  9; g.insets = new Insets(0, 0, 6, 0);
        card.add(txtRegDNI, g);
        g.gridy = 10; g.insets = new Insets(0, 0, 14, 0);
        card.add(lblRegError, g);
        g.gridy = 11; g.insets = new Insets(0, 0, 0, 0);
        card.add(btnCrear, g);

        outer.add(card, new GridBagConstraints());
        return outer;
    }

    // ── Lógica de login ───────────────────────────────────────────────────────

    void intentarLogin() {
        String usuario    = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            mostrarError("Introduce usuario y contraseña.");
            return;
        }

        usuarios.Usuario user = sistema.iniciarSesion(usuario, contrasena);
        if (user == null) {
            mostrarError("Usuario o contraseña incorrectos.");
            return;
        }

        callback.onLoginSuccess(user, sistema);
    }

    // ── Lógica de registro ────────────────────────────────────────────────────

    private void intentarRegistro() {
        String usuario    = txtRegUsuario.getText().trim();
        String contrasena = new String(txtRegContrasena.getPassword());
        String confirmar  = new String(txtRegConfirmar.getPassword());
        String dni        = txtRegDNI.getText().trim();

        if (usuario.isEmpty() || contrasena.isEmpty() || confirmar.isEmpty() || dni.isEmpty()) {
            lblRegError.setText("Rellena todos los campos.");
            return;
        }
        if (!contrasena.equals(confirmar)) {
            lblRegError.setText("Las contraseñas no coinciden.");
            return;
        }

        usuarios.Cliente cliente = sistema.registrarCliente(usuario, contrasena, dni);
        if (cliente == null) {
            lblRegError.setText("El nombre de usuario ya existe.");
            return;
        }

        callback.onLoginSuccess(cliente, sistema);
    }

    // ── API pública ───────────────────────────────────────────────────────────

    public void mostrarError(String msg) { lblError.setText(msg); }
    public String getUsuario()           { return txtUsuario.getText().trim(); }
    public String getContrasena()        { return new String(txtContrasena.getPassword()); }

    // ── Helpers de estilo ─────────────────────────────────────────────────────

    private JButton crearBotonPrincipal(String texto, Color fondo) {
        JButton btn = new JButton(texto);
        btn.setBackground(fondo);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBorder(new EmptyBorder(12, 0, 12, 0));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    private JButton crearBotonVolver() {
        JButton btn = new JButton("← Volver");
        btn.setFont(new Font("SansSerif", Font.PLAIN, 11));
        btn.setForeground(new Color(0x555555));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        return btn;
    }

    private JTextField campoTexto(String placeholder) {
        JTextField tf = new JTextField(placeholder) {
            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() || getText().equals(placeholder)) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(new Color(0xAAAAAA));
                    g2.setFont(getFont());
                }
            }
        };
        estilizarCampo(tf);
        return tf;
    }

    private void estilizarCampo(JComponent c) {
        c.setFont(new Font("SansSerif", Font.PLAIN, 13));
        c.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDE, 1), new EmptyBorder(8, 10, 8, 10)));
    }

    private JLabel etiqueta(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return l;
    }
}
