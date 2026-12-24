package frogger.modelo;

/** Una casilla del tablero. */
public record Casilla(int columna, int fila) {
    public double centroX() {
        return (columna + 0.5) * Tablero.ANCHO_COLUMNA;
    }

    public double centroY() {
        return (fila + 0.5) * Tablero.ALTO_FILA;
    }
}
