package frogger.datos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Guarda el récord en un fichero de texto. Si falla, el juego sigue sin récord persistente. */
public final class RecordEnDisco {
    private final Path fichero;
    private int guardado;

    public RecordEnDisco(Path fichero) {
        this.fichero = fichero;
        this.guardado = leer();
    }

    public static RecordEnDisco enCarpetaDeUsuario() {
        return new RecordEnDisco(Path.of(System.getProperty("user.home"), ".froggy", "record.txt"));
    }

    private int leer() {
        if (Files.notExists(fichero)) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(Files.readString(fichero).strip()));
        } catch (IOException | NumberFormatException e) {
            System.err.println("No se pudo leer el récord, se empieza de cero: " + e);
            return 0;
        }
    }

    public int valor() {
        return guardado;
    }

    public void guardar(int record) {
        if (record <= guardado) {
            return;
        }
        try {
            Files.createDirectories(fichero.getParent());
            // Escribir aparte y renombrar evita dejar un fichero a medias
            Path temporal = fichero.resolveSibling(fichero.getFileName() + ".tmp");
            Files.writeString(temporal, Integer.toString(record));
            Files.move(temporal, fichero, StandardCopyOption.REPLACE_EXISTING);
            guardado = record;
        } catch (IOException e) {
            System.err.println("No se pudo guardar el récord: " + e);
        }
    }
}
