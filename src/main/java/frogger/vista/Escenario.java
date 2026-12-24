package frogger.vista;

import frogger.modelo.Nivel;
import frogger.modelo.Tablero;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/** Compone el fondo de cada nivel con recortes de la carretera original. */
final class Escenario {
    /** Primera línea de cada recorte dentro de carretera.gif. */
    private static final int ACERA = 305;
    private static final int[] CARRILES_CON_LINEA = {67, 127, 189};
    private static final int CARRIL_SIN_LINEA = 245;

    private static final Color BORDILLO = new Color(0xD4, 0x10, 0x18);
    private static final Color CESPED_META = new Color(60, 170, 70, 110);

    private Escenario() {
    }

    static BufferedImage componer(Nivel nivel, BufferedImage carretera) {
        BufferedImage fondo = new BufferedImage(Tablero.ANCHO, Tablero.ALTO, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = fondo.createGraphics();
        for (int fila = 0; fila < Tablero.FILAS; fila++) {
            copiarFila(g, carretera, recorte(nivel, fila), fila);
        }
        g.setColor(CESPED_META);
        g.fillRect(0, 0, Tablero.ANCHO, Tablero.ALTO_FILA);

        g.setColor(BORDILLO);
        for (int fila = 1; fila < Tablero.FILAS; fila++) {
            if (esCarril(nivel, fila) != esCarril(nivel, fila - 1)) {
                g.fillRect(0, fila * Tablero.ALTO_FILA - 2, Tablero.ANCHO, 4);
            }
        }
        g.dispose();
        return fondo;
    }

    private static int recorte(Nivel nivel, int fila) {
        if (!esCarril(nivel, fila)) {
            return ACERA;
        }
        return esCarril(nivel, fila + 1)
                ? CARRILES_CON_LINEA[fila % CARRILES_CON_LINEA.length]
                : CARRIL_SIN_LINEA;
    }

    private static boolean esCarril(Nivel nivel, int fila) {
        return nivel.carrilEn(fila).isPresent();
    }

    private static void copiarFila(Graphics2D g, BufferedImage carretera, int origen, int fila) {
        int y = fila * Tablero.ALTO_FILA;
        g.drawImage(carretera,
                0, y, Tablero.ANCHO, y + Tablero.ALTO_FILA,
                0, origen, carretera.getWidth(), origen + Tablero.ALTO_FILA, null);
    }
}
