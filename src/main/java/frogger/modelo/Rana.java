package frogger.modelo;

/** La rana avanza por casillas; el salto se anima, pero la casilla cambia al instante. */
public final class Rana {
    public static final double DURACION_SALTO = 0.1;
    /** Margen que se perdona a cada lado del sprite al comprobar choques. */
    private static final int MARGEN = 5;
    private static final int COLUMNA_INICIAL = Tablero.COLUMNAS / 2;

    private int columna = COLUMNA_INICIAL;
    private int fila = Tablero.FILA_SALIDA;
    private int columnaAnterior = columna;
    private int filaAnterior = fila;
    private Direccion orientacion = Direccion.ARRIBA;
    private double tiempoDeSalto;

    /** @return true si ha saltado; false si el borde del tablero se lo impide */
    boolean saltar(Direccion direccion) {
        orientacion = direccion;
        int nuevaColumna = columna + direccion.columnas();
        int nuevaFila = fila + direccion.filas();
        if (nuevaColumna < 0 || nuevaColumna >= Tablero.COLUMNAS
                || nuevaFila < Tablero.FILA_META || nuevaFila > Tablero.FILA_SALIDA) {
            return false;
        }
        columnaAnterior = columna;
        filaAnterior = fila;
        columna = nuevaColumna;
        fila = nuevaFila;
        tiempoDeSalto = DURACION_SALTO;
        return true;
    }

    void actualizar(double segundos) {
        tiempoDeSalto = Math.max(0, tiempoDeSalto - segundos);
    }

    public boolean saltando() {
        return tiempoDeSalto > 0;
    }

    boolean chocaEn(Nivel nivel) {
        double izquierda = bordeIzquierdo(columna);
        return nivel.carrilEn(fila)
                .map(c -> c.hayCocheEntre(izquierda + MARGEN, izquierda + Tablero.TAMANO_RANA - MARGEN))
                .orElse(false);
    }

    private static double bordeIzquierdo(double columna) {
        return columna * Tablero.ANCHO_COLUMNA + (Tablero.ANCHO_COLUMNA - Tablero.TAMANO_RANA) / 2.0;
    }

    /** Posición del sprite en pantalla, interpolada durante el salto. */
    public double x() {
        return bordeIzquierdo(interpolar(columnaAnterior, columna));
    }

    public double y() {
        return interpolar(filaAnterior, fila) * Tablero.ALTO_FILA
                + (Tablero.ALTO_FILA - Tablero.TAMANO_RANA) / 2.0;
    }

    public double centroX() {
        return x() + Tablero.TAMANO_RANA / 2.0;
    }

    public double centroY() {
        return y() + Tablero.TAMANO_RANA / 2.0;
    }

    /** Avance del salto en curso, de 0 a 1; vale 1 cuando la rana está quieta. */
    public double avanceDelSalto() {
        return 1 - tiempoDeSalto / DURACION_SALTO;
    }

    private double interpolar(int desde, int hasta) {
        return desde + (hasta - desde) * avanceDelSalto();
    }

    public int columna() {
        return columna;
    }

    public int fila() {
        return fila;
    }

    public Direccion orientacion() {
        return orientacion;
    }
}
