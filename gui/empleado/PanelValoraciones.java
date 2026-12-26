package empleado;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

import enums.EstadoObjetoMiCartera;
import productos.ObjetoIntercambio;

/**
 * Panel para mostrar y gestionar objetos pendientes de valoración.
 * Renderiza tarjetas y delega acciones al controlador.
 */
public class PanelValoraciones extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final String CMD_VALORAR = "VAL_VALORAR_";

    private static final Color COLOR_FONDO = new Color(0xF4F4F4);
    private static final Color COLOR_CARD = Color.WHITE;
    private static final Color COLOR_BORDE = new Color(0xDDDDDD);
    private static final Color COLOR_AZUL = new Color(0x2980B9);

    private JPanel panelLista;
    private ActionListener controlador;
    private Runnable onRecargar;
    private List<ObjetoIntercambio> objetos = new ArrayList<>();

    /**
     * Inicializa el panel con cabecera y lista scrolleable.
     */
    public PanelValoraciones() {
        setLayout(new BorderLayout());
        setBackground(COLOR_FONDO);

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        header.setBackground(COLOR_CARD);
        header.setBorder(new MatteBorder(0, 0, 1, 0, COLOR_BORDE));
        JLabel lbl = new JLabel("Valoracion de Objetos");
        lbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        JLabel sub = new JLabel("Objetos pendientes de tasacion presencial");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(0x666666));
        header.add(lbl);
        header.add(Box.createHorizontalStrut(8));
        header.add(sub);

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
     * Carga la lista de objetos y refresca como se ve.
     */
    public void setObjetos(List<ObjetoIntercambio> lista) {
        this.objetos = new ArrayList<>(lista);
        refrescar();
    }

    /**
     * Configura la acción externa que se ejecuta al recargar.
     */
    public void setOnRecargar(Runnable r) {
        this.onRecargar = r;
    }

    /**
     * Ejecuta la recarga.
     */
    public void recargar() {
        if (onRecargar != null)
            onRecargar.run();
        else
            refrescar();
    }

    /**
     * Recalcula y pinta los objetos pendientes de valoración.
     */
    private void refrescar() {
        panelLista.removeAll();
        List<ObjetoIntercambio> pendientes = new ArrayList<>();
        for (ObjetoIntercambio o : objetos) {
            if (o.getEstadoEnCartera() == EstadoObjetoMiCartera.PendienteValorar) {
                pendientes.add(o);
            }
        }
        if (pendientes.isEmpty()) {
            JLabel vacio = new JLabel("No hay objetos pendientes de valoracion.", SwingConstants.CENTER);
            vacio.setFont(new Font("SansSerif", Font.ITALIC, 14));
            vacio.setForeground(new Color(0x888888));
            vacio.setAlignmentX(CENTER_ALIGNMENT);
            panelLista.add(Box.createVerticalStrut(50));
            panelLista.add(vacio);
        } else {
            for (ObjetoIntercambio o : pendientes) {
                panelLista.add(crearTarjeta(o));
                panelLista.add(Box.createVerticalStrut(8));
            }
        }
        panelLista.revalidate();
        panelLista.repaint();
    }

    /**
     * Crea la tarjeta visual de un objeto con su botón de valorar.
     */
    private JPanel crearTarjeta(ObjetoIntercambio o) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(COLOR_CARD);
        card.setBorder(
                BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(12, 16, 12, 16)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JPanel fInfo = new JPanel();
        fInfo.setLayout(new BoxLayout(fInfo, BoxLayout.Y_AXIS));
        fInfo.setOpaque(false);

        JLabel lblNombre = new JLabel(o.getNombre());
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 13));

        String propietario = o.getUsuario() != null ? o.getUsuario().getUsuario() : "Desconocido";
        JLabel lblOwner = new JLabel("Propietario: " + propietario);
        lblOwner.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblOwner.setForeground(new Color(0x555555));

        JLabel lblDesc = new JLabel("<html><i>" + truncar(o.getDescripcion(), 80) + "</i></html>");
        lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblDesc.setForeground(new Color(0x666666));

        String cats = o.getCategorias().isEmpty() ? "Sin categorias" : o.getCategorias().get(0).getNombre();
        JLabel lblCat = new JLabel("Categoria: " + cats);
        lblCat.setFont(new Font("SansSerif", Font.PLAIN, 11));

        fInfo.add(lblNombre);
        fInfo.add(Box.createVerticalStrut(3));
        fInfo.add(lblOwner);
        fInfo.add(Box.createVerticalStrut(3));
        fInfo.add(lblDesc);
        fInfo.add(Box.createVerticalStrut(3));
        fInfo.add(lblCat);

        JPanel fBots = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        fBots.setOpaque(false);
        String uid = o.getID().toString();
        JButton btnVal = boton("Valorar", CMD_VALORAR + uid, COLOR_AZUL);
        if (controlador != null)
            btnVal.addActionListener(controlador);
        fBots.add(btnVal);

        card.add(fInfo, BorderLayout.CENTER);
        card.add(fBots, BorderLayout.SOUTH);
        return card;
    }

    /**
     * Construye un botón de acción con estilo uniforme.
     */
    private JButton boton(String texto, String cmd, Color bg) {
        JButton b = new JButton(texto);
        b.setActionCommand(cmd);
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setPreferredSize(new Dimension(100, 28));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /**
     * Recorta un texto largo y añade puntos suspensivos.
     */
    private String truncar(String s, int max) {
        return s != null && s.length() > max ? s.substring(0, max) + "..." : s;
    }

    /**
     * Registra el controlador que atenderá los botones del panel.
     */
    public void setControlador(ActionListener c) {
        this.controlador = c;
    }

    /**
     * Devuelve la colección de objetos actualmente cargada.
     */
    public List<ObjetoIntercambio> getObjetos() {
        return objetos;
    }
}