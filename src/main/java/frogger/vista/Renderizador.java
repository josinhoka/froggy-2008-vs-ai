package frogger.vista;

import frogger.datos.TablaRecords;
import frogger.modelo.Carril;
import frogger.modelo.Casilla;
import frogger.modelo.Coche;
import frogger.modelo.Evento;
import frogger.modelo.Fase;
import frogger.modelo.Juego;
import frogger.modelo.Rana;
import frogger.modelo.Tablero;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.function.BooleanSupplier;

/** Dibuja el estado del juego sin modificarlo y mantiene los efectos visuales. */
public final class Renderizador {
    public static final int ANCHO = Tablero.ANCHO;
    public static final int ALTO = Marcador.ALTO_CABECERA + Tablero.ALTO + Marcador.ALTO_PIE;

    private static final int DISTANCIA_DE_FRENADO = 170;

    private final TablaRecords tabla;
    private final BooleanSupplier silenciado;
    private final Escenario escenario = new Escenario();
    private final Particulas particulas = new Particulas();
    private final TextosFlotantes textos = new TextosFlotantes();
    private double reloj;

    public Renderizador(TablaRecords tabla, BooleanSupplier silenciado) {
        this.tabla = tabla;
        this.silenciado = silenciado;
    }

    /** Avanza las animaciones, que no afectan a las reglas del juego. */
    public void actualizar(double segundos) {
        reloj += segundos;
        particulas.actualizar(segundos);
        textos.actualizar(segundos);
    }

    public void alOcurrir(Evento evento) {
        particulas.alOcurrir(evento);
        textos.alOcurrir(evento);
    }

    /** Dibuja en un lienzo lógico de {@link #ANCHO} x {@link #ALTO}. */
    public void dibujar(Graphics2D g, Juego juego) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        Graphics2D tablero = (Graphics2D) g.create(0, Marcador.ALTO_CABECERA, Tablero.ANCHO, Tablero.ALTO);
        dibujarTablero(tablero, juego);
        tablero.dispose();

        Marcador.dibujar(g, juego, reloj, silenciado.getAsBoolean());
        switch (juego.fase()) {
            case INICIO -> Pantallas.inicio(g, tabla, reloj);
            case PAUSA -> Pantallas.pausa(g);
            case NIVEL_SUPERADO -> Pantallas.nivelSuperado(g, juego);
            case FIN -> Pantallas.fin(g, juego, tabla, reloj);
            case JUGANDO, VIDA_PERDIDA -> { }
        }
    }

    private void dibujarTablero(Graphics2D g, Juego juego) {
        g.translate(particulas.sacudidaX(), particulas.sacudidaY());
        escenario.dibujar(g, juego.nivel(), reloj);

        Rana rana = juego.rana();
        // Aplastada queda bajo las ruedas; viva se dibuja por encima
        boolean aplastada = juego.fase() == Fase.VIDA_PERDIDA || juego.fase() == Fase.FIN;
        if (aplastada) {
            DibujoRana.aplastada(g, rana.centroX(), rana.centroY());
        }
        for (Carril carril : juego.nivel().carriles()) {
            for (Coche coche : carril.coches()) {
                boolean frena = juego.fase() == Fase.JUGANDO && tieneDelante(carril, coche, rana);
                DibujoVehiculos.dibujar(g, coche, carril, frena);
            }
        }
        if (juego.fase() != Fase.INICIO) {
            juego.relojExtra().ifPresent(casilla -> dibujarReloj(g, casilla));
            if (!aplastada) {
                DibujoRana.viva(g, rana.centroX(), rana.centroY(), rana.orientacion().ordinal(),
                        rana.avanceDelSalto(), reloj);
            }
        }
        particulas.dibujar(g);
        textos.dibujar(g);
    }

    /** Las luces de freno se encienden al ver a la rana cerca, aunque el coche no llegue a frenar. */
    private static boolean tieneDelante(Carril carril, Coche coche, Rana rana) {
        if (rana.fila() != carril.fila()) {
            return false;
        }
        double distancia = carril.haciaLaDerecha()
                ? rana.centroX() - (coche.x() + coche.tipo().largo())
                : coche.x() - rana.centroX();
        return distancia > 0 && distancia < DISTANCIA_DE_FRENADO;
    }

    /** Reloj que da tiempo extra: flota sobre su casilla para que el tráfico no lo tape. */
    private void dibujarReloj(Graphics2D original, Casilla casilla) {
        Graphics2D g = (Graphics2D) original.create();
        g.translate(casilla.centroX(), casilla.centroY() + Math.sin(reloj * 4) * 2.5);
        g.setPaint(new RadialGradientPaint(0, 0, 25, new float[] {0.3f, 1},
                new Color[] {Paleta.conAlfa(Paleta.CIAN, 0.6), Paleta.conAlfa(Paleta.CIAN, 0)}));
        g.fill(new Ellipse2D.Double(-25, -25, 50, 50));
        g.setColor(Paleta.AMARILLO);
        g.fill(new Ellipse2D.Double(-11, -15, 8, 8));
        g.fill(new Ellipse2D.Double(3, -15, 8, 8));
        g.fill(new Ellipse2D.Double(-13, -13, 26, 26));
        g.setColor(Paleta.BLANCO);
        g.fill(new Ellipse2D.Double(-10, -10, 20, 20));
        g.setColor(Paleta.NOCHE);
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(0, 0, 0, -6));
        g.draw(new Line2D.Double(0, 0, Math.cos(reloj * 5) * 7, Math.sin(reloj * 5) * 7));
        g.dispose();
    }
}
