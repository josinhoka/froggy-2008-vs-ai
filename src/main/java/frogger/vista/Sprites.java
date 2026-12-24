package frogger.vista;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import javax.imageio.ImageIO;

/** Las imágenes originales de 2008, cargadas una sola vez. */
public record Sprites(
        BufferedImage carretera,
        BufferedImage rana,
        BufferedImage ranaAplastada,
        BufferedImage cocheDerecha,
        BufferedImage cocheIzquierda,
        BufferedImage ganar,
        BufferedImage gameOver) {

    public static Sprites cargar() {
        return new Sprites(
                leer("carretera.gif"),
                leer("rana.gif"),
                leer("perder.png"),
                leer("cocheDerecha.gif"),
                leer("cocheIzquierda.gif"),
                leer("ganar.gif"),
                leer("game_over.gif"));
    }

    private static BufferedImage leer(String nombre) {
        URL url = Sprites.class.getResource("/frogger/imagenes/" + nombre);
        if (url == null) {
            throw new IllegalStateException("Falta la imagen " + nombre);
        }
        try {
            return ImageIO.read(url);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + nombre, e);
        }
    }
}
