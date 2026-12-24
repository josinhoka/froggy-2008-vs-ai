package frogger;

import java.util.*;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.imageio.*;
import java.net.URL;
import java.io.*;


/**
 * Componente javaBean que representa un Coche
 * @author Jose Carlos
 */
public class Coche extends Thread implements Serializable{
	private static final long serialVersionUID=1L;
	private int posicionX;
	private int posicionY;
	private int velocidad;
	private int anchura;
	private int altura;
	private int longitud;
	private BufferedImage forma;
	private Vector posicionXListeners=new Vector();
	private boolean terminar;

	
	/**
	 * Almacena la imagen del coche
	 * @param forma Es la forma que tendr� el coche
	 */
	public void setForma(BufferedImage forma){
		this.forma= forma;
	}
	
	/**
	 * Devuelve la imagen del coche
	 * @return Devuelve la imagen del coche
	 */
	public BufferedImage getForma(){
		return forma;
	}
	
	/**
	 * Constructor por defecto
	 */
	public Coche(){
		super();
		posicionX = 0;
		posicionY = 0;
		velocidad = 1;
		longitud = 0;
		anchura = 0;
		altura = 0;
		terminar= false;
		try {
			URL url;
			url = getClass().getResource("imagenes/cocheDerecha.gif");
			if (url==null)
				System.out.println("no hay url");
			forma = ImageIO.read(url);
			anchura= forma.getWidth();
			altura= forma.getHeight();
			//start();
		}catch (IOException e) {
			System.out.println("fallo al cargar");
		}
	}

	/**
	 * Constructor privado que utilizar�n los otros constructores
	 * @param posicionX es la posicionX
	 * @param posicionY es la posicionY
	 * @param velocidad es la velocidad
	 * @param longitud es la longitud de la carretera
	 * @param anchura es la anchura del coche
	 * @param altura es la altura del coche
	 */
	private Coche(int posicionX, int posicionY, int velocidad, int longitud, int anchura, int altura){
		super();
		if (velocidad==0 || velocidad > 10 || velocidad < -10) throw (new IllegalArgumentException("Velocidad No Permitida!!!"));
		this.posicionX = posicionX;
		this.posicionY = posicionY;
		this.velocidad = velocidad;
		this.longitud = longitud;
		this.anchura = anchura;
		this.altura = altura;
		terminar= false;
	}

	/**
	 * Constructor que seleccionar� la imagen que el coche tiene por defecto,
	 * dependiendo de si la velocidad es positiva o negativa se seleccionar� un coche u otro 
	 * @param posicionX es la posicionX
	 * @param posicionY es la posicionY
	 * @param velocidad es la velocidad
	 * @param longitud es la longitud de la carretera
	 */
	public Coche(int posicionX, int posicionY, int velocidad, int longitud) {
		this(posicionX, posicionY, velocidad, longitud,0,0);
		try {
			URL url;
			if (velocidad>0)
				url = getClass().getResource("imagenes/cocheDerecha.gif");
			else
				url = getClass().getResource("imagenes/cocheIzquierda.gif");

			if (url==null)
				System.out.println("no hay url");
			forma = ImageIO.read(url);
			anchura= forma.getWidth();
			altura= forma.getHeight();
			//start();
		}catch (IOException e) {
			System.out.println("fallo al cargar");
		}

	}

	/**
	 * Constructor que tendr� una imagen distinta a la predeterminada
	 * @param imagen es la ruta donde se encuentra la imagen
	 * @param posicionX es la posicionX
	 * @param posicionY es la posicionY
	 * @param velocidad es la velocidad
	 * @param longitud es la longitud de la carretera
	 */
	public Coche(String imagen, int posicionX, int posicionY, int velocidad, int longitud) {
		this(posicionX, posicionY, velocidad, longitud,0,0);
		try {
			URL url;
			url = getClass().getResource(imagen);
			if (url==null)
				System.out.println("no hay url");
			forma = ImageIO.read(url);
			anchura= forma.getWidth();
			altura= forma.getHeight();
			//start();
		}catch (IOException e) {
			System.out.println("fallo al cargar");
		}
	}

	/**
	 * Termina la ejecuci�n del coche
	 */
	public void terminar(){
		terminar= true;
	}

	/**
	 * Comienza la ejecucion del coche
	 */
	public void run(){
		if (velocidad==0)
			return;
		while (!terminar){
			try{
				sleep(40);
				setPosicionX(posicionX + velocidad);
				if (posicionX>longitud && velocidad>0)
					setPosicionX(0-anchura);
				if (posicionX<0-anchura && velocidad<0)
					setPosicionX(longitud);
			}catch(InterruptedException e){}
		}
	}

	/**
	 * Dibuja el coche en el Graphics pasado como argumento
	 * @param g es el grafico en el que se dibujar� el coche
	 */
	public void dibujar(Graphics g){	
		g.drawImage(forma, posicionX, posicionY, null);
	}
//OK ------------------------------------------------------------------------------------------------------------------------
	/**
	 * Devuelve la altura del coche
	 * @return la altura del coche
	 */
	public int getAltura() {
		return altura;
	}

	/**
	 * Establece la altura del coche
	 * @param altura Es la altura que tendr� el coche
	 */
	public void setAltura(int altura) {
		this.altura = altura;
	}
	
	/**
	 * Devuelve la anchura del coche
	 * @return la anchura del coche
	 */
	public int getAnchura() {
		return anchura;
	}
	
	/**
	 * Establece la anchura del coche
	 * @param anchura La anchura que tendr� el coche
	 */
	public void setAnchura(int anchura) {
		this.anchura = anchura;
	}
	
	/**
	 * Devuelve la longitud de la carretera virtual sobre la que ir� pasando el coche
	 * @return la longitud de la carretera
	 */
	public int getLongitud() {
		return longitud;
	}
	
	/**
	 * Establece la longitud de la carretera
	 * @param longitud La longitud que tendr� la carretera por la que ir� pasando el coche
	 */
	public void setLongitud(int longitud) {
		this.longitud = longitud;
	}
	
	/**
	 * Devuelve la posicion X del coche
	 * @return La posicion X del coche
	 */
	public int getPosicionX() {
		return posicionX;
	}

	/**
	 * Establece la posicion X del coche
	 * @param nuevaPosicionX Es la posicion X que tendr� el coche
	 */
	public void setPosicionX(int nuevaPosicionX) {
		int antePosicionX= posicionX;
		posicionX= nuevaPosicionX;
		if(antePosicionX != nuevaPosicionX){
			PosicionXEvent event=new PosicionXEvent(this, new Rectangle(posicionX,posicionY,anchura,altura));
			notificarCambio(event);

		}
	}
		
	/**
	 * A�ade un oyente al que ir� avisando de su cambio en la posicion X
	 * @param listener Es el oyente interesado en el cambio
	 */
	public synchronized void addPosicionXListener(PosicionXListener listener){
		posicionXListeners.addElement(listener);
	}
	
	/**
	 * Elimina un oyente de su lista, ya no le avisar� de su cambio en la posicion X
	 * @param listener es el oyente que dejar� de serlo
	 */
	public synchronized void removePsocionXListener(PosicionXListener listener){
		posicionXListeners.removeElement(listener);
	}

	/**
	 * M�todo privado utilizado para avisar a los oyentes de los cambios en la posicion X
	 * @param event Es el evento producido, es decir, el cambio en la posicion
	 */
	private void notificarCambio(PosicionXEvent event){
		Vector lista;
		synchronized(this){
			lista=(Vector)posicionXListeners.clone();
		}
		for(int i=0; i<lista.size(); i++){
			PosicionXListener listener=(PosicionXListener)lista.elementAt(i);
			listener.enteradoCambioPosicionX(event);
		}
	}

	/**
	 * Devuelve la posicion Y del coche
	 * @return La posicion Y del coche
	 */
	public int getPosicionY() {
		return posicionY;
	}
	
	/**
	 * Establece la posicion Y del coche
	 * @param posicionY Es la posicion Y que tendr� el coche
	 */
	public void setPosicionY(int posicionY) {
		this.posicionY = posicionY;
	}
	
	/**
	 * Devuelve la velocidad del coche [-10..10]
	 * @return La velocidad del coche
	 */
	public int getVelocidad() {
		return velocidad;
	}
	
	/**
	 * Establece la velocidad del coche
	 * @param velocidad Es la velocidad a la que ir� el coche
	 */
	public void setVelocidad(int velocidad) {
		this.velocidad = velocidad;
	}

}
