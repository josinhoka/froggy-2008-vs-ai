package frogger;

import frogger.datos.RecordEnDisco;
import frogger.entrada.Teclado;
import frogger.modelo.Evento;
import frogger.modelo.Juego;
import frogger.modelo.Nivel;
import frogger.sonido.Sonidos;
import frogger.vista.PanelJuego;
import frogger.vista.Renderizador;
import frogger.vista.Sprites;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.random.RandomGenerator;
import javax.swing.JFrame;
import javax.swing.WindowConstants;

/** Conecta el modelo con la ventana, el teclado, el sonido y el disco. */
final class Aplicacion {
    /** Espacio que se reserva para la barra de título. */
    private static final int MARGEN_VERTICAL = 60;

    private final RecordEnDisco record;
    private final Sonidos sonidos = new Sonidos();
    private final Juego juego;

    Aplicacion(RecordEnDisco record) {
        this.record = record;
        RandomGenerator azar = RandomGenerator.getDefault();
        this.juego = new Juego(record.valor(), numero -> Nivel.crear(numero, azar), this::alOcurrir);
    }

    private void alOcurrir(Evento evento) {
        sonidos.alOcurrir(evento);
        if (evento == Evento.FIN_PARTIDA) {
            record.guardar(juego.record());
        }
    }

    JFrame mostrar() {
        Sprites sprites = Sprites.cargar();
        PanelJuego panel = new PanelJuego(juego, new Renderizador(sprites), escalaInicial());
        Teclado teclado = new Teclado(juego, sonidos::alternarSilencio);
        panel.addKeyListener(teclado);

        JFrame ventana = new JFrame("Froggy");
        ventana.setIconImage(sprites.rana());
        ventana.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        ventana.setContentPane(panel);
        ventana.pack();
        ventana.setLocationRelativeTo(null);

        WindowAdapter alCambiarVentana = new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                juego.pausar();
                teclado.soltarTodo();
            }

            @Override
            public void windowClosing(WindowEvent e) {
                // Cubre el récord batido en una partida que se deja a medias
                record.guardar(juego.record());
            }
        };
        ventana.addWindowListener(alCambiarVentana);
        ventana.addWindowFocusListener(alCambiarVentana);

        ventana.setVisible(true);
        panel.requestFocusInWindow();
        new BucleJuego(juego::actualizar, panel::repaint).arrancar();
        return ventana;
    }

    /** Amplía la ventana si la pantalla lo permite y la reduce si no cabe. */
    private static double escalaInicial() {
        int alto = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height;
        return Math.clamp((double) (alto - MARGEN_VERTICAL) / Renderizador.ALTO, 0.5, 1.25);
    }
}
