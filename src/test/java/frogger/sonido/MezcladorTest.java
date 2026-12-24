package frogger.sonido;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class MezcladorTest {
    private final Mezclador mezclador = new Mezclador();
    private final byte[] bloque = new byte[882];

    @ParameterizedTest
    @EnumSource(Efecto.class)
    void cadaEfectoSeOyeYTermina(Efecto efecto) {
        mezclador.anadir(efecto, 1);
        int pico = 0;
        int bloques = 0;
        while (!mezclador.enSilencio()) {
            mezclador.mezclar(bloque);
            pico = Math.max(pico, pico());
            assertTrue(++bloques < 500, "ningún efecto debe pasar de 5 segundos");
        }
        assertTrue(pico > 2_000, "pico " + pico);
        mezclador.mezclar(bloque);
        assertArrayEquals(new byte[bloque.length], bloque);
    }

    @Test
    void muchasVocesALaVezNoDesbordan() {
        for (int i = 0; i < 40; i++) {
            mezclador.anadir(Efecto.MONEDA, 1);
        }
        for (int i = 0; i < 10; i++) {
            mezclador.mezclar(bloque);
            // Con desbordamiento, la onda cuadrada saltaría de signo entre muestras vecinas todo el rato
            assertTrue(cambiosDeSigno() < 60, "cambios de signo: " + cambiosDeSigno());
        }
    }

    private int muestra(int i) {
        return (bloque[2 * i + 1] << 8) | (bloque[2 * i] & 0xFF);
    }

    private int pico() {
        int pico = 0;
        for (int i = 0; i < bloque.length / 2; i++) {
            pico = Math.max(pico, Math.abs(muestra(i)));
        }
        return pico;
    }

    private int cambiosDeSigno() {
        int cambios = 0;
        for (int i = 1; i < bloque.length / 2; i++) {
            if (Integer.signum(muestra(i)) != Integer.signum(muestra(i - 1))) {
                cambios++;
            }
        }
        return cambios;
    }
}
