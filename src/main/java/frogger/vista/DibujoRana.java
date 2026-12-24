package frogger.vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

/** La rana vectorial, en un espacio de 40 x 40 centrado en el origen y mirando hacia arriba. */
public final class DibujoRana {
    private static final Color CLARO = new Color(0x9B, 0xF0, 0x5A);
    private static final Color PIEL = new Color(0x3F, 0xC3, 0x4B);
    private static final Color OSCURO = new Color(0x1C, 0x7A, 0x35);
    private static final Color CONTORNO = new Color(0x0D, 0x3B, 0x1E);

    private DibujoRana() {
    }

    /**
     * @param cuartos giros de 90 grados en el sentido de las agujas del reloj
     * @param salto   avance del salto, de 0 a 1; 1 si está quieta
     * @param reloj   segundos de animación, para el parpadeo
     */
    static void viva(Graphics2D original, double x, double y, int cuartos, double salto, double reloj) {
        double altura = Math.sin(Math.PI * salto);
        Graphics2D g = (Graphics2D) original.create();
        g.translate(x, y);

        g.setColor(new Color(0, 0, 0, 85));
        g.fill(new Ellipse2D.Double(-15 + altura * 4, -11 + altura * 9, 30, 27));

        g.rotate(cuartos * Math.PI / 2);
        double escala = 1 + 0.22 * altura;
        g.scale(escala, escala);
        cuerpo(g, altura, reloj % 3.5 < 0.13);
        g.dispose();
    }

    /** Rana en reposo centrada en un punto, con el lado indicado. */
    static void icono(Graphics2D original, double x, double y, double lado) {
        Graphics2D g = (Graphics2D) original.create();
        g.translate(x, y);
        g.scale(lado / 40, lado / 40);
        cuerpo(g, 0, false);
        g.dispose();
    }

    public static BufferedImage icono(int lado) {
        BufferedImage imagen = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        icono(g, lado / 2.0, lado / 2.0, lado);
        g.dispose();
        return imagen;
    }

    private static void cuerpo(Graphics2D g, double estirada, boolean parpadea) {
        for (int lado : new int[] {-1, 1}) {
            pata(g, lado * 8, 7, lado * (17 - 5 * estirada), 6 + 7 * estirada,
                    lado * (12 - 2 * estirada), 16 + 7 * estirada);
            pata(g, lado * 7, -5, lado * 14, -5 - 5 * estirada, lado * (15 - 3 * estirada), -13 - 6 * estirada);
        }

        Path2D tronco = new Path2D.Double();
        tronco.moveTo(0, -17);
        tronco.curveTo(9, -17, 12, -9, 11, 0);
        tronco.curveTo(11, 9, 7, 15, 0, 15);
        tronco.curveTo(-7, 15, -11, 9, -11, 0);
        tronco.curveTo(-12, -9, -9, -17, 0, -17);
        tronco.closePath();
        g.setPaint(new RadialGradientPaint(-3, -5, 21, new float[] {0, 0.55f, 1},
                new Color[] {CLARO, PIEL, OSCURO}));
        g.fill(tronco);
        g.setColor(CONTORNO);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(tronco);

        // Manchas del lomo
        g.setColor(new Color(0x1C, 0x7A, 0x35, 170));
        g.fill(new Ellipse2D.Double(-6, 1, 5, 4));
        g.fill(new Ellipse2D.Double(2, 4, 4, 5));
        g.fill(new Ellipse2D.Double(0, -4, 4, 3));

        for (int lado : new int[] {-1, 1}) {
            double cx = lado * 6.5;
            g.setColor(PIEL);
            g.fill(new Ellipse2D.Double(cx - 5, -19, 10, 10));
            g.setColor(CONTORNO);
            g.draw(new Ellipse2D.Double(cx - 5, -19, 10, 10));
            if (parpadea) {
                g.draw(new Line2D.Double(cx - 3, -14, cx + 3, -14));
            } else {
                g.setColor(Color.WHITE);
                g.fill(new Ellipse2D.Double(cx - 3.6, -18, 7.2, 7.4));
                g.setColor(Color.BLACK);
                g.fill(new Ellipse2D.Double(cx - 1.8, -18, 3.6, 4.6));
                g.setColor(Color.WHITE);
                g.fill(new Ellipse2D.Double(cx - 1.2, -17.4, 1.3, 1.3));
            }
        }
    }

    private static void pata(Graphics2D g, double x1, double y1, double x2, double y2, double x3, double y3) {
        Path2D trazo = new Path2D.Double();
        trazo.moveTo(x1, y1);
        trazo.lineTo(x2, y2);
        trazo.lineTo(x3, y3);
        g.setStroke(new BasicStroke(6.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(CONTORNO);
        g.draw(trazo);
        g.setStroke(new BasicStroke(4.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(PIEL);
        g.draw(trazo);
        g.setColor(CLARO);
        for (int dedo = -1; dedo <= 1; dedo++) {
            g.fill(new Ellipse2D.Double(x3 + dedo * 2.8 - 1.4, y3 + Math.signum(y3) * 1.6 - 1.4, 2.8, 2.8));
        }
    }

    static void aplastada(Graphics2D original, double x, double y) {
        Graphics2D g = (Graphics2D) original.create();
        g.translate(x, y);
        // Salpicadura irregular
        Path2D mancha = new Path2D.Double();
        for (int i = 0; i <= 22; i++) {
            double angulo = i % 22 * Math.PI / 11;
            double radio = i % 2 == 0 ? 21 + 3 * Math.sin(i * 2.4) : 13;
            double px = Math.cos(angulo) * radio;
            double py = Math.sin(angulo) * radio * 0.85;
            if (i == 0) {
                mancha.moveTo(px, py);
            } else {
                mancha.lineTo(px, py);
            }
        }
        mancha.closePath();
        g.setColor(new Color(0x1C, 0x7A, 0x35, 210));
        g.fill(mancha);
        g.setColor(PIEL);
        g.fill(new Ellipse2D.Double(-14, -11, 28, 23));
        // Huella del neumático
        g.setColor(new Color(10, 12, 16, 130));
        for (int i = -14; i < 14; i += 5) {
            g.fill(new Rectangle2D.Double(i, 1, 3, 8));
        }
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int cx : new int[] {-7, 7}) {
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(cx - 5, -13, 10, 10));
            g.setColor(CONTORNO);
            g.draw(new Line2D.Double(cx - 2.5, -10.5, cx + 2.5, -5.5));
            g.draw(new Line2D.Double(cx + 2.5, -10.5, cx - 2.5, -5.5));
        }
        g.dispose();
    }
}
