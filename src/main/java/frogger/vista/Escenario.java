package frogger.vista;

import frogger.modelo.Nivel;
import frogger.modelo.Tablero;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * Carretera, aceras y estanque. Lo que no se mueve se pinta una vez por nivel en una
 * imagen a la resolución real de la pantalla; el agua se anima en cada fotograma.
 */
final class Escenario {
    private static final int FILA = Tablero.ALTO_FILA;
    private static final int ANCHO = Tablero.ANCHO;
    private static final int ORILLA = 7;

    private static final Color ASFALTO = new Color(0x30, 0x34, 0x3D);
    private static final Color PINTURA = new Color(0xE8, 0xE6, 0xDA, 205);
    private static final Color LOSA = new Color(0x7D, 0x86, 0x94);
    private static final Color HIERBA = new Color(0x2C, 0x6E, 0x3F);
    private static final Color AGUA_CLARA = new Color(0x1E, 0x7F, 0xA8);
    private static final Color AGUA_OSCURA = new Color(0x0E, 0x3F, 0x66);

    private Nivel nivelPintado;
    private double escalaPintada;
    private BufferedImage fondo;

    void dibujar(Graphics2D g, Nivel nivel, double reloj) {
        double escala = g.getTransform().getScaleX();
        if (nivelPintado != nivel || escalaPintada != escala) {
            fondo = pintar(nivel, escala);
            nivelPintado = nivel;
            escalaPintada = escala;
        }
        g.drawImage(fondo, 0, 0, ANCHO, Tablero.ALTO, null);
        estanque(g, reloj);
    }

    // Fondo fijo

    private static BufferedImage pintar(Nivel nivel, double escala) {
        BufferedImage imagen = new BufferedImage(Math.max(1, (int) Math.round(ANCHO * escala)),
                Math.max(1, (int) Math.round(Tablero.ALTO * escala)), BufferedImage.TYPE_INT_RGB);
        // Semilla fija: el mismo nivel conserva su aspecto al cambiar el tamaño de la ventana
        Random azar = new Random(nivel.numero());
        Graphics2D g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(escala, escala);

        for (int fila = 0; fila < Tablero.FILAS; fila++) {
            Graphics2D franja = (Graphics2D) g.create(0, fila * FILA, ANCHO, FILA);
            if (fila == Tablero.FILA_META) {
                agua(franja);
            } else if (esCarril(nivel, fila)) {
                asfalto(franja, azar);
            } else if (fila == Tablero.FILA_SALIDA) {
                hierba(franja, azar);
            } else {
                acera(franja, azar);
            }
            franja.dispose();
        }
        grano(imagen, azar);
        for (int fila = 1; fila < Tablero.FILAS; fila++) {
            marcasYBordillos(g, nivel, fila, azar);
        }
        g.dispose();
        return imagen;
    }

    private static boolean esCarril(Nivel nivel, int fila) {
        return nivel.carrilEn(fila).isPresent();
    }

    private static void agua(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, AGUA_OSCURA, 0, FILA, AGUA_CLARA));
        g.fillRect(0, 0, ANCHO, FILA);
    }

    private static void asfalto(Graphics2D g, Random azar) {
        g.setColor(ASFALTO);
        g.fillRect(0, 0, ANCHO, FILA);
        // Rodadas que oscurecen el paso habitual de las ruedas
        for (int y : new int[] {11, 41}) {
            g.setPaint(new GradientPaint(0, y - 6, new Color(0, 0, 0, 0), 0, y, new Color(0, 0, 0, 60), true));
            g.fillRect(0, y - 6, ANCHO, 12);
        }
        if (azar.nextInt(2) == 0) {
            parche(g, azar);
        }
        manchaDeAceite(g, azar);
        grieta(g, azar);
    }

    private static void parche(Graphics2D g, Random azar) {
        double x = azar.nextInt(ANCHO - 90);
        Shape parche = new RoundRectangle2D.Double(x, 9, 50 + azar.nextInt(40), 30, 4, 4);
        g.setColor(new Color(0x25, 0x29, 0x31));
        g.fill(parche);
        g.setColor(new Color(0x16, 0x18, 0x1E));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(parche);
    }

    private static void manchaDeAceite(Graphics2D g, Random azar) {
        float x = 30 + azar.nextInt(ANCHO - 60);
        float radio = 9 + azar.nextInt(9);
        g.setPaint(new RadialGradientPaint(x, 26, radio, new float[] {0, 1},
                new Color[] {new Color(8, 9, 14, 150), new Color(8, 9, 14, 0)}));
        g.fill(new Ellipse2D.Double(x - radio, 26 - radio, radio * 2, radio * 2));
    }

    private static void grieta(Graphics2D g, Random azar) {
        Path2D grieta = new Path2D.Double();
        double x = azar.nextInt(ANCHO);
        double y = 8;
        grieta.moveTo(x, y);
        while (y < FILA - 10) {
            x += azar.nextInt(15) - 7;
            y += 3 + azar.nextInt(6);
            grieta.lineTo(x, y);
        }
        g.setColor(new Color(0x15, 0x17, 0x1C, 190));
        g.setStroke(new BasicStroke(1.1f));
        g.draw(grieta);
    }

    private static void acera(Graphics2D g, Random azar) {
        g.setColor(LOSA);
        g.fillRect(0, 0, ANCHO, FILA);
        int lado = 27;
        for (int x = 0; x < ANCHO; x += lado) {
            for (int y = 0; y < FILA; y += FILA / 2) {
                int tono = azar.nextInt(22) - 11;
                g.setColor(new Color(LOSA.getRed() + tono, LOSA.getGreen() + tono, LOSA.getBlue() + tono));
                g.fillRect(x, y, lado, FILA / 2);
                g.setColor(new Color(255, 255, 255, 45));
                g.fillRect(x, y, lado, 1);
                g.fillRect(x, y, 1, FILA / 2);
                g.setColor(new Color(0, 0, 0, 75));
                g.fillRect(x, y + FILA / 2 - 1, lado, 1);
                g.fillRect(x + lado - 1, y, 1, FILA / 2);
            }
        }
        // Alcorques con arbustos
        for (int i = 0; i < 3; i++) {
            arbusto(g, 60 + i * 190 + azar.nextInt(50), 26, 11 + azar.nextInt(4), azar);
        }
    }

    private static void hierba(Graphics2D g, Random azar) {
        g.setPaint(new GradientPaint(0, 0, HIERBA, 0, FILA, new Color(0x1B, 0x4C, 0x2E)));
        g.fillRect(0, 0, ANCHO, FILA);
        g.setStroke(new BasicStroke(1.2f));
        for (int i = 0; i < 420; i++) {
            int x = azar.nextInt(ANCHO);
            int y = 6 + azar.nextInt(FILA - 6);
            g.setColor(azar.nextBoolean() ? new Color(0x4E, 0x9B, 0x4C, 150) : new Color(0x16, 0x42, 0x28, 150));
            g.draw(new Line2D.Double(x, y, x + azar.nextInt(5) - 2, y - 3 - azar.nextInt(4)));
        }
        Color[] petalos = {new Color(0xFF, 0x8F, 0xB8), new Color(0xFF, 0xE0, 0x66), Color.WHITE};
        for (int i = 0; i < 26; i++) {
            flor(g, azar.nextInt(ANCHO), 9 + azar.nextInt(FILA - 14), 1.5, petalos[azar.nextInt(petalos.length)]);
        }
        for (int x : new int[] {22, 118, 432, 518}) {
            arbusto(g, x, 32, 14, azar);
        }
    }

    private static void arbusto(Graphics2D g, double x, double y, double radio, Random azar) {
        g.setColor(new Color(0, 0, 0, 80));
        g.fill(new Ellipse2D.Double(x - radio + 2, y - radio + 5, radio * 2, radio * 2));
        Color[] hojas = {new Color(0x1D, 0x5B, 0x33), new Color(0x2F, 0x80, 0x44), new Color(0x55, 0xA8, 0x52)};
        for (int capa = 0; capa < hojas.length; capa++) {
            g.setColor(hojas[capa]);
            double alcance = radio * (1 - capa * 0.3);
            for (int i = 0; i < 9; i++) {
                double angulo = i * 2 * Math.PI / 9 + azar.nextDouble() * 0.5;
                double cx = x + Math.cos(angulo) * alcance * 0.6 - capa;
                double cy = y + Math.sin(angulo) * alcance * 0.6 - capa;
                double r = alcance * 0.45;
                g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
            }
        }
    }

    private static void flor(Graphics2D g, double x, double y, double petalo, Color color) {
        g.setColor(color);
        for (int i = 0; i < 5; i++) {
            double angulo = i * 2 * Math.PI / 5;
            double cx = x + Math.cos(angulo) * petalo * 1.2;
            double cy = y + Math.sin(angulo) * petalo * 1.2;
            g.fill(new Ellipse2D.Double(cx - petalo, cy - petalo, petalo * 2, petalo * 2));
        }
        g.setColor(new Color(0xF5, 0xB5, 0x2A));
        g.fill(new Ellipse2D.Double(x - petalo * 0.8, y - petalo * 0.8, petalo * 1.6, petalo * 1.6));
    }

    /** Variación de brillo píxel a píxel que da aspecto rugoso al suelo. */
    private static void grano(BufferedImage imagen, Random azar) {
        int ancho = imagen.getWidth();
        int primera = imagen.getHeight() / Tablero.FILAS;
        int[] linea = new int[ancho];
        for (int y = primera; y < imagen.getHeight(); y++) {
            imagen.getRGB(0, y, ancho, 1, linea, 0, ancho);
            for (int x = 0; x < ancho; x++) {
                int azarDelPixel = azar.nextInt(256);
                // Algún árido suelto brilla más que el resto
                int brillo = azarDelPixel < 5 ? 38 : azarDelPixel % 19 - 9;
                linea[x] = sumarBrillo(linea[x], brillo);
            }
            imagen.setRGB(0, y, ancho, 1, linea, 0, ancho);
        }
    }

    private static int sumarBrillo(int rgb, int brillo) {
        int r = Math.clamp((rgb >> 16 & 0xFF) + brillo, 0, 255);
        int v = Math.clamp((rgb >> 8 & 0xFF) + brillo, 0, 255);
        int a = Math.clamp((rgb & 0xFF) + brillo, 0, 255);
        return r << 16 | v << 8 | a;
    }

    private static void marcasYBordillos(Graphics2D g, Nivel nivel, int fila, Random azar) {
        int y = fila * FILA;
        boolean arriba = esCarril(nivel, fila - 1);
        boolean abajo = esCarril(nivel, fila);
        if (arriba && abajo) {
            for (int x = -10; x < ANCHO; x += 60) {
                pintura(g, x, y - 1.5, 34, azar);
            }
        } else if (abajo) {
            bordillo(g, y, 1);
            pintura(g, 0, y + 7, ANCHO, azar);
        } else if (arriba) {
            bordillo(g, y, -1);
            pintura(g, 0, y - 10, ANCHO, azar);
        }
    }

    /** Línea blanca con desconchones que dejan ver el asfalto. */
    private static void pintura(Graphics2D g, double x, double y, double largo, Random azar) {
        g.setColor(PINTURA);
        g.fill(new Rectangle2D.Double(x, y, largo, 3));
        g.setColor(new Color(ASFALTO.getRed(), ASFALTO.getGreen(), ASFALTO.getBlue(), 200));
        for (int i = 0; i < largo / 5; i++) {
            g.fill(new Rectangle2D.Double(x + azar.nextDouble() * largo, y + azar.nextDouble() * 3,
                    1 + azar.nextDouble() * 2, 1));
        }
    }

    /**
     * Bordillo de piedra elevado sobre la calzada.
     *
     * @param sentido 1 si la calzada queda debajo; -1 si queda encima
     */
    private static void bordillo(Graphics2D g, int y, int sentido) {
        // Sombra sobre el asfalto
        g.setPaint(new GradientPaint(0, y, new Color(0, 0, 0, 150), 0, y + 7 * sentido, new Color(0, 0, 0, 0)));
        g.fillRect(0, sentido > 0 ? y : y - 7, ANCHO, 7);
        int arriba = sentido > 0 ? y - 6 : y;
        g.setPaint(new GradientPaint(0, arriba, new Color(0xD2, 0xD6, 0xDC), 0, arriba + 6,
                new Color(0x86, 0x8D, 0x99)));
        g.fillRect(0, arriba, ANCHO, 6);
        g.setColor(new Color(255, 255, 255, 150));
        g.fillRect(0, arriba, ANCHO, 1);
        g.setColor(new Color(0, 0, 0, 90));
        for (int x = 0; x < ANCHO; x += 36) {
            g.fillRect(x, arriba, 1, 6);
        }
    }

    // Estanque animado

    private static void estanque(Graphics2D g, double reloj) {
        g.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 26; i++) {
            double x = (i * 83 + reloj * (6 + i % 4 * 3)) % (ANCHO + 40) - 20;
            double y = 5 + i * 17 % (FILA - 14);
            int alfa = 45 + (int) (40 * Math.sin(reloj * 2 + i));
            g.setColor(new Color(190, 235, 255, alfa));
            g.draw(new QuadCurve2D.Double(x, y, x + 7, y - 3, x + 14, y));
        }
        for (int columna = 0; columna < Tablero.COLUMNAS; columna++) {
            nenufar(g, columna, reloj);
        }
        orilla(g, reloj);
    }

    private static void nenufar(Graphics2D original, int columna, double reloj) {
        double fase = reloj * 1.4 + columna * 1.7;
        double x = (columna + 0.5) * Tablero.ANCHO_COLUMNA + Math.sin(fase) * 1.6;
        double y = 23 + Math.cos(fase * 0.8) * 1.5;
        double radio = 20 + columna % 3;

        double onda = (reloj * 0.45 + columna * 0.37) % 1;
        original.setColor(new Color(200, 240, 255, (int) (75 * (1 - onda))));
        double r = radio + 7 * onda;
        original.draw(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));

        Graphics2D g = (Graphics2D) original.create();
        g.translate(x, y);
        g.rotate(columna * 2.3 + Math.sin(fase * 0.6) * 0.09);
        g.setColor(new Color(0, 20, 40, 90));
        g.fill(new Arc2D.Double(-radio + 2, -radio + 3, radio * 2, radio * 2, 20, 322, Arc2D.PIE));
        g.setPaint(new RadialGradientPaint(-4, -4, (float) radio + 4, new float[] {0, 1},
                new Color[] {new Color(0x6F, 0xCB, 0x62), new Color(0x1F, 0x7D, 0x45)}));
        g.fill(new Arc2D.Double(-radio, -radio, radio * 2, radio * 2, 20, 322, Arc2D.PIE));
        g.setColor(new Color(0xB5, 0xEE, 0x9A, 90));
        for (int i = 1; i < 9; i++) {
            double angulo = -Math.toRadians(20 + i * 322 / 9.0);
            g.draw(new Line2D.Double(0, 0, Math.cos(angulo) * radio * 0.85, Math.sin(angulo) * radio * 0.85));
        }
        if (columna % 3 == 1) {
            flor(g, radio * 0.45, radio * 0.45, 3.4, new Color(0xFF, 0xA3, 0xC7));
        }
        g.dispose();
    }

    /** Ribera de tierra y hierba, con juncos que se mecen. */
    private static void orilla(Graphics2D g, double reloj) {
        g.setColor(new Color(0x5A, 0x43, 0x2C));
        g.fillRect(0, FILA - ORILLA, ANCHO, ORILLA);
        g.setColor(HIERBA);
        g.fillRect(0, FILA - ORILLA + 3, ANCHO, ORILLA - 3);
        for (int i = 0; i < 44; i++) {
            double x = i * 12.6 + i * 7 % 5;
            double alto = 7 + i * 5 % 8;
            double viento = Math.sin(reloj * 1.8 + x * 0.03) * 2.6;
            g.setColor(i % 2 == 0 ? new Color(0x4F, 0xA3, 0x4B) : new Color(0x35, 0x84, 0x42));
            g.draw(new QuadCurve2D.Double(x, FILA, x, FILA - alto * 0.6, x + viento, FILA - alto));
            if (i % 11 == 3) {
                g.setColor(new Color(0x7A, 0x4A, 0x26));
                g.fill(new RoundRectangle2D.Double(x + viento - 1.6, FILA - alto - 8, 3.2, 9, 3, 3));
            }
        }
    }
}
