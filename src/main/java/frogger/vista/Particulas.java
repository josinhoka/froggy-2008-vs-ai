package frogger.vista;

import frogger.modelo.Evento;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

/** Explosiones, salpicaduras, confeti y sacudida de pantalla. */
final class Particulas {
    private static final Color[] EXPLOSION = {
        new Color(0x6B, 0xE0, 0x4E), new Color(0x2B, 0x9A, 0x3E), new Color(0xFF, 0xD2, 0x3F),
        new Color(0xFF, 0x7A, 0x2E), new Color(0xFF, 0xF4, 0xC8),
    };
    private static final Color[] HUMO = {
        new Color(0x9A, 0xA7, 0xB4), new Color(0x6C, 0x78, 0x86), new Color(0xD5, 0xDC, 0xE3),
    };
    private static final Color[] AGUA = {
        new Color(0x8F, 0xE3, 0xFF), new Color(0x3F, 0xB4, 0xE8), Color.WHITE,
    };
    private static final Color[] CONFETI = {
        new Color(0xFF, 0x4F, 0x8B), new Color(0xFF, 0xD2, 0x3F), new Color(0x35, 0xE0, 0xD0),
        new Color(0x7C, 0xF0, 0x5A), new Color(0xA8, 0x7B, 0xFF),
    };
    private static final double DURACION_SACUDIDA = 0.45;
    private static final double DURACION_ONDA = 0.5;

    private static final class Particula {
        double x;
        double y;
        double vx;
        double vy;
        double gravedad;
        double vida;
        double duracion;
        double tamano;
        Color color;
    }

    private final RandomGenerator azar = RandomGenerator.getDefault();
    private final List<Particula> particulas = new ArrayList<>();
    private double sacudida;
    private double onda;
    private double ondaX;
    private double ondaY;

    void alOcurrir(Evento evento) {
        switch (evento) {
            case Evento.VidaPerdida(var causa, double x, double y) when causa == Evento.Causa.ATROPELLO -> {
                lanzar(x, y, 90, 330, 260, 0.9, EXPLOSION);
                sacudida = DURACION_SACUDIDA;
                onda = DURACION_ONDA;
                ondaX = x;
                ondaY = y;
            }
            case Evento.VidaPerdida(var causa, double x, double y) -> lanzar(x, y, 40, 110, -60, 1.0, HUMO);
            case Evento.CruceCompletado(int puntos, double x, double y) -> lanzar(x, y, 45, 190, 420, 0.7, AGUA);
            case Evento.NivelSuperado(int numero, int puntos, double x, double y) ->
                    lanzar(x, y, 130, 430, 300, 2.0, CONFETI);
            case Evento.PartidaIniciada e -> particulas.clear();
            default -> { }
        }
    }

    private void lanzar(double x, double y, int cantidad, double impulso, double gravedad,
                        double duracion, Color[] colores) {
        for (int i = 0; i < cantidad; i++) {
            double angulo = azar.nextDouble(2 * Math.PI);
            double velocidad = impulso * (0.15 + 0.85 * azar.nextDouble());
            Particula p = new Particula();
            p.x = x;
            p.y = y;
            p.vx = Math.cos(angulo) * velocidad;
            p.vy = Math.sin(angulo) * velocidad;
            p.gravedad = gravedad;
            p.duracion = duracion * (0.5 + 0.5 * azar.nextDouble());
            p.vida = p.duracion;
            p.tamano = 2.5 + azar.nextDouble(5);
            p.color = colores[azar.nextInt(colores.length)];
            particulas.add(p);
        }
    }

    void actualizar(double segundos) {
        sacudida = Math.max(0, sacudida - segundos);
        onda = Math.max(0, onda - segundos);
        double rozamiento = Math.exp(-2.2 * segundos);
        for (Particula p : particulas) {
            p.vx *= rozamiento;
            p.vy = p.vy * rozamiento + p.gravedad * segundos;
            p.x += p.vx * segundos;
            p.y += p.vy * segundos;
            p.vida -= segundos;
        }
        particulas.removeIf(p -> p.vida <= 0);
    }

    void dibujar(Graphics2D g) {
        if (onda > 0) {
            double avance = 1 - onda / DURACION_ONDA;
            double radio = 12 + 75 * avance;
            g.setStroke(new BasicStroke((float) (7 * (1 - avance) + 0.5)));
            g.setColor(new Color(255, 235, 170, (int) (200 * (1 - avance))));
            g.draw(new Ellipse2D.Double(ondaX - radio, ondaY - radio, radio * 2, radio * 2));
        }
        for (Particula p : particulas) {
            double resto = p.vida / p.duracion;
            double lado = p.tamano * (0.4 + 0.6 * resto);
            int alfa = (int) (255 * Math.min(1, resto * 2));
            g.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), alfa));
            g.fill(new Ellipse2D.Double(p.x - lado / 2, p.y - lado / 2, lado, lado));
        }
    }

    double sacudidaX() {
        return Math.sin(sacudida * 95) * 7 * sacudida / DURACION_SACUDIDA;
    }

    double sacudidaY() {
        return Math.sin(sacudida * 80) * 5 * sacudida / DURACION_SACUDIDA;
    }
}
