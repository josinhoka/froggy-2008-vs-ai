package frogger;
import java.util.*;

/**
 * Interfaz para los oyentes del cambio de posici�n X
 * @author Jose Carlos
 */
public interface PosicionXListener extends EventListener {
	/**
	 * M�todo que trata el evento del cambio de posicion X
	 * @param e Es el evento
	 */
	public void enteradoCambioPosicionX(PosicionXEvent e);
	
}
