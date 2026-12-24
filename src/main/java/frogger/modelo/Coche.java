package frogger.modelo;

/**
 * Posición de un coche en un instante dado. En 2008 cada coche era un hilo;
 * ahora es un dato inmutable que calcula su {@link Carril}.
 *
 * @param x borde izquierdo del coche
 */
public record Coche(double x) {
    /** Margen que se perdona en los bordes del sprite para que los choques parezcan justos. */
    private static final int MARGEN = 3;

    public boolean ocupa(double desde, double hasta) {
        return x + MARGEN < hasta && desde < x + Tablero.ANCHO_COCHE - MARGEN;
    }
}
