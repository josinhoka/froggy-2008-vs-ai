package frogger.vista;

import frogger.modelo.Carril;
import frogger.modelo.Coche;
import frogger.modelo.Tablero;
import frogger.modelo.TipoVehiculo;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Vehículos vistos desde arriba. Se dibujan mirando a la derecha, en un espacio
 * de {@code largo x ALTO}, y se reflejan si circulan hacia la izquierda.
 */
final class DibujoVehiculos {
    private static final int ALTO = 36;
    private static final int ALCANCE_FAROS = 72;

    private static final Color[] PINTURAS = {
        new Color(0xE2, 0x3B, 0x4E), new Color(0x2F, 0x80, 0xED), new Color(0x8E, 0x5B, 0xE8),
        new Color(0xF2, 0x7A, 0x2E), new Color(0x1F, 0xB5, 0xA3), new Color(0xD9, 0xDF, 0xE6),
    };
    private static final Color PINTURA_TAXI = new Color(0xFF, 0xC8, 0x1E);
    private static final Color CRISTAL_CLARO = new Color(0x6F, 0xA8, 0xC9);
    private static final Color CRISTAL_OSCURO = new Color(0x14, 0x24, 0x36);
    private static final Color SOMBRA = new Color(0, 0, 0, 95);
    private static final Color GOMA = new Color(0x0B, 0x0C, 0x10);
    private static final Color CROMO = new Color(0xB8, 0xC2, 0xCC);
    private static final Color FARO = new Color(0xFF, 0xF8, 0xD8);
    private static final Color PILOTO = new Color(0x9C, 0x14, 0x1C);
    private static final Color FRENO = new Color(0xFF, 0x3A, 0x30);

    private DibujoVehiculos() {
    }

    static void dibujar(Graphics2D original, Coche coche, Carril carril, boolean frena) {
        int largo = coche.tipo().largo();
        if (coche.x() > Tablero.ANCHO + ALCANCE_FAROS || coche.x() + largo < -ALCANCE_FAROS) {
            return;
        }
        Graphics2D g = (Graphics2D) original.create();
        g.translate(coche.x(), carril.fila() * Tablero.ALTO_FILA + (Tablero.ALTO_FILA - ALTO) / 2.0);
        if (!carril.haciaLaDerecha()) {
            g.translate(largo, 0);
            g.scale(-1, 1);
        }
        haces(g, largo);
        switch (coche.tipo()) {
            case DEPORTIVO -> deportivo(g, largo, pintura(coche));
            case BERLINA -> berlina(g, largo, pintura(coche));
            case TAXI -> taxi(g, largo);
            case CAMION -> camion(g, largo, pintura(coche));
        }
        luces(g, largo, frena, coche.tipo() == TipoVehiculo.CAMION);
        g.dispose();
    }

    private static Color pintura(Coche coche) {
        return PINTURAS[coche.variante() % PINTURAS.length];
    }

    // Modelos

    private static void deportivo(Graphics2D g, int largo, Color color) {
        ruedas(g, 9, largo - 21);
        Path2D carroceria = new Path2D.Double();
        carroceria.moveTo(5, 2);
        carroceria.curveTo(22, 5, 30, 1, 44, 2);
        carroceria.curveTo(58, 3, largo, 9, largo, 18);
        carroceria.curveTo(largo, 27, 58, 33, 44, 34);
        carroceria.curveTo(30, 35, 22, 31, 5, 34);
        carroceria.quadTo(1, 18, 5, 2);
        carroceria.closePath();
        chapa(g, carroceria, color);

        // Franjas de competición
        g.setColor(new Color(255, 255, 255, 190));
        g.fill(new Rectangle2D.Double(3, 14, largo - 6, 2.5));
        g.fill(new Rectangle2D.Double(3, 19.5, largo - 6, 2.5));

        parabrisas(g, 38, 47, 7);
        techo(g, 22, 18, color);
        luneta(g, 17, 22, 8);
        // Alerón
        g.setColor(color.darker().darker());
        g.fill(new RoundRectangle2D.Double(0, 1, 5, 34, 3, 3));
        g.setColor(new Color(255, 255, 255, 70));
        g.fill(new Rectangle2D.Double(1, 3, 1.2, 30));
    }

    private static void berlina(Graphics2D g, int largo, Color color) {
        ruedas(g, 9, largo - 22);
        chapa(g, new RoundRectangle2D.Double(0, 2, largo, 32, 17, 20), color);
        // Uniones del capó y del maletero
        g.setColor(new Color(0, 0, 0, 60));
        g.setStroke(new BasicStroke(1));
        g.draw(new RoundRectangle2D.Double(largo - 17, 7, 13, 22, 8, 8));
        g.draw(new RoundRectangle2D.Double(4, 7, 8, 22, 6, 6));
        parabrisas(g, 44, 52, 6);
        techo(g, 22, 23, color);
        luneta(g, 15, 21, 7);
        ventanillas(g, 23, 43);
    }

    private static void taxi(Graphics2D g, int largo) {
        berlina(g, largo, PINTURA_TAXI);
        // Damero en ambos costados
        for (int i = 0; i < 14; i++) {
            g.setColor(i % 2 == 0 ? GOMA : Color.WHITE);
            g.fill(new Rectangle2D.Double(17 + i * 2.6, 2.6, 2.6, 2));
            g.fill(new Rectangle2D.Double(17 + i * 2.6, 31.4, 2.6, 2));
        }
        // Cartel luminoso del techo
        g.setPaint(new RadialGradientPaint(33, 18, 15, new float[] {0, 1},
                new Color[] {new Color(255, 240, 170, 150), new Color(255, 240, 170, 0)}));
        g.fill(new Ellipse2D.Double(18, 3, 30, 30));
        g.setColor(new Color(0x24, 0x24, 0x2A));
        g.fill(new RoundRectangle2D.Double(29, 9, 9, 18, 3, 3));
        g.setColor(FARO);
        g.fill(new RoundRectangle2D.Double(30, 10, 7, 16, 2, 2));
        g.setColor(GOMA);
        for (int i = 0; i < 4; i++) {
            g.fill(new Rectangle2D.Double(32.5, 11.5 + i * 3.6, 2, 2.2));
        }
    }

    private static void camion(Graphics2D g, int largo, Color color) {
        int cabina = largo - 32;
        ruedas(g, 8, 24, cabina + 8);
        // Enganche entre remolque y cabina
        g.setColor(new Color(0x2A, 0x2E, 0x36));
        g.fill(new Rectangle2D.Double(cabina - 8, 11, 14, 14));

        Color lona = new Color(0xE6, 0xEA, 0xEE);
        chapa(g, new RoundRectangle2D.Double(0, 0, cabina - 4, 36, 4, 4), lona);
        g.setColor(new Color(0, 0, 0, 38));
        g.setStroke(new BasicStroke(1));
        for (int x = 9; x < cabina - 8; x += 9) {
            g.drawLine(x, 2, x, 34);
        }
        g.setColor(color);
        g.fill(new Rectangle2D.Double(2, 13, cabina - 8, 10));
        g.setColor(new Color(255, 255, 255, 110));
        g.fill(new Rectangle2D.Double(2, 13, cabina - 8, 2));

        chapa(g, new RoundRectangle2D.Double(cabina, 2, 32, 32, 12, 12), color);
        parabrisas(g, largo - 13, largo - 6, 5);
        techo(g, cabina + 4, 14, color);
        // Escapes cromados
        g.setColor(CROMO);
        g.fill(new Ellipse2D.Double(cabina + 1, 4, 4, 4));
        g.fill(new Ellipse2D.Double(cabina + 1, 28, 4, 4));
        // Luces de gálibo
        g.setColor(new Color(0xFF, 0xA9, 0x2E));
        for (int i = 0; i < 3; i++) {
            g.fill(new Ellipse2D.Double(cabina + 15, 11 + i * 6, 2.4, 2.4));
        }
    }

    // Piezas comunes

    private static void ruedas(Graphics2D g, int... posiciones) {
        for (int x : posiciones) {
            for (double y : new double[] {-1, 30}) {
                g.setColor(GOMA);
                g.fill(new RoundRectangle2D.Double(x, y, 13, 7, 4, 4));
                g.setColor(new Color(0x4A, 0x50, 0x5A));
                for (int i = 2; i < 12; i += 3) {
                    g.fill(new Rectangle2D.Double(x + i, y, 1, 7));
                }
            }
        }
    }

    /** Carrocería con sombra en el suelo, volumen y contorno. */
    private static void chapa(Graphics2D g, Shape forma, Color color) {
        g.translate(2, 4);
        g.setColor(SOMBRA);
        g.fill(forma);
        g.translate(-2, -4);
        g.setPaint(new LinearGradientPaint(0, 0, 0, ALTO, new float[] {0, 0.3f, 0.65f, 1},
                new Color[] {color, aclarar(color, 0.35), color, mezclar(color, Color.BLACK, 0.45)}));
        g.fill(forma);
        g.setColor(mezclar(color, Color.BLACK, 0.6));
        g.setStroke(new BasicStroke(1));
        g.draw(forma);
    }

    private static void parabrisas(Graphics2D g, double atras, double delante, double margen) {
        Path2D cristal = new Path2D.Double();
        cristal.moveTo(atras, margen + 2);
        cristal.quadTo(delante - 1, margen - 1, delante, margen + 1);
        cristal.quadTo(delante + 3, ALTO / 2.0, delante, ALTO - margen - 1);
        cristal.quadTo(delante - 1, ALTO - margen + 1, atras, ALTO - margen - 2);
        cristal.quadTo(atras + 3, ALTO / 2.0, atras, margen + 2);
        cristal.closePath();
        g.setPaint(new GradientPaint(0, 6, CRISTAL_CLARO, 0, 26, CRISTAL_OSCURO));
        g.fill(cristal);
        // Reflejo
        g.setColor(new Color(255, 255, 255, 120));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new Line2D.Double(atras + 4, margen + 4, delante - 1, margen + 9));
    }

    private static void techo(Graphics2D g, double x, double ancho, Color color) {
        g.setPaint(new GradientPaint(0, 7, aclarar(color, 0.5), 0, 29, color));
        g.fill(new RoundRectangle2D.Double(x, 8, ancho, 20, 7, 7));
    }

    private static void luneta(Graphics2D g, double atras, double delante, double margen) {
        g.setColor(CRISTAL_OSCURO);
        g.fill(new RoundRectangle2D.Double(atras, margen + 1, delante - atras, ALTO - 2 * margen - 2, 4, 6));
    }

    private static void ventanillas(Graphics2D g, double desde, double hasta) {
        g.setColor(CRISTAL_OSCURO);
        double mitad = (desde + hasta) / 2;
        for (double y : new double[] {5.2, 28.6}) {
            g.fill(new RoundRectangle2D.Double(desde, y, mitad - desde - 1, 2.4, 2, 2));
            g.fill(new RoundRectangle2D.Double(mitad + 1, y, hasta - mitad - 1, 2.4, 2, 2));
        }
    }

    private static void haces(Graphics2D g, int largo) {
        g.setPaint(new GradientPaint(largo - 4, 0, new Color(255, 240, 180, 105),
                largo + ALCANCE_FAROS, 0, new Color(255, 240, 180, 0)));
        for (double y : new double[] {8, 28}) {
            Path2D haz = new Path2D.Double();
            haz.moveTo(largo - 5, y - 2);
            haz.lineTo(largo + ALCANCE_FAROS, y - 13);
            haz.lineTo(largo + ALCANCE_FAROS, y + 13);
            haz.lineTo(largo - 5, y + 2);
            haz.closePath();
            g.fill(haz);
        }
    }

    private static void luces(Graphics2D g, int largo, boolean frena, boolean camion) {
        double delante = camion ? largo - 3 : largo - 6;
        for (double y : new double[] {6, 25}) {
            g.setColor(FARO);
            g.fill(new Ellipse2D.Double(delante, y, 4, 5));
            if (frena) {
                g.setPaint(new RadialGradientPaint(1, (float) y + 2.5f, 13, new float[] {0, 1},
                        new Color[] {new Color(255, 50, 40, 210), new Color(255, 50, 40, 0)}));
                g.fill(new Ellipse2D.Double(-12, y - 10.5, 26, 26));
            }
            g.setColor(frena ? FRENO : PILOTO);
            g.fill(new RoundRectangle2D.Double(0, y - 1, 3, 7, 2, 2));
        }
    }

    private static Color aclarar(Color color, double cantidad) {
        return mezclar(color, Color.WHITE, cantidad);
    }

    private static Color mezclar(Color a, Color b, double peso) {
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * peso),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * peso),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * peso));
    }
}
