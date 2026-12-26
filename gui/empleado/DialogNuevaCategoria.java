package empleado;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

import productos.Categoria;

/**
 * Diálogo para crear una categoría nueva.
 * Permite indicar nombre y categoría padre opcional.
 */
public class DialogNuevaCategoria extends JDialog {

    private static final long serialVersionUID = 1L;

    public static final String CMD_CREAR = "CAT_CREAR";
    public static final String CMD_CANCELAR = "CAT_CANCELAR";

    private static final String SIN_PADRE = "(Sin categoría padre)";

    private static final Color COLOR_BORDE = new Color(0xDDDDDD);
    private static final Color COLOR_OSCURO = new Color(0x2B2B2B);

    private JTextField txtNombre;
    private JComboBox<String> cbJerarquia;
    private JButton btnCrear;
    private JButton btnCancelar;

    /**
     * Construye el diálogo y monta sus secciones principales.
     */
    public DialogNuevaCategoria(Window owner) {
        super(owner, "Nueva Categoría", ModalityType.APPLICATION_MODAL);
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        add(crearFormulario(), BorderLayout.CENTER);
        add(crearBotones(), BorderLayout.SOUTH);
        pack();
        setMinimumSize(new Dimension(340, getHeight()));
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    /**
     * Crea el formulario con campos de nombre y jerarquía.
     */
    private JPanel crearFormulario() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(18, 22, 10, 22));

        p.add(etiqueta("Nombre *"));
        p.add(Box.createVerticalStrut(5));
        txtNombre = new JTextField();
        txtNombre.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtNombre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtNombre.setAlignmentX(LEFT_ALIGNMENT);
        txtNombre.setBorder(
                BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(5, 8, 5, 8)));
        p.add(txtNombre);

        p.add(Box.createVerticalStrut(14));

        p.add(etiqueta("Categoría padre"));
        p.add(Box.createVerticalStrut(5));
        cbJerarquia = new JComboBox<>();
        cbJerarquia.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cbJerarquia.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbJerarquia.setAlignmentX(LEFT_ALIGNMENT);
        cbJerarquia.setBackground(Color.WHITE);
        p.add(cbJerarquia);

        p.add(Box.createVerticalStrut(8));
        return p;
    }

    /**
     * Crea la barra de botones para cancelar o crear la categoría.
     */
    private JPanel crearBotones() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new MatteBorder(1, 0, 0, 0, COLOR_BORDE));

        btnCancelar = new JButton("Cancelar");
        btnCancelar.setActionCommand(CMD_CANCELAR);
        btnCancelar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnCancelar.setFocusPainted(false);

        btnCrear = new JButton("Crear categoría");
        btnCrear.setActionCommand(CMD_CREAR);
        btnCrear.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCrear.setBackground(COLOR_OSCURO);
        btnCrear.setForeground(Color.WHITE);
        btnCrear.setOpaque(true);
        btnCrear.setBorderPainted(false);
        btnCrear.setFocusPainted(false);
        btnCrear.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        p.add(btnCancelar);
        p.add(btnCrear);
        return p;
    }

    /**
     * Crea una etiqueta con el estilo visual del formulario.
     */
    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    // Métodos para actualizar la vista

    /**
     * Carga en el combo las categorías disponibles como posibles padres.
     */
    public void cargarCategorias(List<Categoria> categorias) {
        cbJerarquia.removeAllItems();
        cbJerarquia.addItem(SIN_PADRE);
        for (Categoria c : categorias) {
            cbJerarquia.addItem(c.getNombre());
        }
    }

    /**
     * Cierra el diálogo actual.
     */
    public void cerrar() {
        dispose();
    }

    /**
     * Muestra un mensaje de error en pantalla.
     */
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Muestra un mensaje de éxito tras crear la categoría.
     */
    public void mostrarExito(String nombre) {
        JOptionPane.showMessageDialog(this, "Categoría «" + nombre + "» creada correctamente.", "Categoría creada",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Asocia el controlador a los botones de la vista.
     */
    public void setControlador(ActionListener c) {
        btnCrear.addActionListener(c);
        btnCancelar.addActionListener(c);
    }

    /**
     * Devuelve el nombre de categoría escrito por el usuario.
     */
    public String getNombreCategoria() {
        return txtNombre.getText().trim();
    }

    /**
     * Devuelve la categoría padre elegida o null si no hay.
     */
    public String getCategoriaPadreSeleccionada() {
        String sel = (String) cbJerarquia.getSelectedItem();
        return SIN_PADRE.equals(sel) ? null : sel;
    }
}