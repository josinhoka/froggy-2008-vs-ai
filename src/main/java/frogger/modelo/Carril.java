package frogger.modelo;

import java.util.List;

/** Un carril con vehículos que circulan en bucle, todos a la misma velocidad. */
public final class Carril {
    /** Espacio fuera del tablero para que ni el coche ni sus faros aparezcan de golpe. */
    private static final int MARGEN_FAROS = 80;
    private static final double INICIO = -TipoVehiculo.LARGO_MAXIMO - MARGEN_FAROS;
    /** Distancia que recorre un vehículo hasta volver al mismo punto. */
    static final double RECORRIDO = Tablero.ANCHO + MARGEN_FAROS - INICIO;

    private final int fila;
    private final double velocidad;
    private List<Coche> coches;

    /** @param velocidad píxeles por segundo; negativa si circula hacia la izquierda */
    public Carril(int fila, double velocidad, List<Coche> coches) {
        if (velocidad == 0 || coches.isEmpty()) {
            throw new IllegalArgumentException("Un carril necesita velocidad y al menos un coche");
        }
        this.fila = fila;
        this.velocidad = velocidad;
        this.coches = List.copyOf(coches);
        actualizar(0);
    }

    public final void actualizar(double segundos) {
        coches = coches.stream()
                .map(coche -> coche.en(enBucle(coche.x() + velocidad * segundos)))
                .toList();
    }

    private static double enBucle(double x) {
        double resto = (x - INICIO) % RECORRIDO;
        return INICIO + (resto < 0 ? resto + RECORRIDO : resto);
    }

    public List<Coche> coches() {
        return coches;
    }

    public boolean hayCocheEntre(double desde, double hasta) {
        return coches.stream().anyMatch(coche -> coche.ocupa(desde, hasta));
    }

    public int fila() {
        return fila;
    }

    public double velocidad() {
        return velocidad;
    }

    public boolean haciaLaDerecha() {
        return velocidad > 0;
    }
}
