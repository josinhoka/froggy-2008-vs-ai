package frogger.vista;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import frogger.modelo.Tablero;
import frogger.sonido.Sonidos;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Comprueba que los recursos de 2008 se leen con las API actuales. */
class RecursosTest {
    @Test
    void lasImagenesTienenLasMedidasQueUsaElModelo() {
        Sprites sprites = Sprites.cargar();
        assertEquals(Tablero.TAMANO_RANA, sprites.rana().getWidth());
        assertEquals(Tablero.ANCHO_COCHE, sprites.cocheDerecha().getWidth());
        assertEquals(Tablero.ANCHO_COCHE, sprites.cocheIzquierda().getWidth());
    }

    @ParameterizedTest
    @EnumSource(Sonidos.Efecto.class)
    void losSonidosSePuedenLeer(Sonidos.Efecto efecto) throws Exception {
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(efecto.abrir())) {
            assertTrue(audio.getFrameLength() > 0);
        }
    }
}
