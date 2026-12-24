package frogger.vista;

import frogger.modelo.Juego;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Toolkit;
import javax.swing.JPanel;

/** Muestra el juego escalado al tamaño de la ventana. Swing ya aplica doble búfer. */
public final class PanelJuego extends JPanel {
    private final Juego juego;
    private final Renderizador renderizador;

    public PanelJuego(Juego juego, Renderizador renderizador, double escalaInicial) {
        this.juego = juego;
        this.renderizador = renderizador;
        setPreferredSize(new Dimension(
                (int) (Renderizador.ANCHO * escalaInicial), (int) (Renderizador.ALTO * escalaInicial)));
        setBackground(Color.BLACK);
        setFocusable(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        double escala = Math.min(
                (double) getWidth() / Renderizador.ANCHO, (double) getHeight() / Renderizador.ALTO);
        Graphics2D lienzo = (Graphics2D) g.create();
        lienzo.translate((getWidth() - Renderizador.ANCHO * escala) / 2,
                (getHeight() - Renderizador.ALTO * escala) / 2);
        lienzo.scale(escala, escala);
        lienzo.clipRect(0, 0, Renderizador.ANCHO, Renderizador.ALTO);
        renderizador.dibujar(lienzo, juego);
        lienzo.dispose();
        // En Linux evita que los fotogramas se acumulen sin mostrarse
        Toolkit.getDefaultToolkit().sync();
    }
}
