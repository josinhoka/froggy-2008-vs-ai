package frogger.vista;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Tipografía arcade de 5 x 7 puntos definida en código, igual en todos los sistemas.
 * Cada letra son siete filas de cinco bits, escritas en hexadecimal.
 */
final class FuentePixel {
    static final int ALTO = 7;
    private static final int COLUMNAS = 5;
    private static final int AVANCE = COLUMNAS + 1;
    private static final String CON_TILDE = "ÁÉÍÓÚ";
    private static final String SIN_TILDE = "AEIOU";

    private static final Map<Character, int[]> LETRAS = new HashMap<>();

    static {
        String[] definiciones = {
            "A 0E11111F111111", "B 1E11111E11111E", "C 0E11101010110E", "D 1E11111111111E",
            "E 1F10101E10101F", "F 1F10101E101010", "G 0E11101711110F", "H 1111111F111111",
            "I 0E04040404040E", "J 0702020202120C", "K 11121418141211", "L 1010101010101F",
            "M 111B1515111111", "N 11111915131111", "O 0E11111111110E", "P 1E11111E101010",
            "Q 0E11111115120D", "R 1E11111E141211", "S 0F10100E01011E", "T 1F040404040404",
            "U 1111111111110E", "V 11111111110A04", "W 1111111515150A", "X 11110A040A1111",
            "Y 1111110A040404", "Z 1F01020408101F", "Ñ 0E001119151311",
            "0 0E11131519110E", "1 040C040404040E", "2 0E11010204081F", "3 1F02040201110E",
            "4 02060A121F0202", "5 1F101E0101110E", "6 0608101E11110E", "7 1F010204080808",
            "8 0E11110E11110E", "9 0E11110F01020C",
            "! 04040404040004", "¡ 04000404040404", "? 0E110102040004", "+ 0004041F040400",
            "- 0000001F000000", ". 00000000000C0C", ", 000000000C0408", ": 000C0C000C0C00",
            "/ 00010204081000", "· 00000004000000", "  00000000000000",
        };
        for (String definicion : definiciones) {
            int[] filas = new int[ALTO];
            for (int i = 0; i < ALTO; i++) {
                filas[i] = Integer.parseInt(definicion.substring(2 + i * 2, 4 + i * 2), 16);
            }
            LETRAS.put(definicion.charAt(0), filas);
        }
    }

    private FuentePixel() {
    }

    static boolean puedeEscribir(String texto) {
        return texto.toUpperCase(Locale.ROOT).chars()
                .allMatch(c -> LETRAS.containsKey((char) c) || CON_TILDE.indexOf(c) >= 0);
    }

    /** @param punto lado de cada punto de la letra */
    static double ancho(String texto, double punto) {
        return (texto.length() * AVANCE - 1) * punto;
    }

    static void centrado(Graphics2D g, String texto, double centroX, double y, double punto, Color color) {
        escribir(g, texto, centroX - ancho(texto, punto) / 2, y, punto, color);
    }

    static void aLaDerecha(Graphics2D g, String texto, double derecha, double y, double punto, Color color) {
        escribir(g, texto, derecha - ancho(texto, punto), y, punto, color);
    }

    /** Escribe con una sombra dura detrás. La posición es la esquina superior izquierda. */
    static void escribir(Graphics2D g, String texto, double x, double y, double punto, Color color) {
        Object suavizado = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        // Sin suavizado los puntos contiguos encajan sin rendijas a cualquier escala
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        String mayusculas = texto.toUpperCase(Locale.ROOT);
        double sombra = Math.max(1, punto * 0.6);
        trazar(g, mayusculas, x + sombra, y + sombra, punto,
                Paleta.conAlfa(new Color(8, 6, 20), color.getAlpha() / 255.0));
        trazar(g, mayusculas, x, y, punto, color);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, suavizado);
    }

    private static void trazar(Graphics2D g, String texto, double x, double y, double punto, Color color) {
        g.setColor(color);
        for (int i = 0; i < texto.length(); i++) {
            char letra = texto.charAt(i);
            double izquierda = x + i * AVANCE * punto;
            int tilde = CON_TILDE.indexOf(letra);
            if (tilde >= 0) {
                letra = SIN_TILDE.charAt(tilde);
                g.fill(new Rectangle2D.Double(izquierda + 3 * punto, y - 2.4 * punto, punto, punto));
                g.fill(new Rectangle2D.Double(izquierda + 2 * punto, y - 1.6 * punto, punto, punto));
            }
            int[] filas = LETRAS.getOrDefault(letra, LETRAS.get('?'));
            for (int fila = 0; fila < ALTO; fila++) {
                trazarFila(g, filas[fila], izquierda, y + fila * punto, punto);
            }
        }
    }

    /** Une los puntos seguidos en un solo rectángulo. */
    private static void trazarFila(Graphics2D g, int bits, double x, double y, double punto) {
        int columna = 0;
        while (columna < COLUMNAS) {
            int inicio = columna;
            while (columna < COLUMNAS && (bits >> (COLUMNAS - 1 - columna) & 1) == 1) {
                columna++;
            }
            if (columna > inicio) {
                g.fill(new Rectangle2D.Double(x + inicio * punto, y, (columna - inicio) * punto, punto));
            } else {
                columna++;
            }
        }
    }
}
