package frogger.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import frogger.datos.TablaRecords.Marca;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TablaRecordsTest {
    private static final LocalDate HOY = LocalDate.of(2026, 12, 24);

    @TempDir
    Path carpeta;

    @Test
    void conservaLasMejoresMarcasOrdenadas() {
        TablaRecords tabla = new TablaRecords(carpeta.resolve("nueva"));
        for (int puntos : new int[] {300, 900, 100, 500, 700, 200}) {
            tabla.registrar(new Marca(puntos, 1, HOY));
        }
        List<Marca> guardadas = new TablaRecords(carpeta.resolve("nueva")).marcas();
        assertEquals(List.of(900, 700, 500, 300, 200), guardadas.stream().map(Marca::puntos).toList());
        assertEquals(HOY, guardadas.getFirst().fecha());
    }

    @Test
    void indicaElPuestoConseguido() {
        TablaRecords tabla = new TablaRecords(carpeta);
        tabla.registrar(new Marca(500, 1, HOY));
        assertEquals(1, tabla.ultimoPuesto());
        tabla.registrar(new Marca(500, 1, HOY));
        assertEquals(2, tabla.ultimoPuesto());
        tabla.registrar(new Marca(0, 1, HOY));
        assertEquals(0, tabla.ultimoPuesto());
        assertEquals(2, tabla.marcas().size());
    }

    @Test
    void aprovechaElRecordDeLaVersionAnterior() throws IOException {
        Files.writeString(carpeta.resolve("record.txt"), "1234");
        assertEquals(1234, new TablaRecords(carpeta).mejor());
    }

    @Test
    void ignoraLasLineasDanadas() throws IOException {
        Files.writeString(carpeta.resolve("records.txt"), "basura\n800;2;2026-01-05\n5;x;y\n");
        assertEquals(List.of(new Marca(800, 2, LocalDate.of(2026, 1, 5))), new TablaRecords(carpeta).marcas());
    }
}
