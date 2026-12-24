package frogger.modelo;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.random.RandomGenerator;

/**
 * Reglas y estado de la partida. No conoce Swing, el teclado ni el audio:
 * recibe órdenes, avanza con {@link #actualizar} y avisa mediante {@link Evento}.
 * No es seguro entre hilos; la aplicación lo usa solo desde el hilo de Swing.
 */
public final class Juego {
    public static final int VIDAS_INICIALES = 3;
    public static final int CRUCES_POR_NIVEL = 3;
    public static final int SEGUNDOS_DE_AVISO = 10;

    static final int PUNTOS_POR_FILA = 10;
    static final int PUNTOS_POR_CRUCE = 100;
    static final int PUNTOS_POR_SEGUNDO = 5;
    public static final int PUNTOS_POR_NIVEL = 250;
    static final int PUNTOS_POR_COMBO = 5;
    static final int PUNTOS_POR_RELOJ = 50;
    static final int SEGUNDOS_POR_RELOJ = 5;
    /** Tiempo máximo entre dos avances para que cuenten como seguidos. */
    static final double RITMO_DE_COMBO = 0.6;
    static final int RACHA_MINIMA = 3;
    static final double PAUSA_VIDA_PERDIDA = 1.2;
    static final double PAUSA_NIVEL_SUPERADO = 2.5;

    private final IntFunction<Nivel> niveles;
    private final RandomGenerator azar;
    private final Consumer<Evento> oyente;

    private Fase fase = Fase.INICIO;
    private Nivel nivel;
    private Rana rana = new Rana();
    private Direccion saltoPendiente;
    private int vidas = VIDAS_INICIALES;
    private int cruces;
    private int puntos;
    private int record;
    private boolean nuevoRecord;
    private Casilla relojExtra;
    private int racha;
    private double desdeElUltimoAvance;

    // Acumulados de la partida
    private int crucesTotales;
    private int saltos;
    private int mejorCombo;
    private int relojes;
    private double tiempoJugado;

    private int filaMasAvanzada = Tablero.FILA_SALIDA;
    private double tiempoRestante;
    private double esperaDeFase;

    /**
     * @param record  mejor puntuación conocida
     * @param niveles crea la configuración de cada nivel a partir de su número
     * @param azar    decide dónde aparecen los relojes
     * @param oyente  recibe los sucesos de la partida
     */
    public Juego(int record, IntFunction<Nivel> niveles, RandomGenerator azar, Consumer<Evento> oyente) {
        this.record = record;
        this.niveles = niveles;
        this.azar = azar;
        this.oyente = oyente;
        prepararNivel(1);
    }

    // Órdenes del jugador

    public void empezar() {
        if (fase != Fase.INICIO && fase != Fase.FIN) {
            return;
        }
        puntos = 0;
        vidas = VIDAS_INICIALES;
        nuevoRecord = false;
        crucesTotales = 0;
        saltos = 0;
        mejorCombo = 0;
        relojes = 0;
        tiempoJugado = 0;
        prepararNivel(1);
        fase = Fase.JUGANDO;
        oyente.accept(new Evento.PartidaIniciada());
    }

    public void mover(Direccion direccion) {
        if (fase != Fase.JUGANDO) {
            return;
        }
        if (rana.saltando()) {
            // Se recuerda una pulsación para que los saltos rápidos no se pierdan
            saltoPendiente = direccion;
        } else {
            saltar(direccion);
        }
    }

    public void pausar() {
        if (fase == Fase.JUGANDO) {
            fase = Fase.PAUSA;
            oyente.accept(new Evento.Pausa());
        }
    }

    public void reanudar() {
        if (fase == Fase.PAUSA) {
            fase = Fase.JUGANDO;
            oyente.accept(new Evento.Reanudacion());
        }
    }

    public void volverAlInicio() {
        if (fase == Fase.PAUSA || fase == Fase.FIN) {
            if (fase == Fase.PAUSA) {
                oyente.accept(new Evento.PartidaAbandonada());
            }
            prepararNivel(1);
            fase = Fase.INICIO;
        }
    }

    // Paso del tiempo

    public void actualizar(double segundos) {
        switch (fase) {
            case PAUSA -> { }
            case INICIO, FIN -> nivel.actualizar(segundos);
            case JUGANDO -> jugar(segundos);
            case VIDA_PERDIDA -> {
                nivel.actualizar(segundos);
                rana.actualizar(segundos);
                if (terminaLaEspera(segundos)) {
                    seguirTrasPerderVida();
                }
            }
            case NIVEL_SUPERADO -> {
                if (terminaLaEspera(segundos)) {
                    prepararNivel(nivel.numero() + 1);
                    fase = Fase.JUGANDO;
                }
            }
        }
    }

    private boolean terminaLaEspera(double segundos) {
        esperaDeFase -= segundos;
        return esperaDeFase <= 0;
    }

    private void jugar(double segundos) {
        nivel.actualizar(segundos);
        rana.actualizar(segundos);
        tiempoJugado += segundos;
        desdeElUltimoAvance += segundos;
        if (!rana.saltando()) {
            if (rana.fila() == Tablero.FILA_META) {
                completarCruce();
                return;
            }
            if (saltoPendiente != null) {
                Direccion direccion = saltoPendiente;
                saltoPendiente = null;
                saltar(direccion);
            }
        }

        double antes = tiempoRestante;
        tiempoRestante = Math.max(0, tiempoRestante - segundos);
        int quedan = (int) Math.ceil(tiempoRestante);
        if (quedan > 0 && quedan <= SEGUNDOS_DE_AVISO && quedan < Math.ceil(antes)) {
            oyente.accept(new Evento.CuentaAtras(quedan));
        }

        if (rana.chocaEn(nivel)) {
            perderVida(Evento.Causa.ATROPELLO);
        } else if (tiempoRestante == 0) {
            perderVida(Evento.Causa.TIEMPO);
        }
    }

    private void saltar(Direccion direccion) {
        if (!rana.saltar(direccion)) {
            return;
        }
        saltos++;
        int ganados = 0;
        if (rana.fila() < filaMasAvanzada) {
            filaMasAvanzada = rana.fila();
            ganados = PUNTOS_POR_FILA;
            sumar(ganados);
        }
        Casilla destino = new Casilla(rana.columna(), rana.fila());
        oyente.accept(new Evento.Salto(ganados, destino.centroX(), destino.centroY()));
        if (ganados > 0) {
            contarRacha(destino);
        }
        if (destino.equals(relojExtra)) {
            recogerReloj();
        }
    }

    private void contarRacha(Casilla destino) {
        racha = desdeElUltimoAvance <= RITMO_DE_COMBO ? racha + 1 : 1;
        desdeElUltimoAvance = 0;
        if (racha >= RACHA_MINIMA) {
            mejorCombo = Math.max(mejorCombo, racha);
            int premio = PUNTOS_POR_COMBO * (racha - 1);
            sumar(premio);
            oyente.accept(new Evento.Combo(racha, premio, destino.centroX(), destino.centroY()));
        }
    }

    private void recogerReloj() {
        double x = relojExtra.centroX();
        double y = relojExtra.centroY();
        relojExtra = null;
        relojes++;
        tiempoRestante += SEGUNDOS_POR_RELOJ;
        sumar(PUNTOS_POR_RELOJ);
        oyente.accept(new Evento.TiempoExtra(SEGUNDOS_POR_RELOJ, PUNTOS_POR_RELOJ, x, y));
    }

    private void completarCruce() {
        cruces++;
        crucesTotales++;
        double x = rana.centroX();
        double y = rana.centroY();
        int ganados = PUNTOS_POR_CRUCE + PUNTOS_POR_SEGUNDO * (int) tiempoRestante;
        sumar(ganados);
        oyente.accept(new Evento.CruceCompletado(ganados, x, y));
        if (cruces == CRUCES_POR_NIVEL) {
            int premio = PUNTOS_POR_NIVEL * nivel.numero();
            sumar(premio);
            fase = Fase.NIVEL_SUPERADO;
            esperaDeFase = PAUSA_NIVEL_SUPERADO;
            oyente.accept(new Evento.NivelSuperado(nivel.numero(), premio, x, y));
        } else {
            prepararCruce();
        }
    }

    private void perderVida(Evento.Causa causa) {
        vidas--;
        saltoPendiente = null;
        fase = Fase.VIDA_PERDIDA;
        esperaDeFase = PAUSA_VIDA_PERDIDA;
        oyente.accept(new Evento.VidaPerdida(causa, rana.centroX(), rana.centroY()));
    }

    private void seguirTrasPerderVida() {
        if (vidas > 0) {
            prepararCruce();
            fase = Fase.JUGANDO;
        } else {
            fase = Fase.FIN;
            oyente.accept(new Evento.FinPartida(nuevoRecord));
        }
    }

    private void prepararNivel(int numero) {
        nivel = niveles.apply(numero);
        cruces = 0;
        prepararCruce();
    }

    private void prepararCruce() {
        rana = new Rana();
        saltoPendiente = null;
        filaMasAvanzada = Tablero.FILA_SALIDA;
        tiempoRestante = nivel.segundos();
        racha = 0;
        relojExtra = casillaAlAzar();
    }

    /** Una casilla intermedia que obliga a desviarse de la columna de salida, pero no mucho. */
    private Casilla casillaAlAzar() {
        int desvio = azar.nextInt(1, 4) * (azar.nextBoolean() ? 1 : -1);
        return new Casilla(rana.columna() + desvio,
                azar.nextInt(Tablero.FILA_META + 1, Tablero.FILA_SALIDA));
    }

    private void sumar(int cantidad) {
        puntos += cantidad;
        if (puntos > record) {
            record = puntos;
            nuevoRecord = true;
        }
    }

    // Consulta del estado

    public Fase fase() {
        return fase;
    }

    public Nivel nivel() {
        return nivel;
    }

    public Rana rana() {
        return rana;
    }

    public int vidas() {
        return vidas;
    }

    public int cruces() {
        return cruces;
    }

    public int puntos() {
        return puntos;
    }

    public int record() {
        return record;
    }

    public Optional<Casilla> relojExtra() {
        return Optional.ofNullable(relojExtra);
    }

    public boolean enCurso() {
        return fase != Fase.INICIO && fase != Fase.FIN;
    }

    public Estadisticas estadisticas() {
        return new Estadisticas(puntos, nivel.numero(), crucesTotales, saltos, mejorCombo, relojes,
                (int) tiempoJugado);
    }

    public double tiempoRestante() {
        return tiempoRestante;
    }
}
