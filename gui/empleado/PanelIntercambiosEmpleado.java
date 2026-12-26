package empleado;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

import intercambios.IntercambioAceptado;

/**
 * Panel para supervisar intercambios pendientes en tienda.
 * Muestra datos, observaciones y acción de finalización.
 */
public class PanelIntercambiosEmpleado extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final String CMD_FINALIZAR = "IE_FINAL_";

    private static final Color COLOR_FONDO = new Color(0xF4F4F4);
    private static final Color COLOR_CARD = Color.WHITE;
    private static final Color COLOR_BORDE = new Color(0xDDDDDD);
    private static final Color COLOR_VERDE = new Color(0x27AE60);
    private static final Color COLOR_NARANJA = new Color(0xE67E22);
    private static final Color COLOR_AZUL = new Color(0x2980B9);

    private JPanel panelLista;
    private ActionListener controlador;
    private Runnable onRecargar;
    private List<IntercambioAceptado> intercambios = new ArrayList<>();
    private List<JTextArea> areasObs = new ArrayList<>();

    /**
     * Construye el panel y prepara cabecera y lista de tarjetas.
     */
    public PanelIntercambiosEmpleado() {
        setLayout(new BorderLayout());
        setBackground(COLOR_FONDO);

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        header.setBackground(COLOR_CARD);
        header.setBorder(new MatteBorder(0, 0, 1, 0, COLOR_BORDE));
        JLabel lbl = new JLabel("Supervisión de Intercambios");
        lbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        JLabel sub = new JLabel("Intercambios pendientes de supervisión presencial");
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
     * Asigna el controlador de eventos del panel.
     */
    public void setControlador(ActionListener c) {
        this.controlador = c;
    }

    /**
     * Define la acción de recarga.
     */
    public void setOnRecargar(Runnable r) {
        this.onRecargar = r;
    }

    /**
     * Ejecuta la recarga
     */
    public void recargar() {
        if (onRecargar != null)
            onRecargar.run();
        else
            refrescar();
    }

    /**
     * Actualiza la lista de intercambios y repinta la vista.
     */
    public void setIntercambios(List<IntercambioAceptado> lista) {
        this.intercambios = new ArrayList<>(lista);
        refrescar();
    }

    /**
     * Devuelve los intercambios actualmente cargados.
     */
    public List<IntercambioAceptado> getIntercambios() {
        return intercambios;
    }

    /**
     * Devuelve las observaciones escritas en la tarjeta indicada.
     */
    public String getObservaciones(int idx) {
        if (idx >= 0 && idx < areasObs.size()) {
            return areasObs.get(idx).getText().trim();
        }
        return "";
    }

    /**
     * Redibuja la lista de intercambios o el estado vacío.
     */
    private void refrescar() {
        panelLista.removeAll();
        areasObs.clear();

        if (intercambios.isEmpty()) {
            JLabel vacio = new JLabel("No hay intercambios pendientes.", SwingConstants.CENTER);
            vacio.setFont(new Font("SansSerif", Font.ITALIC, 14));
            vacio.setForeground(new Color(0x888888));
            vacio.setAlignmentX(CENTER_ALIGNMENT);
            panelLista.add(Box.createVerticalStrut(50));
            panelLista.add(vacio);
        } else {
            for (int i = 0; i < intercambios.size(); i++) {
                JTextArea ta = new JTextArea(intercambios.get(i).getObservaciones(), 3, 30);
                ta.setLineWrap(true);
                ta.setWrapStyleWord(true);
                areasObs.add(ta);
                panelLista.add(crearTarjeta(intercambios.get(i), ta, i));
                panelLista.add(Box.createVerticalStrut(12));
            }
        }
        panelLista.revalidate();
        panelLista.repaint();
    }

    /**
     * Crea la tarjeta visual de un intercambio con observaciones y botón.
     */
    private JPanel crearTarjeta(IntercambioAceptado ia, JTextArea taObs, int idx) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(COLOR_CARD);
        card.setBorder(
                BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(14, 16, 14, 16)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        //Badge de estado
        JLabel lblEstado = new JLabel("PENDIENTE DE SUPERVISIÓN");
        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblEstado.setForeground(COLOR_NARANJA);

        //Datos del intercambio
        String objPrincipal = ia.getIntercambio() != null && ia.getIntercambio().getObjetoPrincipal() != null
                ? ia.getIntercambio().getObjetoPrincipal().getNombre()
                : "?";
        String duenio = ia.getIntercambio() != null && ia.getIntercambio().getDueño() != null
                ? ia.getIntercambio().getDueño().getUsuario()
                : "?";

        StringBuilder sbObjOfer = new StringBuilder();
        if (ia.getOfertaAceptada() != null) {
            for (int i = 0; i < ia.getOfertaAceptada().getObjetosOfertados().size(); i++) {
                if (i > 0)
                    sbObjOfer.append(", ");
                sbObjOfer.append(ia.getOfertaAceptada().getObjetosOfertados().get(i).getNombre());
            }
        }
        String ofertor = ia.getOfertaAceptada() != null && ia.getOfertaAceptada().getOfertor() != null
                ? ia.getOfertaAceptada().getOfertor().getUsuario()
                : "?";

        String citaStr = ia.getFechaHoraCitacion() != null ? ia.getFechaHoraCitacion().toLocalDate() + " "
                + ia.getFechaHoraCitacion().toLocalTime().toString().substring(0, 5) : "Pendiente de fecha";

        JPanel fInfo = new JPanel();
        fInfo.setLayout(new BoxLayout(fInfo, BoxLayout.Y_AXIS));
        fInfo.setOpaque(false);

        fInfo.add(lblEstado);
        fInfo.add(Box.createVerticalStrut(6));
        fInfo.add(linea("Propietario: " + duenio + "  →  ofrece: " + objPrincipal));
        fInfo.add(Box.createVerticalStrut(2));
        fInfo.add(linea("Ofertor: " + ofertor + "  →  ofrece: " + sbObjOfer));
        fInfo.add(Box.createVerticalStrut(2));
        fInfo.add(linea("Cita en tienda: " + citaStr));

        //Campo de observaciones
        JPanel fObs = new JPanel(new BorderLayout(0, 4));
        fObs.setOpaque(false);

        JLabel lblObs = new JLabel("Observaciones de la supervisión:");
        lblObs.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblObs.setForeground(new Color(0x555555));

        taObs.setFont(new Font("SansSerif", Font.PLAIN, 12));
        taObs.setBorder(
                BorderFactory.createCompoundBorder(new LineBorder(COLOR_BORDE, 1), new EmptyBorder(6, 8, 6, 8)));

        JScrollPane scrollObs = new JScrollPane(taObs);
        scrollObs.setBorder(null);
        scrollObs.setPreferredSize(new Dimension(Integer.MAX_VALUE, 70));

        fObs.add(lblObs, BorderLayout.NORTH);
        fObs.add(scrollObs, BorderLayout.CENTER);

        //Botón Finalizar
        JPanel fBots = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        fBots.setOpaque(false);

        JButton btnFinalizar = boton("Finalizar Intercambio", CMD_FINALIZAR + idx, COLOR_AZUL);
        btnFinalizar.addActionListener(controlador);
        fBots.add(btnFinalizar);

        //Composición de la tarjeta
        JPanel fCentro = new JPanel();
        fCentro.setLayout(new BoxLayout(fCentro, BoxLayout.Y_AXIS));
        fCentro.setOpaque(false);
        fCentro.add(fInfo);
        fCentro.add(Box.createVerticalStrut(10));
        fCentro.add(fObs);

        card.add(fCentro, BorderLayout.CENTER);
        card.add(fBots, BorderLayout.SOUTH);
        return card;
    }

    /**
     * Crea una línea de texto para mostrar información del intercambio.
     */
    private JLabel linea(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return l;
    }

    /**
     * Crea un botón de acción con estilo y comando.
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
        b.setPreferredSize(new Dimension(170, 32));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}