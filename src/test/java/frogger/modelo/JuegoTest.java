package frogger.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class JuegoTest {
    private static final double PASO = 1.0 / 120;

    private final List<Evento> eventos = new ArrayList<>();
    private final Juego juego = new Juego(0, n -> Nivel.crear(n, new Random(7)), eventos::add);

    @Test
    void noSeMueveHastaQueEmpiezaLaPartida() {
        juego.mover(Direccion.ARRIBA);
        assertEquals(Tablero.FILA_SALIDA, juego.rana().fila());
        juego.empezar();
        juego.mover(Direccion.ARRIBA);
        assertEquals(Tablero.FILA_SALIDA - 1, juego.rana().fila());
    }

    @Test
    void laRanaNoSaleDelTablero() {
        juego.empezar();
        juego.mover(Direccion.ABAJO);
        assertEquals(Tablero.FILA_SALIDA, juego.rana().fila());
        for (int i = 0; i < 20; i++) {
            juego.mover(Direccion.IZQUIERDA);
            avanzar(0.12);
        }
        assertEquals(0, juego.rana().columna());
    }

    @Test
    void recuerdaUnaPulsacionDuranteElSalto() {
        juego.empezar();
        juego.mover(Direccion.IZQUIERDA);
        juego.mover(Direccion.IZQUIERDA);
        int columna = juego.rana().columna();
        avanzar(0.12);
        assertEquals(columna - 1, juego.rana().columna());
    }

    @Test
    void laPausaDetieneTiempoYCoches() {
        juego.empezar();
        juego.pausar();
        double tiempo = juego.tiempoRestante();
        Coche coche = juego.nivel().carriles().getFirst().coches().getFirst();
        avanzar(5);
        assertEquals(tiempo, juego.tiempoRestante());
        assertEquals(coche, juego.nivel().carriles().getFirst().coches().getFirst());
        juego.reanudar();
        assertEquals(Fase.JUGANDO, juego.fase());
    }

    @Test
    void avisaUnaVezYPierdeUnaVidaAlAgotarseElTiempo() {
        juego.empezar();
        avanzar(juego.nivel().segundos() + 0.1);
        assertEquals(Fase.VIDA_PERDIDA, juego.fase());
        assertEquals(Juego.VIDAS_INICIALES - 1, juego.vidas());
        assertEquals(1, Collections.frequency(eventos, Evento.QUEDA_POCO_TIEMPO));
    }

    @Test
    void unAtropelloCuestaUnaSolaVidaAunqueElCocheSigaEncima() {
        juego.empezar();
        while (juego.rana().fila() > 7) {
            juego.mover(Direccion.ARRIBA);
            avanzar(0.12);
            if (juego.fase() != Fase.JUGANDO) {
                break;
            }
        }
        while (juego.fase() == Fase.JUGANDO) {
            juego.actualizar(PASO);
        }
        avanzar(0.5);
        assertEquals(Fase.VIDA_PERDIDA, juego.fase());
        assertEquals(Juego.VIDAS_INICIALES - 1, juego.vidas());
        assertEquals(1, Collections.frequency(eventos, Evento.VIDA_PERDIDA));
    }

    @Test
    void terminaAlPerderTodasLasVidasYPermiteVolverAJugar() {
        juego.empezar();
        avanzar(3 * (juego.nivel().segundos() + Juego.PAUSA_VIDA_PERDIDA + 0.1));
        assertEquals(Fase.FIN, juego.fase());
        assertEquals(1, Collections.frequency(eventos, Evento.FIN_PARTIDA));
        juego.empezar();
        assertEquals(Fase.JUGANDO, juego.fase());
        assertEquals(Juego.VIDAS_INICIALES, juego.vidas());
        assertEquals(0, juego.puntos());
    }

    @Test
    void tresCrucesPuntuanYSubenDeNivel() {
        Juego tranquilo = new Juego(0, JuegoTest::sinTrafico, eventos::add);
        tranquilo.empezar();
        cruzar(tranquilo);
        assertEquals(1, tranquilo.cruces());
        assertEquals(Tablero.FILA_SALIDA, tranquilo.rana().fila());
        // 9 filas a 10 puntos, 100 del cruce y 5 por cada uno de los 29 segundos enteros restantes
        int puntosPorCruce = 90 + 100 + 29 * 5;
        assertEquals(puntosPorCruce, tranquilo.puntos());

        cruzar(tranquilo);
        cruzar(tranquilo);
        assertEquals(Fase.NIVEL_SUPERADO, tranquilo.fase());
        assertEquals(3 * puntosPorCruce + Juego.PUNTOS_POR_NIVEL, tranquilo.puntos());
        assertEquals(2, Collections.frequency(eventos, Evento.CRUCE_COMPLETADO));
        assertEquals(1, Collections.frequency(eventos, Evento.NIVEL_SUPERADO));

        avanzar(tranquilo, Juego.PAUSA_NIVEL_SUPERADO + 0.1);
        assertEquals(Fase.JUGANDO, tranquilo.fase());
        assertEquals(2, tranquilo.nivel().numero());
        assertEquals(0, tranquilo.cruces());
    }

    @Test
    void soloHayNuevoRecordAlSuperarElAnterior() {
        Juego conRecord = new Juego(15, JuegoTest::sinTrafico, e -> { });
        conRecord.empezar();
        conRecord.mover(Direccion.ARRIBA);
        assertFalse(conRecord.esNuevoRecord());
        assertEquals(15, conRecord.record());
        conRecord.mover(Direccion.ARRIBA);
        for (int i = 0; i < 15; i++) {
            conRecord.actualizar(PASO);
        }
        assertTrue(conRecord.esNuevoRecord());
        assertEquals(20, conRecord.record());
    }

    private static Nivel sinTrafico(int numero) {
        return new Nivel(numero, List.of(), 30);
    }

    private static void cruzar(Juego juego) {
        for (int i = 0; i < Tablero.FILA_SALIDA; i++) {
            juego.mover(Direccion.ARRIBA);
            avanzar(juego, 0.105);
        }
    }

    private void avanzar(double segundos) {
        avanzar(juego, segundos);
    }

    private static void avanzar(Juego juego, double segundos) {
        for (double t = 0; t < segundos; t += PASO) {
            juego.actualizar(PASO);
        }
    }
}
