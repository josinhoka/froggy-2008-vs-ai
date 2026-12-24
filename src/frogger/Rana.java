package frogger;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.awt.*;
import java.applet.Applet;
import java.applet.AudioClip;
import javax.imageio.ImageIO;

/**
 * Jugador del Juego de la rana
 * @author Jose Carlos
 */
public class Rana implements PosicionXListener {
    public static final int MOVE_UP = 0;
    public static final int MOVE_LEFT = 1;
    public static final int MOVE_RIGHT = 2;
    public static final int MOVE_DOWN = 3;
    
    private int posicionX;
    private int posicionY;
    private int anchura;
    private int altura;
    private BufferedImage forma;
    private boolean atropellada = false;
    private boolean salvada = false;
    private AudioClip saltar;
    private AudioClip aplastada;

    /**
     * Constructor de Rana
     * @param posicionX Es la posici�n X que tendr� la rana
     * @param posicionY Es la posicion Y que tendr� la rana
     */
    public Rana(int posicionX, int posicionY) {
        super();
        this.posicionX = posicionX;
        this.posicionY = posicionY;

        try {
            URL url = getClass().getResource("imagenes/rana.gif");
            if (url == null) {
                System.out.println("no hay url");
            }
            forma = ImageIO.read(url);
            saltar = Applet.newAudioClip(getClass().getResource("sonidos/saltar.wav"));
            aplastada = Applet.newAudioClip(getClass().getResource("sonidos/aplastada.wav"));
            anchura = forma.getWidth();
            altura = forma.getHeight();
        } catch (IOException e) {
            System.out.println("fallo al cargar");
        }
    }

    /**
     * Devuelve true o false si la rana ha sido atropellada o no respectivamente
     * @return true o false si la rana ha sido atropellada o no
     */
    public boolean isAtropellada() {
        return atropellada;
    }

    /**
     * Devuelve true o false si la rana ha cruzado la calle o no respectivamente
     * @return true o false si la rana ha cruzado la calle o no respectivamente
     */
    public boolean isSalvada() {
        return salvada;
    }

    /**
     * Devuelve true si el rect�ngulo pasado como argumento intersecta la posici�n de la rana
     * @param r Es el rect�ngulo a examinar
     * @return true o false si el rect�ngulo intersecta la posici�n de la rana o no respectivamente
     */
    private boolean isInterseccion(Rectangle r) {
        if (posicionX + anchura <= r.x) {
            return false;
        }
        if (r.x + r.width <= posicionX) {
            return false;
        }
        if (posicionY + altura <= r.y) {
            return false;
        }
        if (r.y + r.height <= posicionY) {
            return false;
        }
        return true;
    }

    /**
     * M�todo de la interfaz PosicionXListener que trata el evento del cambio en la posicion de un coche
     * @param event Es el evento
     */
    public void enteradoCambioPosicionX(PosicionXEvent event) {

        PosicionXEvent e = (PosicionXEvent) event;
        Rectangle r = e.getNuevaPosicion();
        if (isInterseccion(r)) {
            setAtropellada(true);
        }
    }

    /**
     * Establece si la rana ha sido atropellada o no
     * @param atropellada establece si la rana ha sido atropellada o no
     */
    private void setAtropellada(boolean atropellada) {
        try {
            URL url = getClass().getResource("imagenes/perder.png");
            if (url == null) {
                System.out.println("no hay url");
            }
            forma = ImageIO.read(url);
        } catch (IOException e) {
            System.out.println("fallo al cargar");
        }
        aplastada.play();
        this.atropellada = atropellada;
    }

    /**
     * Mueve la rana en una direcci�n dentro de un per�metro del cual no podr� salir
     * @param direccion Es la direcci�n en la que se mover� la rana:
     * (0 - Arriba), (1 - Izquierda), (2 - Derecha), (3 - Abajo)
     * @param r es el per�metro del que no podr� salir la rana
     */
    public void mover(int direccion, Rectangle r) {
        if (atropellada || salvada) {
            return;
        }
        saltar.play();

        switch (direccion) {
            case MOVE_UP:
                if (posicionY - (altura) > 0) {
                    posicionY -= (altura);
                } else {
                    salvada = true;
                }
                break;
            case MOVE_LEFT:
                if (posicionX - anchura > 0) {
                    posicionX -= anchura;
                }
                break;
            case MOVE_RIGHT:
                if (posicionX + anchura < r.width - anchura) {
                    posicionX += anchura;
                }
                break;
            case MOVE_DOWN:
                if (posicionY + (altura * 2) < r.height - altura) {
                    posicionY += (altura);
                }
                break;
        }
    }
    /**
     * Dibuja la rana en el gr�fico pasado como argumento
     * @param g es el gr�fico en el que se dibujar� la rana
     */
    public void dibujar(Graphics g) {
        g.drawImage(forma, posicionX, posicionY, null);
    }

    /**
     * Devuelve la posicion X de la rana
     * @return La posicion X de la rana
     */
    public int getPosicionX() {
        return posicionX;
    }

    /**
     * Establece la posicion X de la rana
     * @param posicionX Es la posicion X que tendr� la rana
     */
    public void setPosicionX(int posicionX) {
        this.posicionX = posicionX;
    }

    /**
     * Devuelve la posicion Y de la rana
     * @return la posicion Y de la rana
     */
    public int getPosicionY() {
        return posicionY;
    }

    /**
     * Establece la posicion Y de la rana
     * @param posicionY Es la posicion Y que tendr� la rana
     */
    public void setPosicionY(int posicionY) {
        this.posicionY = posicionY;
    }

    /**
     * Establece la imagen que tendr� la rana
     * @param forma Es la imagen que tendr� la rana
     */
    public void setForma(BufferedImage forma) {
        this.forma = forma;
    }
}
