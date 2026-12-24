package frogger.vista;

import frogger.modelo.Evento;
import frogger.modelo.Tablero;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/** Mensajes que aparecen junto a la rana, suben y se desvanecen. */
final class TextosFlotantes {
    private static final double SUBIDA = 58;
    /** Tamaño de letra a partir del cual un texto es un mensaje principal. */
    private static final double AVISO = 3;
    /** Altura mínima de aparición, para que el texto no se salga por arriba. */
    private static final double Y_MINIMA = 88;

    private record Texto(String mensaje, double x, double y, double punto, Color color,
                         double duracion, double edad) {
        Texto envejecer(double segundos) {
            return new Texto(mensaje, x, y, punto, color, duracion, edad + segundos);
        }
    }

    private final List<Texto> textos = new ArrayList<>();

    void alOcurrir(Evento evento) {
        switch (evento) {
            case Evento.PartidaIniciada e -> {
                textos.clear();
                mostrar("¡ADELANTE!", Tablero.ANCHO / 2.0, 300, 5, Paleta.VERDE, 1.2);
            }
            case Evento.Salto(int puntos, double x, double y) when puntos > 0 ->
                    mostrar("+" + puntos, x + 30, y - 6, 2, Paleta.BLANCO, 0.6);
            case Evento.Combo(int racha, int puntos, double x, double y) -> {
                // Los combos llegan muy seguidos: no deben tapar un aviso más importante
                boolean ocupado = textos.stream().anyMatch(
                        t -> t.punto() >= AVISO && t.color() != Paleta.MAGENTA && t.edad() < 0.8);
                if (!ocupado) {
                    avisar("¡COMBO X" + racha + "! +" + puntos, x, y - 34, 3, Paleta.MAGENTA, 1.0);
                }
            }
            case Evento.TiempoExtra(int segundos, int puntos, double x, double y) -> {
                avisar("¡TIEMPO EXTRA!", x, y - 30, 3, Paleta.CIAN, 1.4);
                mostrar("+" + segundos + " S  +" + puntos + " PTS", x, y - 4, 2, Paleta.BLANCO, 1.4);
            }
            case Evento.CruceCompletado(int puntos, double x, double y) ->
                    avisar("+" + puntos + " PTS", x, y, 4, Paleta.AMARILLO, 1.5);
            case Evento.VidaPerdida(var causa, double x, double y) -> avisar(
                    causa == Evento.Causa.ATROPELLO ? "¡APLASTADA!" : "¡TIEMPO AGOTADO!",
                    x, y - 26, 4, Paleta.ROJO, 1.2);
            default -> { }
        }
    }

    /** Muestra un mensaje principal, que sustituye al anterior para que no se solapen. */
    private void avisar(String mensaje, double x, double y, double punto, Color color, double duracion) {
        textos.removeIf(t -> t.punto() >= AVISO);
        mostrar(mensaje, x, y, punto, color, duracion);
    }

    private void mostrar(String mensaje, double x, double y, double punto, Color color, double duracion) {
        double mitad = FuentePixel.ancho(mensaje, punto) / 2 + 8;
        double centro = Math.clamp(x, mitad, Tablero.ANCHO - mitad);
        textos.add(new Texto(mensaje, centro, Math.max(y, Y_MINIMA), punto, color, duracion, 0));
    }

    void actualizar(double segundos) {
        textos.replaceAll(t -> t.envejecer(segundos));
        textos.removeIf(t -> t.edad() >= t.duracion());
    }

    void dibujar(Graphics2D g) {
        for (Texto t : textos) {
            double avance = t.edad() / t.duracion();
            // Sube deprisa al principio y se frena
            double subida = SUBIDA * (1 - (1 - avance) * (1 - avance));
            double alfa = avance < 0.5 ? 1 : 2 * (1 - avance);
            // Aparece con un pequeño rebote de tamaño
            double punto = t.punto() * (1 + 0.5 * Math.max(0, 1 - t.edad() / 0.12));
            FuentePixel.centrado(g, t.mensaje(), t.x(), t.y() - subida, punto, Paleta.conAlfa(t.color(), alfa));
        }
    }
}
