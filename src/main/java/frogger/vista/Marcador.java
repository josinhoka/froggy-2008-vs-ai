package frogger.vista;

import frogger.modelo.Juego;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

/** Barra superior con la puntuación e inferior con vidas, tiempo y cruces. */
final class Marcador {
    static final int ALTO_CABECERA = 56;
    static final int ALTO_PIE = 44;
    private static final int MARGEN = 18;
    private static final int X_BARRA = 126;
    private static final int ANCHO_BARRA = 210;

    private Marcador() {
    }

    static void dibujar(Graphics2D g, Juego juego, double reloj, boolean silenciado) {
        int ancho = Renderizador.ANCHO;
        barra(g, 0, ALTO_CABECERA);
        FuentePixel.escribir(g, "PUNTOS", MARGEN, 10, 1.5, Paleta.GRIS);
        FuentePixel.escribir(g, "%06d".formatted(juego.puntos()), MARGEN, 27, 3, Paleta.BLANCO);
        FuentePixel.centrado(g, "NIVEL", ancho / 2.0, 10, 1.5, Paleta.GRIS);
        FuentePixel.centrado(g, "%02d".formatted(juego.nivel().numero()), ancho / 2.0, 27, 3, Paleta.CIAN);
        FuentePixel.aLaDerecha(g, "RÉCORD", ancho - MARGEN, 10, 1.5, Paleta.GRIS);
        FuentePixel.aLaDerecha(g, "%06d".formatted(juego.record()), ancho - MARGEN, 27, 3, Paleta.AMARILLO);

        int y = Renderizador.ALTO - ALTO_PIE;
        barra(g, y, ALTO_PIE);
        for (int i = 0; i < Juego.VIDAS_INICIALES; i++) {
            if (i < juego.vidas()) {
                DibujoRana.icono(g, MARGEN + 12 + i * 30, y + 22, 26);
            } else {
                g.setColor(Paleta.NOCHE_CLARA);
                g.fillOval(MARGEN + 7 + i * 30, y + 17, 10, 10);
            }
        }
        tiempo(g, juego, y, reloj);
        altavoz(g, 396, y + 22, silenciado);
        for (int i = 0; i < Juego.CRUCES_POR_NIVEL; i++) {
            nenufar(g, ancho - MARGEN - 14 - (Juego.CRUCES_POR_NIVEL - 1 - i) * 32, y + 22, i < juego.cruces());
        }
    }

    private static void barra(Graphics2D g, int y, int alto) {
        g.setPaint(new GradientPaint(0, y, Paleta.NOCHE_CLARA, 0, y + alto, Paleta.NOCHE));
        g.fillRect(0, y, Renderizador.ANCHO, alto);
        g.setColor(Paleta.conAlfa(Paleta.CIAN, 0.6));
        g.fillRect(0, y == 0 ? alto - 2 : y, Renderizador.ANCHO, 2);
    }

    private static void tiempo(Graphics2D g, Juego juego, int y, double reloj) {
        double fraccion = Math.min(1, juego.tiempoRestante() / juego.nivel().segundos());
        boolean urgente = juego.tiempoRestante() <= Juego.SEGUNDOS_DE_AVISO;
        Color color = urgente ? Paleta.ROJO : Paleta.VERDE;
        if (urgente && reloj % 0.5 < 0.2) {
            color = Paleta.BLANCO;
        }
        g.setColor(new Color(8, 6, 20));
        g.fill(new RoundRectangle2D.Double(X_BARRA, y + 14, ANCHO_BARRA, 16, 6, 6));
        // La barra se divide en bloques, como en las recreativas
        int bloques = 20;
        g.setColor(color);
        for (int i = 0; i < Math.ceil(bloques * fraccion); i++) {
            g.fillRect(X_BARRA + 6 + i * 10, y + 17, 7, 10);
        }
        FuentePixel.escribir(g, "%02d".formatted((int) Math.ceil(juego.tiempoRestante())),
                X_BARRA + ANCHO_BARRA + 10, y + 13, 2.5, color);
    }

    private static void altavoz(Graphics2D g, int x, int y, boolean silenciado) {
        g.setColor(silenciado ? Paleta.ROJO : Paleta.GRIS);
        g.fillRect(x - 8, y - 3, 5, 6);
        g.fillPolygon(new int[] {x - 3, x + 2, x + 2, x - 3}, new int[] {y - 3, y - 8, y + 8, y + 3}, 4);
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (silenciado) {
            g.drawLine(x + 6, y - 3, x + 12, y + 3);
            g.drawLine(x + 12, y - 3, x + 6, y + 3);
        } else {
            g.drawArc(x + 1, y - 4, 7, 8, -60, 120);
            g.drawArc(x + 2, y - 7, 11, 14, -60, 120);
        }
    }

    private static void nenufar(Graphics2D g, int x, int y, boolean conseguido) {
        g.setColor(conseguido ? new Color(0x3F, 0xC3, 0x4B) : Paleta.NOCHE_CLARA);
        g.fillArc(x - 12, y - 12, 24, 24, 20, 320);
        if (conseguido) {
            DibujoRana.icono(g, x, y, 18);
        }
    }
}
