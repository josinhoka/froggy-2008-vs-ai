package frogger.sonido;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

/** Suma las voces activas en muestras de 16 bits. No es seguro entre hilos. */
final class Mezclador {
    static final int FRECUENCIA = 44_100;
    private static final double VOLUMEN = 0.45;

    private final RandomGenerator azar = RandomGenerator.getDefault();
    private final List<Voz> voces = new ArrayList<>();

    void anadir(Efecto efecto, double tono) {
        efecto.pistas().forEach(pista -> voces.add(new Voz(pista, tono, azar)));
    }

    void callar() {
        voces.clear();
    }

    boolean enSilencio() {
        return voces.isEmpty();
    }

    /** Rellena el bloque en formato PCM con signo, de 16 bits y little-endian. */
    void mezclar(byte[] bloque) {
        for (int i = 0; i + 1 < bloque.length; i += 2) {
            double suma = 0;
            for (Voz voz : voces) {
                suma += voz.siguiente();
            }
            // tanh comprime los picos en lugar de recortarlos
            int muestra = (int) (Math.tanh(suma * VOLUMEN) * Short.MAX_VALUE);
            bloque[i] = (byte) muestra;
            bloque[i + 1] = (byte) (muestra >> 8);
        }
        voces.removeIf(Voz::terminada);
    }
}
