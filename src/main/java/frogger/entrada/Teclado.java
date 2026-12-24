package frogger.entrada;

import frogger.modelo.Direccion;
import frogger.modelo.Fase;
import frogger.modelo.Juego;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

/** Traduce las teclas a órdenes para el juego. */
public final class Teclado extends KeyAdapter {
    private final Juego juego;
    private final Runnable alternarSilencio;
    private final Set<Integer> pulsadas = new HashSet<>();

    public Teclado(Juego juego, Runnable alternarSilencio) {
        this.juego = juego;
        this.alternarSilencio = alternarSilencio;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        // El sistema repite keyPressed al mantener la tecla: un salto por pulsación
        if (!pulsadas.add(e.getKeyCode())) {
            return;
        }
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> juego.mover(Direccion.ARRIBA);
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> juego.mover(Direccion.ABAJO);
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> juego.mover(Direccion.IZQUIERDA);
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> juego.mover(Direccion.DERECHA);
            case KeyEvent.VK_ENTER, KeyEvent.VK_SPACE -> empezarOReanudar();
            case KeyEvent.VK_P, KeyEvent.VK_ESCAPE -> alternarPausa();
            case KeyEvent.VK_Q -> juego.volverAlInicio();
            case KeyEvent.VK_M -> alternarSilencio.run();
            default -> { }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        pulsadas.remove(e.getKeyCode());
    }

    /** Al perder el foco no llegan los keyReleased pendientes. */
    public void soltarTodo() {
        pulsadas.clear();
    }

    private void empezarOReanudar() {
        if (juego.fase() == Fase.PAUSA) {
            juego.reanudar();
        } else {
            juego.empezar();
        }
    }

    private void alternarPausa() {
        if (juego.fase() == Fase.PAUSA) {
            juego.reanudar();
        } else {
            juego.pausar();
        }
    }
}
