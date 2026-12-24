package frogger.modelo;

/**
 * Un vehículo en un instante dado. En 2008 cada coche era un hilo;
 * ahora es un dato inmutable que hace avanzar su {@link Carril}.
 *
 * @param x        borde izquierdo
 * @param variante número con el que la vista elige el color
 */
public record Coche(double x, TipoVehiculo tipo, int variante) {
    /** Margen que se perdona en los bordes para que los choques parezcan justos. */
    private static final int MARGEN = 3;

    public boolean ocupa(double desde, double hasta) {
        return x + MARGEN < hasta && desde < x + tipo.largo() - MARGEN;
    }

    Coche en(double nuevaX) {
        return new Coche(nuevaX, tipo, variante);
    }
}
