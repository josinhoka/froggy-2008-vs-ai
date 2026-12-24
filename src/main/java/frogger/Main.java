package frogger;

import frogger.datos.RecordEnDisco;
import javax.swing.SwingUtilities;

/** Punto de entrada. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Aplicacion(RecordEnDisco.enCarpetaDeUsuario()).mostrar());
    }
}
