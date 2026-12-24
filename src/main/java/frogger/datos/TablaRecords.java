package frogger.datos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Las mejores partidas, guardadas en un fichero de texto. Si el disco falla, se juega sin guardar. */
public final class TablaRecords {
    public static final int PUESTOS = 5;

    /** @param nivel nivel alcanzado, o 0 si no se conoce */
    public record Marca(int puntos, int nivel, LocalDate fecha) {
    }

    private final Path fichero;
    private final List<Marca> marcas = new ArrayList<>();
    private int ultimoPuesto;

    public TablaRecords(Path carpeta) {
        this.fichero = carpeta.resolve("records.txt");
        cargar(carpeta.resolve("record.txt"));
        ordenar();
    }

    public static TablaRecords enCarpetaDeUsuario() {
        return new TablaRecords(Path.of(System.getProperty("user.home"), ".froggy"));
    }

    private void cargar(Path recordAntiguo) {
        try {
            if (Files.exists(fichero)) {
                for (String linea : Files.readAllLines(fichero)) {
                    leerMarca(linea);
                }
            } else if (Files.exists(recordAntiguo)) {
                // La versión anterior solo guardaba la mejor puntuación
                int puntos = Integer.parseInt(Files.readString(recordAntiguo).strip());
                LocalDate fecha = LocalDate.ofInstant(
                        Files.getLastModifiedTime(recordAntiguo).toInstant(), ZoneId.systemDefault());
                marcas.add(new Marca(puntos, 0, fecha));
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("No se pudieron leer los récords: " + e);
        }
    }

    private void leerMarca(String linea) {
        String[] campos = linea.split(";");
        try {
            marcas.add(new Marca(Integer.parseInt(campos[0]), Integer.parseInt(campos[1]),
                    LocalDate.parse(campos[2])));
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException | DateTimeParseException e) {
            System.err.println("Récord ilegible, se ignora: " + linea);
        }
    }

    private void ordenar() {
        // El orden es estable: ante un empate gana la marca más antigua
        marcas.sort(Comparator.comparingInt(Marca::puntos).reversed());
        while (marcas.size() > PUESTOS) {
            marcas.removeLast();
        }
    }

    public List<Marca> marcas() {
        return List.copyOf(marcas);
    }

    public int mejor() {
        return marcas.isEmpty() ? 0 : marcas.getFirst().puntos();
    }

    /** @return puesto conseguido en la última partida registrada, o 0 si no entró en la tabla */
    public int ultimoPuesto() {
        return ultimoPuesto;
    }

    public void registrar(Marca marca) {
        ultimoPuesto = 0;
        if (marca.puntos() <= 0) {
            return;
        }
        marcas.add(marca);
        ordenar();
        for (int i = 0; i < marcas.size(); i++) {
            if (marcas.get(i) == marca) {
                ultimoPuesto = i + 1;
                guardar();
            }
        }
    }

    private void guardar() {
        List<String> lineas = marcas.stream()
                .map(m -> m.puntos() + ";" + m.nivel() + ";" + m.fecha())
                .toList();
        try {
            Files.createDirectories(fichero.getParent());
            // Escribir aparte y renombrar evita dejar un fichero a medias
            Path temporal = fichero.resolveSibling("records.tmp");
            Files.write(temporal, lineas);
            Files.move(temporal, fichero, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("No se pudieron guardar los récords: " + e);
        }
    }
}
