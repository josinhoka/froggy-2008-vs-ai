package frogger.sonido;

/** Formas de onda típicas de los chips de sonido de 8 bits. */
enum Onda {
    CUADRADA,
    /** Cuadrada con ciclo de trabajo del 25 %, más nasal. */
    PULSO,
    TRIANGULO,
    /** Valor aleatorio que se renueva en cada ciclo. */
    RUIDO;

    /**
     * @param fase  posición dentro del ciclo, de 0 a 1
     * @param ruido último valor aleatorio, de -1 a 1
     */
    double muestra(double fase, double ruido) {
        return switch (this) {
            case CUADRADA -> fase < 0.5 ? 1 : -1;
            case PULSO -> fase < 0.25 ? 1 : -1;
            case TRIANGULO -> 1 - 4 * Math.abs(fase - 0.5);
            case RUIDO -> ruido;
        };
    }
}
