package frogger.modelo;

/** Sucesos que el juego comunica al exterior, por ejemplo para reproducir sonidos. */
public enum Evento {
    SALTO,
    VIDA_PERDIDA,
    QUEDA_POCO_TIEMPO,
    CRUCE_COMPLETADO,
    NIVEL_SUPERADO,
    FIN_PARTIDA,
    PAUSA,
    REANUDACION
}
