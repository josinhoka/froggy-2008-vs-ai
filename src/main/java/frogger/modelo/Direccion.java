package frogger.modelo;

/** Direcciones de salto. Sustituye a las constantes enteras MOVE_* de 2008. */
public enum Direccion {
    ARRIBA(0, -1),
    DERECHA(1, 0),
    ABAJO(0, 1),
    IZQUIERDA(-1, 0);

    private final int columnas;
    private final int filas;

    Direccion(int columnas, int filas) {
        this.columnas = columnas;
        this.filas = filas;
    }

    public int columnas() {
        return columnas;
    }

    public int filas() {
        return filas;
    }
}
