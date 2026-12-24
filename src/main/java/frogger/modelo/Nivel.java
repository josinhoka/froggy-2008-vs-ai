package frogger.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

/**
 * Configuración de un nivel. La dificultad crece en carriles (de 4 a 8),
 * velocidad, número de coches y tiempo disponible.
 */
public record Nivel(int numero, List<Carril> carriles, int segundos) {
    /** Filas entre la meta y la salida: C es un carril y '.' una acera donde descansar. */
    private static final String[] TRAZADOS = {
        ".CC..CC.",
        ".CC.CCC.",
        ".CCC.CCC",
        "CCCC.CCC",
        "CCCCCCCC",
    };
    private static final double[] VELOCIDADES = {-95, 120, -75, 140, -110, 155, -85, 130};
    private static final double AUMENTO_POR_NIVEL = 0.10;
    private static final double AUMENTO_MAXIMO = 2.0;

    public Nivel {
        carriles = List.copyOf(carriles);
    }

    public static Nivel crear(int numero, RandomGenerator azar) {
        if (numero < 1) {
            throw new IllegalArgumentException("Los niveles empiezan en 1");
        }
        String trazado = TRAZADOS[Math.min(numero, TRAZADOS.length) - 1];
        double factor = Math.min(AUMENTO_MAXIMO, 1 + AUMENTO_POR_NIVEL * (numero - 1));

        List<Carril> carriles = new ArrayList<>();
        for (int i = 0; i < trazado.length(); i++) {
            if (trazado.charAt(i) == 'C') {
                int orden = carriles.size();
                // A partir del nivel 3, la mitad de los carriles llevan tres coches
                int coches = numero >= 3 && orden % 2 == 0 ? 3 : 2;
                double velocidad = VELOCIDADES[orden] * factor;
                carriles.add(new Carril(i + 1, velocidad, coches, azar.nextDouble()));
            }
        }
        return new Nivel(numero, carriles, Math.max(20, 31 - numero));
    }

    public void actualizar(double segundos) {
        carriles.forEach(carril -> carril.actualizar(segundos));
    }

    public Optional<Carril> carrilEn(int fila) {
        return carriles.stream().filter(carril -> carril.fila() == fila).findFirst();
    }
}
