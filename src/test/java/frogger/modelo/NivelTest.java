package frogger.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class NivelTest {
    private static final double PASO = 1.0 / 120;

    @Test
    void cadaNivelEsMasDificilQueElAnterior() {
        for (int n = 1; n < 5; n++) {
            Nivel actual = Nivel.crear(n, new Random(1));
            Nivel siguiente = Nivel.crear(n + 1, new Random(1));
            assertEquals(actual.carriles().size() + 1, siguiente.carriles().size());
            assertTrue(velocidadMaxima(siguiente) > velocidadMaxima(actual));
            assertTrue(siguiente.segundos() < actual.segundos());
        }
    }

    @Test
    void laDificultadTieneUnTope() {
        assertEquals(velocidadMaxima(Nivel.crear(30, new Random(1))),
                velocidadMaxima(Nivel.crear(60, new Random(1))));
        assertEquals(20, Nivel.crear(60, new Random(1)).segundos());
    }

    @Test
    void losCochesReaparecenPorElOtroLado() {
        Carril carril = new Carril(1, 100, List.of(new Coche(30, TipoVehiculo.TAXI, 0)));
        double inicial = carril.coches().getFirst().x();
        double vuelta = Carril.RECORRIDO / 100.0;
        carril.actualizar(vuelta * 1.5);
        carril.actualizar(vuelta * 0.5 + 0.1);
        assertEquals(inicial + 10, carril.coches().getFirst().x(), 1e-6);
    }

    /** Busca, instante a instante, a qué filas puede llegar viva la rana sin moverse de columna. */
    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 8, 11, 20, 50})
    void todosLosNivelesSePuedenSuperar(int numero) {
        for (int semilla = 0; semilla < 25; semilla++) {
            assertTrue(sePuedeCruzar(Nivel.crear(numero, new Random(semilla))),
                    "nivel " + numero + ", semilla " + semilla);
        }
    }

    private static boolean sePuedeCruzar(Nivel nivel) {
        int espera = (int) Math.ceil(Rana.DURACION_SALTO / PASO) + 1;
        // pasos[f] = pasos seguidos que la rana lleva en f, o -1 si no puede estar allí
        int[] pasos = new int[Tablero.FILAS];
        Arrays.fill(pasos, -1);
        pasos[Tablero.FILA_SALIDA] = espera;
        double x = Tablero.ANCHO / 2.0 + 7;

        for (double t = 0; t < nivel.segundos(); t += PASO) {
            nivel.actualizar(PASO);
            int[] siguiente = new int[Tablero.FILAS];
            for (int fila = 0; fila < Tablero.FILAS; fila++) {
                int quieta = pasos[fila] >= 0 ? pasos[fila] + 1 : -1;
                boolean llega = fila + 1 < Tablero.FILAS && pasos[fila + 1] >= espera;
                int mejor = Math.max(quieta, llega ? 0 : -1);
                boolean choca = nivel.carrilEn(fila)
                        .map(c -> c.hayCocheEntre(x + 5, x + 35)).orElse(false);
                siguiente[fila] = choca ? -1 : mejor;
            }
            pasos = siguiente;
            if (pasos[Tablero.FILA_META] >= 0) {
                return true;
            }
        }
        return false;
    }

    private static double velocidadMaxima(Nivel nivel) {
        return nivel.carriles().stream().mapToDouble(c -> Math.abs(c.velocidad())).max().orElseThrow();
    }
}
