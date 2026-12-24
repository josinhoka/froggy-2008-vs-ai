package frogger.vista;

import static org.junit.jupiter.api.Assertions.assertTrue;

import frogger.sonido.Sonidos;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Comprueba que los recursos de 2008 se leen con las API actuales. */
class RecursosTest {
    @ParameterizedTest
    @EnumSource(Sonidos.Efecto.class)
    void losSonidosSePuedenLeer(Sonidos.Efecto efecto) throws Exception {
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(efecto.abrir())) {
            assertTrue(audio.getFrameLength() > 0);
        }
    }
}
