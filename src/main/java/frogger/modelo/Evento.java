package frogger.modelo;

/**
 * Sucesos que el juego comunica al exterior. Las coordenadas son el centro de la
 * rana en el tablero, para que la vista sepa dónde situar sus efectos.
 */
public sealed interface Evento {
    /** Motivo por el que se pierde una vida. */
    enum Causa { ATROPELLO, TIEMPO }

    /** @param puntos los ganados al avanzar, o 0 si la fila no era nueva */
    record Salto(int puntos, double x, double y) implements Evento { }

    /** @param racha filas nuevas avanzadas sin detenerse */
    record Combo(int racha, int puntos, double x, double y) implements Evento { }

    record TiempoExtra(int segundos, int puntos, double x, double y) implements Evento { }

    record CruceCompletado(int puntos, double x, double y) implements Evento { }

    record NivelSuperado(int numero, int puntos, double x, double y) implements Evento { }

    record VidaPerdida(Causa causa, double x, double y) implements Evento { }

    /** Se emite en cada uno de los últimos segundos. */
    record CuentaAtras(int segundos) implements Evento { }

    record PartidaIniciada() implements Evento { }

    record FinPartida(boolean nuevoRecord) implements Evento { }

    /** El jugador sale al inicio desde la pausa. */
    record PartidaAbandonada() implements Evento { }

    record Pausa() implements Evento { }

    record Reanudacion() implements Evento { }
}
