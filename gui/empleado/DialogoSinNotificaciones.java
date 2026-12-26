package empleado;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Diálogo para avisar que no hay notificaciones pendientes.
 * Se muestra desde un método estático de utilidad.
 */
class DialogoSinNotificaciones extends JDialog {

    private static final long serialVersionUID = 1L;

    /**
     * Construye el diálogo informativo sin notificaciones nuevas.
     */
    private DialogoSinNotificaciones(Window owner) {
        super(owner, "Notificaciones", ModalityType.APPLICATION_MODAL);
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setResizable(false);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(28, 36, 20, 36));

        JLabel ico = new JLabel("🔔", SwingConstants.CENTER);
        ico.setFont(new Font("SansSerif", Font.PLAIN, 36));
        ico.setAlignmentX(CENTER_ALIGNMENT);

        JLabel msg = new JLabel("No hay notificaciones nuevas");
        msg.setFont(new Font("SansSerif", Font.BOLD, 14));
        msg.setForeground(new Color(0x333333));
        msg.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Estás al día con todos los pedidos");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(0x888888));
        sub.setAlignmentX(CENTER_ALIGNMENT);

        p.add(ico);
        p.add(Box.createVerticalStrut(10));
        p.add(msg);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        p.add(Box.createVerticalStrut(20));

        JButton btn = new JButton("Cerrar");
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(new Color(0x1A3A5C));
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setAlignmentX(CENTER_ALIGNMENT);
        btn.setPreferredSize(new Dimension(120, 34));
        btn.setMaximumSize(new Dimension(120, 34));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(ev -> dispose());
        p.add(btn);

        add(p, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(owner);
    }

    /**
     * Muestra el diálogo modal indicando que no hay notificaciones.
     */
    static void mostrar(Window owner) {
        new DialogoSinNotificaciones(owner).setVisible(true);
    }
}