package frogger.sonido;

/** Un tono cuya frecuencia puede deslizarse de un valor a otro. */
record Nota(Onda onda, double desde, double hasta, double segundos, double volumen) {
    static Nota fija(Onda onda, int midi, double segundos, double volumen) {
        double hercios = hercios(midi);
        return new Nota(onda, hercios, hercios, segundos, volumen);
    }

    static Nota silencio(double segundos) {
        return new Nota(Onda.CUADRADA, 1, 1, segundos, 0);
    }

    /** Frecuencia de una nota MIDI; la 69 es el la de 440 Hz. */
    private static double hercios(int midi) {
        return 440 * Math.pow(2, (midi - 69) / 12.0);
    }
}
