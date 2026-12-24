package frogger.sonido;

import frogger.modelo.Evento;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/**
 * Convierte los sucesos del juego en sonido sintetizado al momento. Un hilo propio
 * genera las muestras; si no hay tarjeta de sonido, el juego sigue en silencio.
 */
public final class Sonidos {
    private static final AudioFormat FORMATO = new AudioFormat(Mezclador.FRECUENCIA, 16, 1, true, false);
    /** 10 ms por bloque y 60 ms de reserva: respuesta rápida sin cortes. */
    private static final int BLOQUE = Mezclador.FRECUENCIA / 100 * 2;
    private static final int RESERVA = BLOQUE * 6;

    /** Órdenes que el hilo de audio aplica al mezclador antes de cada bloque. */
    private final Queue<Consumer<Mezclador>> ordenes = new ConcurrentLinkedQueue<>();
    private volatile boolean silenciado;
    private volatile boolean sinTarjeta;

    public Sonidos() {
        Thread.ofPlatform().name("audio").daemon().start(this::sintetizar);
    }

    private void sintetizar() {
        try (SourceDataLine linea = AudioSystem.getSourceDataLine(FORMATO)) {
            linea.open(FORMATO, RESERVA);
            linea.start();
            Mezclador mezclador = new Mezclador();
            byte[] bloque = new byte[BLOQUE];
            while (true) {
                for (Consumer<Mezclador> orden = ordenes.poll(); orden != null; orden = ordenes.poll()) {
                    orden.accept(mezclador);
                }
                mezclador.mezclar(bloque);
                // write espera a que haya sitio, y eso marca el ritmo del bucle
                linea.write(bloque, 0, bloque.length);
            }
        } catch (LineUnavailableException | IllegalArgumentException e) {
            System.err.println("Audio no disponible, se juega en silencio: " + e);
            sinTarjeta = true;
            silenciado = true;
        }
    }

    public void alOcurrir(Evento evento) {
        switch (evento) {
            case Evento.PartidaIniciada e -> sonarSolo(Efecto.INICIO);
            case Evento.Salto e -> sonar(Efecto.SALTO, 0);
            // El tono sube con la racha
            case Evento.Combo e -> sonar(Efecto.COMBO, Math.min(e.racha() - 3, 12));
            case Evento.TiempoExtra e -> sonar(Efecto.RELOJ, 0);
            case Evento.CuentaAtras e -> sonar(Efecto.CUENTA_ATRAS, e.segundos() <= 3 ? 7 : 0);
            case Evento.CruceCompletado e -> sonar(Efecto.MONEDA, 0);
            case Evento.NivelSuperado e -> sonar(Efecto.SUBIDA_DE_NIVEL, 0);
            case Evento.VidaPerdida e -> sonarSolo(
                    e.causa() == Evento.Causa.ATROPELLO ? Efecto.CHOQUE : Efecto.TIEMPO_AGOTADO);
            case Evento.FinPartida e -> sonarSolo(e.nuevoRecord() ? Efecto.VICTORIA : Efecto.DERROTA);
            case Evento.Pausa e -> sonarSolo(Efecto.PAUSA);
            case Evento.Reanudacion e -> sonarSolo(Efecto.PAUSA);
            case Evento.PartidaAbandonada e -> { }
        }
    }

    public boolean silenciado() {
        return silenciado;
    }

    public void alternarSilencio() {
        if (sinTarjeta) {
            return;
        }
        silenciado = !silenciado;
        if (silenciado) {
            ordenes.add(Mezclador::callar);
        } else {
            sonar(Efecto.MONEDA, 0);
        }
    }

    private void sonarSolo(Efecto efecto) {
        if (!silenciado) {
            ordenes.add(Mezclador::callar);
            sonar(efecto, 0);
        }
    }

    private void sonar(Efecto efecto, int semitonos) {
        if (!silenciado) {
            double tono = Math.pow(2, semitonos / 12.0);
            ordenes.add(mezclador -> mezclador.anadir(efecto, tono));
        }
    }
}
