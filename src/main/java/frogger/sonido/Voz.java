package frogger.sonido;

import java.util.List;
import java.util.random.RandomGenerator;

/** Genera, muestra a muestra, una secuencia de notas. */
final class Voz {
    /** Subida y bajada breves de volumen para que las notas no chasqueen. */
    private static final double RAMPA = 0.003;

    private final List<Nota> notas;
    private final double tono;
    private final RandomGenerator azar;
    private int actual;
    private double tiempo;
    private double fase;
    private double ruido;

    /** @param tono factor que multiplica todas las frecuencias */
    Voz(List<Nota> notas, double tono, RandomGenerator azar) {
        this.notas = notas;
        this.tono = tono;
        this.azar = azar;
    }

    boolean terminada() {
        return actual >= notas.size();
    }

    double siguiente() {
        if (terminada()) {
            return 0;
        }
        Nota nota = notas.get(actual);
        double avance = tiempo / nota.segundos();
        double hercios = nota.desde() * Math.pow(nota.hasta() / nota.desde(), avance) * tono;
        double rampa = Math.min(1, Math.min(tiempo, nota.segundos() - tiempo) / RAMPA);
        double muestra = nota.onda().muestra(fase, ruido) * nota.volumen() * rampa * (1 - 0.7 * avance);

        fase += hercios / Mezclador.FRECUENCIA;
        if (fase >= 1) {
            fase -= Math.floor(fase);
            ruido = azar.nextDouble(-1, 1);
        }
        tiempo += 1.0 / Mezclador.FRECUENCIA;
        if (tiempo >= nota.segundos()) {
            actual++;
            tiempo = 0;
        }
        return muestra;
    }
}
