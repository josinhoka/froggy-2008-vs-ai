package frogger.vista;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PantallasTest {
    @Test
    void laFuenteCubreLosCaracteresDeLaInterfaz() {
        assertTrue(FuentePixel.puedeEscribir("ABCDEFGHIJKLMNÑOPQRSTUVWXYZ áéíóú 0123456789 ¡!?+-.,:/·"));
        assertFalse(FuentePixel.puedeEscribir("€"));
    }
}
