package frogger.sonido;

import frogger.modelo.Evento;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * Traduce los sucesos del juego a los WAV originales. Todo el audio se maneja en un
 * hilo propio para no frenar el dibujo, y si no hay tarjeta de sonido el juego sigue en silencio.
 */
public final class Sonidos {
    /** Efectos disponibles. */
    public enum Efecto {
        SALTAR("saltar.wav"),
        APLASTADA("aplastada.wav"),
        LIMITE("limite.wav"),
        GANAR("ganar.wav"),
        PERDER("perder.wav");

        private final String fichero;

        Efecto(String fichero) {
            this.fichero = fichero;
        }

        public InputStream abrir() {
            InputStream recurso = Sonidos.class.getResourceAsStream("/frogger/sonidos/" + fichero);
            if (recurso == null) {
                throw new IllegalStateException("Falta el sonido " + fichero);
            }
            return new BufferedInputStream(recurso);
        }
    }

    private final ExecutorService hiloDeAudio = Executors.newSingleThreadExecutor(
            Thread.ofPlatform().name("audio").daemon().factory());

    // Estos tres campos solo se usan desde hiloDeAudio
    private final Map<Efecto, Clip> clips = new EnumMap<>(Efecto.class);
    private boolean avisoEnPausa;
    private boolean silenciado;

    public Sonidos() {
        hiloDeAudio.execute(this::cargar);
    }

    private void cargar() {
        for (Efecto efecto : Efecto.values()) {
            try (AudioInputStream audio = AudioSystem.getAudioInputStream(efecto.abrir())) {
                Clip clip = AudioSystem.getClip();
                clip.open(audio);
                clips.put(efecto, clip);
            } catch (IOException | UnsupportedAudioFileException | LineUnavailableException
                     | IllegalArgumentException e) {
                System.err.println("Sonido no disponible (" + efecto + "): " + e);
            }
        }
    }

    public void alOcurrir(Evento evento) {
        hiloDeAudio.execute(() -> atender(evento));
    }

    private void atender(Evento evento) {
        switch (evento) {
            case Evento.Salto e -> reproducir(Efecto.SALTAR);
            case Evento.QuedaPocoTiempo e -> reproducir(Efecto.LIMITE);
            case Evento.CruceCompletado e -> detener(Efecto.LIMITE);
            case Evento.NivelSuperado e -> {
                detener(Efecto.LIMITE);
                reproducir(Efecto.GANAR);
            }
            case Evento.VidaPerdida e -> {
                detener(Efecto.LIMITE);
                reproducir(Efecto.APLASTADA);
            }
            case Evento.PartidaIniciada e -> { }
            case Evento.Combo e -> { }
            case Evento.PartidaAbandonada e -> { }
            case Evento.TiempoExtra e -> detener(Efecto.LIMITE);
            case Evento.FinPartida e -> reproducir(Efecto.PERDER);
            case Evento.Pausa e -> {
                Clip limite = clips.get(Efecto.LIMITE);
                avisoEnPausa = limite != null && limite.isRunning();
                detener(Efecto.LIMITE);
            }
            case Evento.Reanudacion e -> {
                if (avisoEnPausa && !silenciado) {
                    clips.get(Efecto.LIMITE).start();
                }
            }
        }
    }

    public void alternarSilencio() {
        hiloDeAudio.execute(() -> {
            silenciado = !silenciado;
            if (silenciado) {
                clips.values().forEach(Clip::stop);
            }
        });
    }

    private void reproducir(Efecto efecto) {
        Clip clip = clips.get(efecto);
        if (clip != null && !silenciado) {
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        }
    }

    private void detener(Efecto efecto) {
        Clip clip = clips.get(efecto);
        if (clip != null) {
            clip.stop();
        }
    }
}
