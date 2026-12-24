package frogger;

import java.util.function.DoubleConsumer;
import javax.swing.Timer;

/**
 * Bucle de paso fijo sobre el hilo de Swing: la simulación avanza siempre en pasos
 * iguales, así que la velocidad no depende de la frecuencia de refresco.
 */
final class BucleJuego {
    static final double PASO = 1.0 / 120;
    /** Tras un parón largo (suspensión, depurador) no se intenta recuperar todo el tiempo. */
    private static final double RETRASO_MAXIMO = 0.1;
    private static final int MILISEGUNDOS_ENTRE_FOTOGRAMAS = 15;

    private final DoubleConsumer simular;
    private final Runnable dibujar;
    private final Timer temporizador = new Timer(MILISEGUNDOS_ENTRE_FOTOGRAMAS, e -> fotograma());
    private long anterior;
    private double pendiente;

    BucleJuego(DoubleConsumer simular, Runnable dibujar) {
        this.simular = simular;
        this.dibujar = dibujar;
    }

    void arrancar() {
        anterior = System.nanoTime();
        temporizador.start();
    }

    private void fotograma() {
        long ahora = System.nanoTime();
        pendiente += Math.min(RETRASO_MAXIMO, (ahora - anterior) / 1e9);
        anterior = ahora;
        while (pendiente >= PASO) {
            simular.accept(PASO);
            pendiente -= PASO;
        }
        dibujar.run();
    }
}
