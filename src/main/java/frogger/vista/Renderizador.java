package frogger.vista;

import frogger.modelo.Carril;
import frogger.modelo.Coche;
import frogger.modelo.Evento;
import frogger.modelo.Fase;
import frogger.modelo.Juego;
import frogger.modelo.Rana;
import frogger.modelo.Tablero;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** Dibuja el estado del juego sin modificarlo. */
public final class Renderizador {
    static final int ALTO_MARCADOR = 56;
    static final int ALTO_PIE = 44;
    public static final int ANCHO = Tablero.ANCHO;
    public static final int ALTO = ALTO_MARCADOR + Tablero.ALTO + ALTO_PIE;

    private static final int DISTANCIA_DE_FRENADO = 170;
    private static final int MARGEN = 18;
    private static final Color PANEL = new Color(0x15, 0x1B, 0x23);
    private static final Color TEXTO = new Color(0xF2, 0xF5, 0xF7);
    private static final Color TEXTO_SUAVE = new Color(0x9A, 0xA7, 0xB4);
    private static final Color VERDE = new Color(0x3F, 0xC3, 0x55);
    private static final Color ROJO = new Color(0xF0, 0x4B, 0x45);
    private static final Color AMARILLO = new Color(0xF5, 0xD5, 0x47);
    private static final Color VELO = new Color(10, 14, 20, 190);
    private static final Font ETIQUETA = new Font(Font.SANS_SERIF, Font.BOLD, 11);
    private static final Font CIFRA = new Font(Font.SANS_SERIF, Font.BOLD, 22);
    private static final Font NORMAL = new Font(Font.SANS_SERIF, Font.PLAIN, 16);
    private static final Font DESTACADO = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    private static final Font TITULO = new Font(Font.SANS_SERIF, Font.BOLD, 64);

    private final Sprites sprites;
    private final Escenario escenario = new Escenario();
    private final Particulas particulas = new Particulas();
    private double reloj;

    public Renderizador(Sprites sprites) {
        this.sprites = sprites;
    }

    /** Dibuja en un lienzo lógico de {@link #ANCHO} x {@link #ALTO}. */
    public void dibujar(Graphics2D g, Juego juego) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        Graphics2D tablero = (Graphics2D) g.create(0, ALTO_MARCADOR, Tablero.ANCHO, Tablero.ALTO);
        dibujarTablero(tablero, juego);
        tablero.dispose();

        dibujarMarcador(g, juego);
        dibujarPie(g, juego);
        switch (juego.fase()) {
            case INICIO -> dibujarInicio(g);
            case PAUSA -> dibujarPausa(g);
            case NIVEL_SUPERADO -> dibujarNivelSuperado(g, juego);
            case FIN -> dibujarFin(g, juego);
            case JUGANDO, VIDA_PERDIDA -> { }
        }
    }

    /** Avanza las animaciones, que no afectan a las reglas del juego. */
    public void actualizar(double segundos) {
        reloj += segundos;
        particulas.actualizar(segundos);
    }

    public void alOcurrir(Evento evento) {
        particulas.alOcurrir(evento);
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
        if (!aplastada && juego.fase() != Fase.INICIO) {
            DibujoRana.viva(g, rana.centroX(), rana.centroY(), rana.orientacion().ordinal(),
                    rana.avanceDelSalto(), reloj);
        }
        particulas.dibujar(g);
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

    // Marcador y pie

    private void dibujarMarcador(Graphics2D g, Juego juego) {
        g.setColor(PANEL);
        g.fillRect(0, 0, ANCHO, ALTO_MARCADOR);
        dato(g, "PUNTOS", juego.puntos(), 0);
        dato(g, "NIVEL", juego.nivel().numero(), 0.5);
        dato(g, "RÉCORD", juego.record(), 1);
    }

    /** @param alineacion 0 a la izquierda, 0.5 centrado, 1 a la derecha */
    private static void dato(Graphics2D g, String etiqueta, int valor, double alineacion) {
        texto(g, ETIQUETA, TEXTO_SUAVE, etiqueta, alineacion, 20);
        texto(g, CIFRA, TEXTO, Integer.toString(valor), alineacion, 44);
    }

    private void dibujarPie(Graphics2D g, Juego juego) {
        int y = ALTO - ALTO_PIE;
        g.setColor(PANEL);
        g.fillRect(0, y, ANCHO, ALTO_PIE);

        for (int i = 0; i < juego.vidas(); i++) {
            DibujoRana.icono(g, MARGEN + 12 + i * 28, y + 22, 24);
        }

        int xBarra = 130;
        int anchoBarra = 230;
        double fraccion = juego.tiempoRestante() / juego.nivel().segundos();
        boolean urgente = juego.tiempoRestante() <= Juego.SEGUNDOS_DE_AVISO;
        g.setColor(new Color(0x2C, 0x36, 0x42));
        g.fillRoundRect(xBarra, y + 17, anchoBarra, 10, 10, 10);
        g.setColor(urgente ? ROJO : VERDE);
        g.fillRoundRect(xBarra, y + 17, (int) Math.round(anchoBarra * fraccion), 10, 10, 10);
        g.setFont(NORMAL);
        g.setColor(urgente ? ROJO : TEXTO);
        g.drawString((int) Math.ceil(juego.tiempoRestante()) + " s", xBarra + anchoBarra + 10, y + 28);

        texto(g, NORMAL, TEXTO, "Cruces " + juego.cruces() + "/" + Juego.CRUCES_POR_NIVEL, 1, y + 28);
    }

    // Pantallas superpuestas

    private void dibujarInicio(Graphics2D g) {
        velo(g);
        DibujoRana.icono(g, ANCHO / 2.0, 160, 100);
        centrado(g, TITULO, VERDE, "FROGGY", 280);
        centrado(g, DESTACADO, AMARILLO, "Pulsa ENTER para jugar", 340);
        centrado(g, NORMAL, TEXTO, "Cruza la carretera " + Juego.CRUCES_POR_NIVEL + " veces para subir de nivel", 390);
        centrado(g, NORMAL, TEXTO_SUAVE, "Flechas o WASD: saltar", 440);
        centrado(g, NORMAL, TEXTO_SUAVE, "P o Esc: pausa  ·  M: silenciar", 466);
    }

    private void dibujarPausa(Graphics2D g) {
        velo(g);
        centrado(g, TITULO, TEXTO, "PAUSA", 290);
        centrado(g, DESTACADO, AMARILLO, "Pulsa ENTER para continuar", 350);
        centrado(g, NORMAL, TEXTO_SUAVE, "Q: volver al inicio", 390);
    }

    private void dibujarNivelSuperado(Graphics2D g, Juego juego) {
        velo(g);
        cartel(g, sprites.ganar());
        centrado(g, DESTACADO, AMARILLO, "Nivel " + juego.nivel().numero() + " superado", 410);
        centrado(g, NORMAL, TEXTO, "Prepárate para el nivel " + (juego.nivel().numero() + 1), 442);
    }

    private void dibujarFin(Graphics2D g, Juego juego) {
        velo(g);
        cartel(g, sprites.gameOver());
        centrado(g, DESTACADO, TEXTO, juego.puntos() + " puntos", 410);
        if (juego.esNuevoRecord()) {
            centrado(g, DESTACADO, AMARILLO, "¡Nuevo récord!", 442);
        }
        centrado(g, NORMAL, TEXTO, "ENTER: jugar otra vez  ·  Q: volver al inicio", 482);
    }

    private static void velo(Graphics2D g) {
        g.setColor(VELO);
        g.fillRect(0, ALTO_MARCADOR, ANCHO, Tablero.ALTO);
    }

    /** Los carteles de 2008 tienen texto negro, así que van sobre una tarjeta blanca. */
    private static void cartel(Graphics2D g, BufferedImage imagen) {
        int x = (ANCHO - imagen.getWidth()) / 2;
        int y = 180;
        g.setColor(Color.WHITE);
        g.fillRoundRect(x - 14, y - 10, imagen.getWidth() + 28, imagen.getHeight() + 20, 20, 20);
        g.drawImage(imagen, x, y, null);
    }

    private static void centrado(Graphics2D g, Font fuente, Color color, String texto, int y) {
        texto(g, fuente, color, texto, 0.5, y);
    }

    private static void texto(Graphics2D g, Font fuente, Color color, String texto, double alineacion, int y) {
        g.setFont(fuente);
        g.setColor(color);
        int libre = ANCHO - 2 * MARGEN - g.getFontMetrics().stringWidth(texto);
        g.drawString(texto, MARGEN + (int) (libre * alineacion), y);
    }
}
