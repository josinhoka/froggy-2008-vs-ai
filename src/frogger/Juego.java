package frogger;

import java.applet.Applet;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.applet.AudioClip;
import javax.swing.Timer;
import java.awt.event.*;
import java.util.List;

/**
 * Juego de la Rana
 * @author Jose Carlos
 */
public class Juego extends Canvas implements ActionListener, KeyListener {
    private static final Font DEFAULT_FONT = new Font("SansSerif", Font.BOLD, 20);
    List<Coche> coches = new ArrayList<Coche>();
    private BufferedImage buffer = null;
    private Graphics2D contexto = null;
    private BufferedImage fondo;
    private Rana rana;
    private Timer refrescar;
    private Timer crono;
    private int tiempo = 30;
    private AudioClip limite;
    private boolean fin = false;

    /**
     * Constructor de Juego con un ancho y alto dados 
     * @param ancho Es el ancho que tendr� el juego
     * @param alto Es el alto que tendr� el juego
     */
    public Juego(int ancho, int alto) {
        setBounds(0, 0, ancho, alto);
        JFrame v = new JFrame("Salto de la rana");
        JPanel panel = (JPanel) v.getContentPane();
        v.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        panel.setPreferredSize(new Dimension(ancho, alto));
        panel.setLayout(null);
        panel.add(this);
        v.setBounds(0, 0, ancho, alto);
        v.setResizable(false);
        v.setVisible(true);

        addKeyListener(this);

        try {
            URL url = getClass().getResource("imagenes/carretera.gif");
            if (url == null) {
                System.out.println("no hay url");
            }
            fondo = ImageIO.read(url);
        } catch (IOException e) {
            System.out.println("fallo al cargar");
        }

        GraphicsConfiguration gc;
        GraphicsDevice sd;
        sd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        gc = sd.getDefaultConfiguration();
        //Se crea el buffer. (imagen que muestro)
        buffer = gc.createCompatibleImage(getWidth(), getHeight(), Transparency.BITMASK);
        contexto = buffer.createGraphics();
        refrescar = new Timer(20, this);
        crono = new Timer(1000, this);
//		renovacion.start();
//		crono.start();
        requestFocus();
    }

	//metodo para iniciar los hilos.
    public void empezar() {
        refrescar.start();
        crono.start();
        for (Coche c : coches) {
            c.start();
        }
    }

    /**
     * M�todo que trata los eventos de ActionListener de los dos Timer utilizados
     * @param e Es el evento que se produce
     */
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == crono) {
            tiempo--;

            if (tiempo == 10) {
                limite = Applet.newAudioClip(getClass().getResource("sonidos/limite.wav"));
                limite.play();
            }
            if (tiempo < 0) {
                fin = true;
            }
        } else {
            dibujar();
        }
    }

    /**
     * Establece la rana en el juego
     * @param rana Es la rana que tendr� el juego
     */
    public void setRana(Rana rana) {
        this.rana = rana;
//        int tam = coches.size();
        for (Coche coche: coches)coche.addPosicionXListener(rana);
//        for (int i = 0; i < tam; i++) {
//            Coche e = (Coche) coches.get(i);
//            e.addPosicionXListener(this.rana);
//        }
    }

    // INTERFAZ KEYLISTENER
    /**
     * M�todo que trata los eventos de KeyListener
     * @param e Es el evento que se produce
     */
    public void keyPressed(KeyEvent e) {
        Rectangle r = getBounds();
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
                rana.mover(Rana.MOVE_UP, r);
                break;
            case KeyEvent.VK_LEFT:
                rana.mover(Rana.MOVE_LEFT, r);
                break;
            case KeyEvent.VK_RIGHT:
                rana.mover(Rana.MOVE_RIGHT, r);
                break;
            case KeyEvent.VK_DOWN:
                rana.mover(Rana.MOVE_DOWN, r);
                break;
        }
    }

    public void keyReleased(KeyEvent e) {
    }
    ;

    public void keyTyped(KeyEvent e) {
    }
    ;

    // TERMINA INTERFAZ KEYLISTENER
    /**
     * A�ade un Coche al juego
     * @param d Es el coche que formar� parte del juego
     */
    public synchronized void addCoches(Coche d) {
        coches.add(d);
    }

    /**
     * Dibuja el escenario completo utilizando la t�cnica del doble buffer
     */
    private void dibujar() {
        if (rana != null) {

            contexto.drawImage(fondo, null, 0, 0);
//            int tam = coches.size();
//            for (int i = 0; i < tam; i++) {
//                Coche e = (Coche) coches.get(i);
//                e.dibujar(contexto);
//            }

            for (Coche coche : coches) {
                coche.dibujar(contexto);
            }
            if ( tiempo > 10 ) contexto.setColor(Color.black);
            else contexto.setColor(Color.red);
            contexto.setFont(DEFAULT_FONT);
            
            contexto.drawString("TIEMPO: " + tiempo, 5, getHeight() - 50);
            
            rana.dibujar(contexto);
            if (rana.isAtropellada() || fin) {
                perder();
            } else if (rana.isSalvada()) {
                ganar();
            }
            paint(getGraphics());
        }
    }

    /**
     * El juego termina con Victoria
     */
    private void ganar() {
        AudioClip ganar = Applet.newAudioClip(getClass().getResource("sonidos/ganar.wav"));
        ganar.play();
        terminar("imagenes/ganar.gif");
    }

    /**
     * Se terminan los procesos del juego y se muestra un mensaje que depender� de si es victoria o fracaso
     * @param gif Es la imagen de finalizaci�n que se mostrar�
     */
    private void terminar(String gif) {

        try {
            refrescar.stop();
            crono.stop();
            try {
                limite.stop();
            } catch (Exception e) {
            }
//            int tam = coches.size();
            for (Coche coche : coches) {
                coche.terminar();
//			for (int i=0;i<tam;i++){
//				Coche e= (Coche)coches.get(i);	
//				e.terminar();
//			}
            }
            URL url = getClass().getResource(gif);
            if (url == null) {
                System.out.println("no hay url");
            }
            BufferedImage pantallaFinal = ImageIO.read(url);
            contexto.drawImage(fondo, null, 0, 0);
            contexto.drawImage(pantallaFinal, null, 50, 100);

        } catch (IOException e) {
            System.out.println("fallo al cargar");
        }
    }

    /**
     * El juego termina con fracaso, ya sea por aplastamiento o por tiempo
     */
    private void perder() {
        AudioClip perder = Applet.newAudioClip(getClass().getResource("sonidos/perder.wav"));
        perder.play();
        terminar("imagenes/game_over.gif");
    }

    /**
     * Dibuja en la pantalla todo el escenario
     */
    public void paint(Graphics g) {
        g.drawImage(buffer, 0, 0, null);
    }
}
