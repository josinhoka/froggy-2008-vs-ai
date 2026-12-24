package frogger;

import frogger.datos.TablaRecords;
import javax.swing.SwingUtilities;

/** Punto de entrada. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Aplicacion(TablaRecords.enCarpetaDeUsuario()).mostrar());
    }
}
