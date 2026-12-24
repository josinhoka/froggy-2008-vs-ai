package frogger.vista;

import java.awt.Color;

/** Colores comunes de la interfaz. */
final class Paleta {
    static final Color NOCHE = new Color(0x12, 0x10, 0x24);
    static final Color NOCHE_CLARA = new Color(0x26, 0x20, 0x48);
    static final Color BLANCO = new Color(0xF4, 0xF1, 0xFF);
    static final Color GRIS = new Color(0xA2, 0x9C, 0xC4);
    static final Color VERDE = new Color(0x7C, 0xF0, 0x5A);
    static final Color AMARILLO = new Color(0xFF, 0xD2, 0x3F);
    static final Color CIAN = new Color(0x35, 0xE0, 0xD0);
    static final Color MAGENTA = new Color(0xFF, 0x5F, 0xA2);
    static final Color ROJO = new Color(0xFF, 0x55, 0x4D);

    private Paleta() {
    }

    static Color conAlfa(Color color, double alfa) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                (int) (color.getAlpha() * Math.clamp(alfa, 0, 1)));
    }
}
