package frogger.modelo;

import java.util.ArrayList;
import java.util.List;

/** Un carril con coches que circulan en bucle, todos a la misma velocidad. */
public final class Carril {
    /** Distancia que recorre un coche desde que asoma por un lado hasta que desaparece por el otro. */
    private static final int RECORRIDO = Tablero.ANCHO + Tablero.ANCHO_COCHE;

    private final int fila;
    private final double velocidad;
    private final double[] posiciones;

    /**
     * @param velocidad  píxeles por segundo; negativa si circula hacia la izquierda
     * @param numCoches  coches repartidos a lo largo del carril
     * @param fase       desplazamiento inicial, entre 0 y 1
     */
    public Carril(int fila, double velocidad, int numCoches, double fase) {
        if (velocidad == 0 || numCoches < 1) {
            throw new IllegalArgumentException("Un carril necesita velocidad y al menos un coche");
        }
        this.fila = fila;
        this.velocidad = velocidad;
        this.posiciones = new double[numCoches];
        for (int i = 0; i < numCoches; i++) {
            posiciones[i] = normalizar(RECORRIDO * (fase + (double) i / numCoches));
        }
    }

    public void actualizar(double segundos) {
        for (int i = 0; i < posiciones.length; i++) {
            posiciones[i] = normalizar(posiciones[i] + velocidad * segundos);
        }
    }

    private static double normalizar(double posicion) {
        double resto = posicion % RECORRIDO;
        return resto < 0 ? resto + RECORRIDO : resto;
    }

    public List<Coche> coches() {
        List<Coche> coches = new ArrayList<>(posiciones.length);
        for (double posicion : posiciones) {
            coches.add(new Coche(posicion - Tablero.ANCHO_COCHE));
        }
        return coches;
    }

    public boolean hayCocheEntre(double desde, double hasta) {
        return coches().stream().anyMatch(coche -> coche.ocupa(desde, hasta));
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
