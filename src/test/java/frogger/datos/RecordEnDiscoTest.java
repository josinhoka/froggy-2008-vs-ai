package frogger.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RecordEnDiscoTest {
    @TempDir
    Path carpeta;

    @Test
    void conservaElRecordEntreEjecuciones() {
        Path fichero = carpeta.resolve("nueva").resolve("record.txt");
        RecordEnDisco record = new RecordEnDisco(fichero);
        assertEquals(0, record.valor());
        record.guardar(1200);
        record.guardar(300);
        assertEquals(1200, new RecordEnDisco(fichero).valor());
    }

    @Test
    void unFicheroDanadoEquivaleANoTenerRecord() throws IOException {
        Path fichero = carpeta.resolve("record.txt");
        Files.writeString(fichero, "no es un número");
        assertEquals(0, new RecordEnDisco(fichero).valor());
    }
}
