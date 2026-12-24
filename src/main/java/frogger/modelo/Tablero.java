package frogger.modelo;

/** Medidas del tablero, en píxeles lógicos. La ventana puede escalarlas al dibujar. */
public final class Tablero {
    public static final int FILAS = 10;
    public static final int COLUMNAS = 10;
    public static final int ALTO_FILA = 52;
    public static final int ANCHO_COLUMNA = 54;
    public static final int ANCHO = COLUMNAS * ANCHO_COLUMNA;
    public static final int ALTO = FILAS * ALTO_FILA;

    public static final int FILA_META = 0;
    public static final int FILA_SALIDA = FILAS - 1;

    public static final int TAMANO_RANA = 40;
    public static final int ANCHO_COCHE = 69;

    private Tablero() {
    }
}
