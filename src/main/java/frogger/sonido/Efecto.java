package frogger.sonido;

import static frogger.sonido.Nota.fija;
import static frogger.sonido.Nota.silencio;
import static frogger.sonido.Onda.CUADRADA;
import static frogger.sonido.Onda.PULSO;
import static frogger.sonido.Onda.RUIDO;
import static frogger.sonido.Onda.TRIANGULO;

import java.util.ArrayList;
import java.util.List;

/** Partituras de los efectos. Cada pista es una voz y todas suenan a la vez. */
enum Efecto {
    SALTO(List.of(new Nota(CUADRADA, 280, 620, 0.09, 0.35))),
    COMBO(List.of(fija(PULSO, 72, 0.05, 0.35), fija(PULSO, 79, 0.08, 0.35))),
    CHOQUE(List.of(new Nota(RUIDO, 7000, 500, 0.45, 0.8)),
            List.of(new Nota(CUADRADA, 340, 45, 0.35, 0.5))),
    TIEMPO_AGOTADO(List.of(new Nota(PULSO, 220, 200, 0.18, 0.45), silencio(0.05),
            new Nota(PULSO, 160, 70, 0.45, 0.45))),
    MONEDA(List.of(fija(CUADRADA, 83, 0.07, 0.35), fija(CUADRADA, 88, 0.32, 0.35))),
    RELOJ(List.of(fija(PULSO, 76, 0.06, 0.4), fija(PULSO, 80, 0.06, 0.4), fija(PULSO, 83, 0.06, 0.4),
            fija(PULSO, 88, 0.22, 0.4))),
    CUENTA_ATRAS(List.of(fija(TRIANGULO, 81, 0.07, 0.6))),
    PAUSA(List.of(fija(CUADRADA, 76, 0.06, 0.3), fija(CUADRADA, 69, 0.1, 0.3))),
    INICIO(melodia(PULSO, 0.075, 0.35, 67, 72, 76, 79, 84)),
    SUBIDA_DE_NIVEL(tras(0.25, melodia(PULSO, 0.07, 0.38, 60, 64, 67, 72, 64, 67, 72, 76, 67, 72, 76, 79, 84)),
            tras(0.25, melodia(TRIANGULO, 0.14, 0.6, 48, 52, 55, 60, 55, 60, 64))),
    VICTORIA(melodia(PULSO, 0.13, 0.38, 72, 72, 72, 72, 68, 70, 72, 70, 72, 76, 79, 84),
            melodia(TRIANGULO, 0.26, 0.6, 48, 48, 44, 46, 48, 48)),
    DERROTA(melodia(PULSO, 0.2, 0.38, 72, 67, 64, 69, 68, 65, 60),
            melodia(TRIANGULO, 0.4, 0.6, 48, 45, 41, 36));

    private final List<List<Nota>> pistas;

    @SafeVarargs
    @SuppressWarnings("varargs")
    Efecto(List<Nota>... pistas) {
        this.pistas = List.of(pistas);
    }

    List<List<Nota>> pistas() {
        return pistas;
    }

    /** Notas de igual duración, salvo la última, que se alarga. */
    private static List<Nota> melodia(Onda onda, double segundos, double volumen, int... midi) {
        List<Nota> notas = new ArrayList<>();
        for (int i = 0; i < midi.length; i++) {
            boolean ultima = i == midi.length - 1;
            notas.add(fija(onda, midi[i], ultima ? segundos * 4 : segundos, volumen));
        }
        return notas;
    }

    private static List<Nota> tras(double segundos, List<Nota> notas) {
        List<Nota> resultado = new ArrayList<>(notas);
        resultado.addFirst(silencio(segundos));
        return resultado;
    }
}
