package frogger;

import frogger.datos.TablaRecords;
import frogger.entrada.Teclado;
import frogger.modelo.Estadisticas;
import frogger.modelo.Evento;
import frogger.modelo.Fase;
import frogger.modelo.Juego;
import frogger.modelo.Nivel;
import frogger.sonido.Sonidos;
import frogger.vista.DibujoRana;
import frogger.vista.PanelJuego;
import frogger.vista.Renderizador;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.util.random.RandomGenerator;
import javax.swing.JFrame;
import javax.swing.WindowConstants;

/** Conecta el modelo con la ventana, el teclado, el sonido y el disco. */
final class Aplicacion {
    /** Espacio que se reserva para la barra de título. */
    private static final int MARGEN_VERTICAL = 60;

    private final TablaRecords tabla;
    private final Sonidos sonidos = new Sonidos();
    private final Renderizador renderizador;
    private final Juego juego;

    Aplicacion(TablaRecords tabla) {
        this.tabla = tabla;
        this.renderizador = new Renderizador(tabla, sonidos::silenciado);
        RandomGenerator azar = RandomGenerator.getDefault();
        this.juego = new Juego(tabla.mejor(), numero -> Nivel.crear(numero, azar), azar, this::alOcurrir);
    }

    private void alOcurrir(Evento evento) {
        sonidos.alOcurrir(evento);
        renderizador.alOcurrir(evento);
        if (evento instanceof Evento.FinPartida || evento instanceof Evento.PartidaAbandonada) {
            registrarPartida();
        }
    }

    private void registrarPartida() {
        Estadisticas resumen = juego.estadisticas();
        tabla.registrar(new TablaRecords.Marca(resumen.puntos(), resumen.nivel(), LocalDate.now()));
    }

    JFrame mostrar() {
        PanelJuego panel = new PanelJuego(juego, renderizador, escalaInicial());
        Teclado teclado = new Teclado(juego, sonidos::alternarSilencio);
        panel.addKeyListener(teclado);

        JFrame ventana = new JFrame("Froggy");
        ventana.setIconImage(DibujoRana.icono(64));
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
                if (juego.enCurso()) {
                    registrarPartida();
                }
            }
        };
        ventana.addWindowListener(alCambiarVentana);
        ventana.addWindowFocusListener(alCambiarVentana);

        ventana.setVisible(true);
        panel.requestFocusInWindow();
        new BucleJuego(this::avanzar, panel::repaint).arrancar();
        return ventana;
    }

    private void avanzar(double segundos) {
        juego.actualizar(segundos);
        if (juego.fase() != Fase.PAUSA) {
            renderizador.actualizar(segundos);
        }
    }

    /** Amplía la ventana si la pantalla lo permite y la reduce si no cabe. */
    private static double escalaInicial() {
        int alto = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height;
        return Math.clamp((double) (alto - MARGEN_VERTICAL) / Renderizador.ALTO, 0.5, 1.25);
    }
}
