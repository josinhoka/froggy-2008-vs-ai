package frogger.modelo;

/** Estados por los que pasa el juego. */
public enum Fase {
    INICIO,
    JUGANDO,
    PAUSA,
    /** La rana acaba de perder una vida; el juego se detiene un instante. */
    VIDA_PERDIDA,
    NIVEL_SUPERADO,
    FIN
}
