package util;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;

/**
 * Esta clase junta todo lo de cargar, elegir y guardar fotos.
 * Así no repito código de imágenes por toda la interfaz.
 */
public class FotoUtil {

    private static final String LOGO_RUTA = "foto/logo_santuario.jpg";
    private static final String DIR_FOTOS = "foto";

    //Logo de la aplicación

    /**
     * Devuelve el logo de la app ya escalado al tamaño que se le pida.
     * Si no existe el archivo, devuelve null.
     */
    public static ImageIcon getLogoAplicacion(int ancho, int alto) {
        return cargar(LOGO_RUTA, ancho, alto);
    }

    //Carga de imágenes

    /**
     * Carga una imagen desde disco y la ajusta al tamaño indicado.
     * Si la ruta no vale o falla la lectura, devuelve null.
     */
    public static ImageIcon cargar(String ruta, int ancho, int alto) {
        if (ruta == null || ruta.isEmpty())
            return null;
        File f = new File(ruta);
        if (!f.exists())
            return null;
        try {
            BufferedImage bi = ImageIO.read(f);
            if (bi == null)
                return null;
            Image img = bi.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            return null;
        }
    }

    //Selección de imagen

    /**
     * Abre un selector de archivos para elegir una imagen.
     * Devuelve la ruta elegida o null si se cancela.
     */
    public static String seleccionar(Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar imagen");
        chooser.setFileFilter(
                new FileNameExtensionFilter("Imágenes (jpg, jpeg, png, gif, bmp)", "jpg", "jpeg", "png", "gif", "bmp"));
        chooser.setAcceptAllFileFilterUsed(true);
        File dirFotos = new File(DIR_FOTOS);
        if (dirFotos.exists())
            chooser.setCurrentDirectory(dirFotos);
        if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile().getAbsolutePath();
        }
        return null;
    }

    //Guardado de imágenes

    /**
     * Copia la foto original a la carpeta foto con un nombre nuevo.
     * Si algo falla durante la copia, devuelve null.
     */
    public static String guardarFoto(File fotoOriginal, String prefijo, String id) {
        if (fotoOriginal == null || !fotoOriginal.exists())
            return null;

        String nombre = fotoOriginal.getName();
        int dot = nombre.lastIndexOf('.');
        String ext = (dot >= 0) ? nombre.substring(dot).toLowerCase() : ".jpg";

        File dir = new File(DIR_FOTOS);
        if (!dir.exists())
            dir.mkdirs();

        File destino = new File(dir, prefijo + id + ext);

        try (InputStream in = new FileInputStream(fotoOriginal); OutputStream out = new FileOutputStream(destino)) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0)
                out.write(buf, 0, n);
            return destino.getAbsolutePath();
        } catch (IOException e) {
            return null;
        }
    }
}