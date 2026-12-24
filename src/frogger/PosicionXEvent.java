package frogger;
import java.util.*;
import java.awt.Rectangle;

/**
 * Evento que se producir� cuando cambie la posici�n X de un coche, informar� de su posici�n especificada por un rect�ngulo
 * @author Jose Carlos
 */
public class PosicionXEvent extends EventObject{
	protected Rectangle r;
	
	/**
	 * Constructor del evento
	 * @param fuente Es el objeto que produce el evento
	 * @param r Es la posici�n del objeto que produce el evento
	 */
	public PosicionXEvent(Object fuente, Rectangle r) {
		super(fuente);
		this.r=r;
	}
	
	/**
	 * Devuelve la posici�n del objeto que produce el evento
	 * @return La posici�n del objeto que produce el evento
	 */
	public Rectangle getNuevaPosicion(){
		return r;
	}

}
