package gestor;

import java.awt.*;
import javax.swing.*;

/**
 * FlowLayout extendido que calcula correctamente su altura preferida cuando
 * esta dentro de un JScrollPane, permitiendo que las tarjetas hagan wrap de
 * linea sin que el scroll horizontal aparezca innecesariamente.
 */
public class WrapLayout extends FlowLayout {

	private static final long serialVersionUID = 1L;

	/** Construye un WrapLayout con la alineacion y gaps indicados */
	public WrapLayout(int align, int hgap, int vgap) {
		super(align, hgap, vgap);
	}

	@Override
	public Dimension preferredLayoutSize(Container target) {
		return layoutSize(target, true);
	}

	@Override
	public Dimension minimumLayoutSize(Container target) {
		return layoutSize(target, false);
	}

	/**
	 * Calcula el tamaño de layout recorriendo los componentes y simulando el wrap
	 * para conocer cuantas filas se necesitan.
	 */
	private Dimension layoutSize(Container target, boolean preferred) {
		synchronized (target.getTreeLock()) {
			int targetWidth = target.getSize().width;
			if (targetWidth == 0) {
				targetWidth = Integer.MAX_VALUE;
			}

			int hgap = getHgap();
			int vgap = getVgap();
			Insets insets = target.getInsets();
			int maxWidth = targetWidth - (insets.left + insets.right + hgap * 2);

			Dimension dim = new Dimension(0, 0);
			int rowWidth = 0;
			int rowHeight = 0;

			for (int i = 0; i < target.getComponentCount(); i++) {
				Component m = target.getComponent(i);
				if (m.isVisible()) {
					Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
					if (rowWidth + d.width > maxWidth) {
						dim.height += rowHeight + vgap;
						dim.width = Math.max(dim.width, rowWidth);
						rowWidth = 0;
						rowHeight = 0;
					}
					rowWidth += d.width + hgap;
					rowHeight = Math.max(rowHeight, d.height);
				}
			}

			dim.height += rowHeight;
			dim.width = Math.max(dim.width, rowWidth);
			dim.height += insets.top + insets.bottom + vgap * 2;
			dim.width += insets.left + insets.right + hgap * 2;

			return dim;
		}
	}
}
